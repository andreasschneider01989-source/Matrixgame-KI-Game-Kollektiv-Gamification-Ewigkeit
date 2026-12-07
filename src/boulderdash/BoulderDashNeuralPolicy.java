package matrixgame.boulderdash;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Configurable acyclic weighted neural graph for BoulderDash observations.
 * The graph is manually configured and deterministic; this class does not
 * claim that the weights have been trained or that it models biological neurons.
 */
public final class BoulderDashNeuralPolicy implements BoulderDashAgent.Policy {
    public enum Activation { LINEAR, TANH, RELU, SIGMOID }
    private enum Kind { INPUT, HIDDEN, OUTPUT }

    private record Node(String id, Kind kind, int inputIndex, BoulderDashAgent.Action action,
                        Activation activation, double bias) { }
    private record Connection(String from, String to, double weight) { }

    private final Map<String, Node> nodes;
    private final List<Node> topologicalOrder;
    private final List<Connection> connections;
    private final Map<String, List<Connection>> incoming;
    private final Map<BoulderDashAgent.Action, String> outputIds;

    private BoulderDashNeuralPolicy(Builder builder) {
        this.nodes = Collections.unmodifiableMap(new LinkedHashMap<>(builder.nodes));
        this.connections = List.copyOf(builder.connections);
        this.outputIds = buildOutputIds();
        validateNodes();
        this.topologicalOrder = List.copyOf(topologicalSort());
        Map<String, List<Connection>> byTarget = new HashMap<>();
        for (Connection connection : connections)
            byTarget.computeIfAbsent(connection.to(), ignored -> new ArrayList<>()).add(connection);
        Map<String, List<Connection>> frozen = new HashMap<>();
        byTarget.forEach((key, value) -> frozen.put(key, List.copyOf(value)));
        this.incoming = Collections.unmodifiableMap(frozen);
    }

    public static Builder standardBuilder() {
        Builder builder = new Builder();
        for (int i = 0; i < BoulderDashAgent.FEATURE_COUNT; i++)
            builder.addInput("in_" + BoulderDashAgent.FEATURE_NAMES.get(i), i);
        for (BoulderDashAgent.Action action : BoulderDashAgent.Action.values())
            builder.addOutput("out_" + action.name().toLowerCase(), action, Activation.LINEAR, 0.0);
        return builder;
    }

    @Override
    public BoulderDashAgent.ActionProposal propose(BoulderDashAgent.Observation observation) {
        Objects.requireNonNull(observation, "observation");
        Map<String, Double> values = evaluate(observation.features());
        BoulderDashAgent.Action bestAction = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (BoulderDashAgent.Action action : BoulderDashAgent.Action.values()) {
            if (!observation.isLegal(action)) continue;
            double score = values.get(outputIds.get(action));
            if (score > bestScore) { bestScore = score; bestAction = action; }
        }
        if (bestAction == null) throw new IllegalStateException("Observation has no legal action.");
        return new BoulderDashAgent.ActionProposal(bestAction,
                "Weighted neural graph: highest legal output; hand-configured MODEL weights, not trained.",
                bestScore, nodes.size(), 0, observation.ticks());
    }

    public Map<BoulderDashAgent.Action, Double> scoreActions(BoulderDashAgent.Observation observation) {
        Map<String, Double> values = evaluate(Objects.requireNonNull(observation, "observation").features());
        Map<BoulderDashAgent.Action, Double> result = new EnumMap<>(BoulderDashAgent.Action.class);
        for (BoulderDashAgent.Action action : BoulderDashAgent.Action.values())
            result.put(action, values.get(outputIds.get(action)));
        return Collections.unmodifiableMap(result);
    }

    private Map<String, Double> evaluate(double[] features) {
        if (features.length != BoulderDashAgent.FEATURE_COUNT)
            throw new IllegalArgumentException("Unexpected observation feature count.");
        Map<String, Double> values = new HashMap<>();
        for (Node node : topologicalOrder) {
            double value;
            if (node.kind() == Kind.INPUT) value = features[node.inputIndex()];
            else {
                double sum = node.bias();
                for (Connection connection : incoming.getOrDefault(node.id(), List.of()))
                    sum += values.get(connection.from()) * connection.weight();
                value = activate(sum, node.activation());
            }
            if (!Double.isFinite(value)) throw new IllegalStateException("Network produced a non-finite value.");
            values.put(node.id(), value);
        }
        return values;
    }

    private Map<BoulderDashAgent.Action, String> buildOutputIds() {
        Map<BoulderDashAgent.Action, String> ids = new EnumMap<>(BoulderDashAgent.Action.class);
        for (Node node : nodes.values())
            if (node.kind() == Kind.OUTPUT && node.action() != null) ids.put(node.action(), node.id());
        return Collections.unmodifiableMap(ids);
    }

    private void validateNodes() {
        int inputCount = 0;
        Set<Integer> inputIndices = new HashSet<>();
        Set<BoulderDashAgent.Action> outputActions = new HashSet<>();
        for (Node node : nodes.values()) {
            if (!Double.isFinite(node.bias())) throw new IllegalArgumentException("Neuron bias must be finite.");
            if (node.kind() == Kind.INPUT) {
                inputCount++;
                if (node.inputIndex() < 0 || node.inputIndex() >= BoulderDashAgent.FEATURE_COUNT
                        || !inputIndices.add(node.inputIndex()))
                    throw new IllegalArgumentException("Input indices must be unique and in range.");
            }
            if (node.kind() == Kind.OUTPUT && (node.action() == null || !outputActions.add(node.action())))
                throw new IllegalArgumentException("Each action needs exactly one output neuron.");
        }
        if (inputCount != BoulderDashAgent.FEATURE_COUNT || inputIndices.size() != BoulderDashAgent.FEATURE_COUNT)
            throw new IllegalArgumentException("Network must define all observation input features exactly once.");
        if (outputActions.size() != BoulderDashAgent.Action.values().length)
            throw new IllegalArgumentException("Network must define one output neuron for every action.");
        Set<String> edgeKeys = new HashSet<>();
        for (Connection connection : connections) {
            Node from = nodes.get(connection.from()), to = nodes.get(connection.to());
            if (from == null || to == null) throw new IllegalArgumentException("Connection references an unknown neuron.");
            if (from.kind() == Kind.OUTPUT || to.kind() == Kind.INPUT)
                throw new IllegalArgumentException("Connections must flow from input/hidden toward hidden/output neurons.");
            if (!Double.isFinite(connection.weight())) throw new IllegalArgumentException("Connection weight must be finite.");
            if (!edgeKeys.add(connection.from() + "\u0000" + connection.to()))
                throw new IllegalArgumentException("Duplicate connection; use setWeight to update it.");
        }
    }

    private List<Node> topologicalSort() {
        Map<String, Integer> indegree = new LinkedHashMap<>();
        Map<String, List<String>> outgoing = new HashMap<>();
        nodes.keySet().forEach(id -> indegree.put(id, 0));
        for (Connection connection : connections) {
            indegree.put(connection.to(), indegree.get(connection.to()) + 1);
            outgoing.computeIfAbsent(connection.from(), ignored -> new ArrayList<>()).add(connection.to());
        }
        ArrayDeque<String> ready = new ArrayDeque<>();
        indegree.forEach((id, degree) -> { if (degree == 0) ready.addLast(id); });
        List<Node> order = new ArrayList<>(nodes.size());
        while (!ready.isEmpty()) {
            String id = ready.removeFirst();
            order.add(nodes.get(id));
            for (String target : outgoing.getOrDefault(id, List.of())) {
                int degree = indegree.compute(target, (ignored, old) -> old - 1);
                if (degree == 0) ready.addLast(target);
            }
        }
        if (order.size() != nodes.size()) throw new IllegalArgumentException("Neural graph must be acyclic.");
        return order;
    }

    private static double activate(double value, Activation activation) {
        return switch (activation) {
            case LINEAR -> value;
            case TANH -> Math.tanh(value);
            case RELU -> Math.max(0.0, value);
            case SIGMOID -> value >= 0.0 ? 1.0 / (1.0 + Math.exp(-value))
                    : Math.exp(value) / (1.0 + Math.exp(value));
        };
    }

    public static final class Builder {
        private final Map<String, Node> nodes = new LinkedHashMap<>();
        private final List<Connection> connections = new ArrayList<>();

        public Builder addInput(String id, int featureIndex) {
            return add(new Node(requireId(id), Kind.INPUT, featureIndex, null, Activation.LINEAR, 0.0));
        }
        public Builder addHidden(String id, Activation activation, double bias) {
            return add(new Node(requireId(id), Kind.HIDDEN, -1, null,
                    Objects.requireNonNull(activation, "activation"), bias));
        }
        public Builder addOutput(String id, BoulderDashAgent.Action action, Activation activation, double bias) {
            return add(new Node(requireId(id), Kind.OUTPUT, -1, Objects.requireNonNull(action, "action"),
                    Objects.requireNonNull(activation, "activation"), bias));
        }
        public Builder connect(String from, String to, double weight) {
            requireFinite(weight, "weight");
            if (nodes.containsKey(from) && nodes.get(from).kind() == Kind.OUTPUT)
                throw new IllegalArgumentException("Output neurons cannot be connection sources.");
            if (nodes.containsKey(to) && nodes.get(to).kind() == Kind.INPUT)
                throw new IllegalArgumentException("Input neurons cannot be connection targets.");
            if (connections.stream().anyMatch(edge -> edge.from().equals(from) && edge.to().equals(to)))
                throw new IllegalArgumentException("Connection already exists; use setWeight to update it.");
            connections.add(new Connection(from, to, weight));
            return this;
        }
        public Builder disconnect(String from, String to) {
            connections.removeIf(edge -> edge.from().equals(from) && edge.to().equals(to));
            return this;
        }
        public Builder setWeight(String from, String to, double weight) {
            requireFinite(weight, "weight");
            for (int i = 0; i < connections.size(); i++) {
                Connection edge = connections.get(i);
                if (edge.from().equals(from) && edge.to().equals(to)) {
                    connections.set(i, new Connection(from, to, weight));
                    return this;
                }
            }
            throw new IllegalArgumentException("Connection does not exist.");
        }
        public Builder setBias(String id, double bias) {
            requireFinite(bias, "bias");
            Node node = nodes.get(id);
            if (node == null || node.kind() == Kind.INPUT)
                throw new IllegalArgumentException("Only an existing hidden/output neuron has a bias.");
            nodes.put(id, new Node(node.id(), node.kind(), node.inputIndex(), node.action(), node.activation(), bias));
            return this;
        }
        public Builder removeHidden(String id) {
            Node node = nodes.get(id);
            if (node == null || node.kind() != Kind.HIDDEN)
                throw new IllegalArgumentException("Only an existing hidden neuron can be removed.");
            nodes.remove(id);
            connections.removeIf(edge -> edge.from().equals(id) || edge.to().equals(id));
            return this;
        }
        public BoulderDashNeuralPolicy build() { return new BoulderDashNeuralPolicy(this); }

        private Builder add(Node node) {
            if (nodes.putIfAbsent(node.id(), node) != null)
                throw new IllegalArgumentException("Duplicate neuron id: " + node.id());
            return this;
        }
        private static String requireId(String id) {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Neuron id is required.");
            return id;
        }
        private static void requireFinite(double value, String label) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException(label + " must be finite.");
        }
    }
}