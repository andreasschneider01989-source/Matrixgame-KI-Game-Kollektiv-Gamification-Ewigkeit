package matrixgame.gridtactics;

import matrixgame.strategy.GameDefinition;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Immutable-state two-team tactics game with per-unit action economies. */
public final class GridTacticsGame implements GameDefinition<GridTacticsGame.State, GridTacticsGame.Action> {
    public enum DistanceMetric { MANHATTAN, CHEBYSHEV }
    public enum ActionType { MOVE, ATTACK, END_TURN, PASS }
    public enum ActionEconomy { SINGLE_ACTION, MOVE_AND_ATTACK }

    public record Position(int x, int y) {
        public Position {
            if (x < 0 || y < 0) throw new IllegalArgumentException("Grid coordinates must be non-negative.");
        }
        @Override public String toString() { return x + "," + y; }
    }

    public record BoardRules(int width, int height, DistanceMetric distanceMetric,
                             boolean lineOfSightRequired) {
        public BoardRules {
            if (width < 6 || width > 20 || height < 6 || height > 20) {
                throw new IllegalArgumentException("Board dimensions must be between 6 and 20.");
            }
            Objects.requireNonNull(distanceMetric, "distanceMetric");
        }
        public int distance(Position a, Position b) {
            int dx = Math.abs(a.x() - b.x()), dy = Math.abs(a.y() - b.y());
            return distanceMetric == DistanceMetric.MANHATTAN ? dx + dy : Math.max(dx, dy);
        }
        public boolean contains(Position p) { return p.x() < width && p.y() < height; }
    }

    public record UnitSpec(String archetype, int maxHealth, int damage,
                           int moveRange, int attackRange, boolean king,
                           ActionEconomy actionEconomy, char symbol, int displayColorRgb) {
        public UnitSpec(String archetype, int maxHealth, int damage, int moveRange,
                        int attackRange, boolean king) {
            this(archetype, maxHealth, damage, moveRange, attackRange, king,
                    ActionEconomy.SINGLE_ACTION, defaultSymbol(archetype, king), -1);
        }
        public UnitSpec(String archetype, int maxHealth, int damage, int moveRange,
                        int attackRange, boolean king, ActionEconomy actionEconomy) {
            this(archetype, maxHealth, damage, moveRange, attackRange, king,
                    actionEconomy, defaultSymbol(archetype, king), -1);
        }
        public UnitSpec(String archetype, int maxHealth, int damage, int moveRange,
                        int attackRange, boolean king, ActionEconomy actionEconomy, char symbol) {
            this(archetype, maxHealth, damage, moveRange, attackRange, king,
                    actionEconomy, symbol, -1);
        }
        public UnitSpec {
            if (archetype == null || archetype.isBlank()) throw new IllegalArgumentException("Archetype is required.");
            archetype = archetype.trim();
            Objects.requireNonNull(actionEconomy, "actionEconomy");
            symbol = Character.toUpperCase(symbol);
            if (!Character.isLetterOrDigit(symbol)) throw new IllegalArgumentException("Unit symbol must be one letter or digit.");
            if (displayColorRgb < -1 || displayColorRgb > 0xFFFFFF) throw new IllegalArgumentException("Invalid unit display color.");
            if (maxHealth < 1 || maxHealth > 999 || damage < 0 || damage > 999
                    || moveRange < 0 || moveRange > 10 || attackRange < 0 || attackRange > 10) {
                throw new IllegalArgumentException("Invalid unit stats.");
            }
            if (king && maxHealth < 2) throw new IllegalArgumentException("A king needs at least 2 HP.");
        }
        private static char defaultSymbol(String archetype, boolean king) {
            if (king) return 'K';
            if (archetype == null || archetype.isBlank()) return 'U';
            return Character.toUpperCase(archetype.trim().charAt(0));
        }
    }

    public record Unit(String id, int team, Position position, UnitSpec spec, int health) {
        public Unit {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Unit id is required.");
            if (team != 0 && team != 1) throw new IllegalArgumentException("Team must be 0 or 1.");
            Objects.requireNonNull(position, "position");
            Objects.requireNonNull(spec, "spec");
            if (health < 1 || health > spec.maxHealth()) throw new IllegalArgumentException("Invalid current health.");
        }
        public Unit withPosition(Position next) { return new Unit(id, team, next, spec, health); }
        public Unit withHealth(int next) { return new Unit(id, team, position, spec, next); }
        public Unit withSpec(UnitSpec next) {
            return new Unit(id, team, position, next, Math.min(health, next.maxHealth()));
        }
    }

    /** Per-team-turn action budget consumed by one unit. */
    public record ActionUsage(boolean singleActionUsed, boolean moved, boolean attacked) {
        public static ActionUsage unused() { return new ActionUsage(false, false, false); }
        public boolean canMove(ActionEconomy economy) {
            return economy == ActionEconomy.SINGLE_ACTION ? !singleActionUsed : !moved;
        }
        public boolean canAttack(ActionEconomy economy) {
            return economy == ActionEconomy.SINGLE_ACTION ? !singleActionUsed : !attacked;
        }
        public ActionUsage after(ActionType action, ActionEconomy economy) {
            if (economy == ActionEconomy.SINGLE_ACTION) return new ActionUsage(true, moved, attacked);
            return new ActionUsage(false, moved || action == ActionType.MOVE,
                    attacked || action == ActionType.ATTACK);
        }
    }

    /** Immutable decision state; safe to share with search algorithms. */
    public static final class State {
        private final BoardRules rules;
        private final List<Unit> units;
        private final Set<Position> blocked;
        private final Map<String, ActionUsage> usage;
        private final String activeUnitId;
        private final int currentPlayer;
        private final int ply;
        private final Map<String, Integer> repetitionCounts;

        private State(BoardRules rules, List<Unit> units, Set<Position> blocked,
                      Map<String, ActionUsage> usage, String activeUnitId, int currentPlayer, int ply,
                      Map<String, Integer> repetitionCounts) {
            this.rules = Objects.requireNonNull(rules, "rules");
            if (currentPlayer != 0 && currentPlayer != 1) throw new IllegalArgumentException("Invalid current player.");
            if (ply < 0) throw new IllegalArgumentException("Ply must be non-negative.");
            ArrayList<Unit> ordered = new ArrayList<>(Objects.requireNonNull(units, "units"));
            ordered.sort(Comparator.comparing(Unit::id));
            HashSet<String> ids = new HashSet<>();
            HashSet<Position> positions = new HashSet<>();
            for (Unit unit : ordered) {
                if (!rules.contains(unit.position())) throw new IllegalArgumentException("Unit outside board: " + unit.id());
                if (!ids.add(unit.id())) throw new IllegalArgumentException("Duplicate unit id: " + unit.id());
                if (!positions.add(unit.position())) throw new IllegalArgumentException("Two units occupy " + unit.position());
            }
            LinkedHashSet<Position> terrain = new LinkedHashSet<>(Objects.requireNonNull(blocked, "blocked"));
            for (Position p : terrain) {
                if (!rules.contains(p)) throw new IllegalArgumentException("Blocked cell outside board: " + p);
                if (positions.contains(p)) throw new IllegalArgumentException("A blocked cell cannot contain a unit: " + p);
            }
            HashMap<String, ActionUsage> copiedUsage = new HashMap<>();
            for (Map.Entry<String, ActionUsage> entry : Objects.requireNonNull(usage, "usage").entrySet()) {
                if (ids.contains(entry.getKey())) copiedUsage.put(entry.getKey(), Objects.requireNonNull(entry.getValue()));
            }
            this.units = List.copyOf(ordered);
            this.blocked = Set.copyOf(terrain);
            if (activeUnitId != null) {
                Unit active = ordered.stream().filter(u -> u.id().equals(activeUnitId)).findFirst().orElse(null);
                if (active == null || active.team() != currentPlayer) {
                    throw new IllegalArgumentException("The active unit must belong to the current team.");
                }
            }
            this.usage = Map.copyOf(copiedUsage);
            this.activeUnitId = activeUnitId;
            this.currentPlayer = currentPlayer;
            this.ply = ply;
            HashMap<String, Integer> repetitions = new HashMap<>();
            for (Map.Entry<String, Integer> entry : Objects.requireNonNull(repetitionCounts, "repetitionCounts").entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                    repetitions.put(entry.getKey(), entry.getValue());
                }
            }
            this.repetitionCounts = Map.copyOf(repetitions);
        }
        public BoardRules rules() { return rules; }
        public List<Unit> units() { return units; }
        public Set<Position> blocked() { return blocked; }
        public Map<String, ActionUsage> actionUsage() { return usage; }
        public ActionUsage usage(String unitId) { return usage.getOrDefault(unitId, ActionUsage.unused()); }
        public String activeUnitId() { return activeUnitId; }
        public int currentPlayer() { return currentPlayer; }
        public int ply() { return ply; }
        public Map<String, Integer> repetitionCounts() { return repetitionCounts; }
        public int repetitionCount() {
            return repetitionCounts.getOrDefault(new GridTacticsGame().positionKey(this), 0);
        }
        public Unit unit(String id) {
            for (Unit unit : units) if (unit.id().equals(id)) return unit;
            return null;
        }
        public Unit unitAt(Position p) {
            for (Unit unit : units) if (unit.position().equals(p)) return unit;
            return null;
        }
        public int unitCount(int team) {
            int count = 0;
            for (Unit unit : units) if (unit.team() == team) count++;
            return count;
        }
        public boolean hasKing(int team) {
            for (Unit unit : units) if (unit.team() == team && unit.spec().king()) return true;
            return false;
        }
    }

    public record Action(ActionType type, String unitId, Position destination, String targetUnitId) {
        public Action {
            Objects.requireNonNull(type, "type");
            if (type != ActionType.END_TURN && type != ActionType.PASS
                    && (unitId == null || unitId.isBlank())) {
                throw new IllegalArgumentException("Unit id is required for this action.");
            }
            if (type == ActionType.MOVE && destination == null) throw new IllegalArgumentException("Move destination required.");
            if (type == ActionType.ATTACK && (targetUnitId == null || targetUnitId.isBlank())) {
                throw new IllegalArgumentException("Attack target required.");
            }
        }
        public static Action move(String unitId, Position destination) {
            return new Action(ActionType.MOVE, unitId, destination, null);
        }
        public static Action attack(String unitId, String targetUnitId) {
            return new Action(ActionType.ATTACK, unitId, null, targetUnitId);
        }
        public static Action endTurn() { return new Action(ActionType.END_TURN, null, null, null); }
        public static Action pass() { return new Action(ActionType.PASS, null, null, null); }
    }

    public State emptyState(BoardRules rules) {
        return resetRepetitionHistory(new State(rules, List.of(), Set.of(), Map.of(), null, 0, 0, Map.of()));
    }

    /** Starts a fresh repetition history after a position has been assembled in the editor. */
    public State resetRepetitionHistory(State state) {
        Objects.requireNonNull(state, "state");
        Map<String, Integer> repetitions = Map.of(positionKey(state), 1);
        return new State(state.rules, state.units, state.blocked, state.usage,
                state.activeUnitId, state.currentPlayer, state.ply, repetitions);
    }

    private String positionKey(State state) {
        String key = stateKey(state);
        int plyMarker = key.lastIndexOf("|ply=");
        return plyMarker < 0 ? key : key.substring(0, plyMarker);
    }

    private State recordPosition(State state) {
        HashMap<String, Integer> repetitions = new HashMap<>(state.repetitionCounts);
        repetitions.merge(positionKey(state), 1, Integer::sum);
        return new State(state.rules, state.units, state.blocked, state.usage,
                state.activeUnitId, state.currentPlayer, state.ply, repetitions);
    }

    public State newGame(BoardRules rules) {
        Objects.requireNonNull(rules, "rules");
        int mid = rules.height() / 2;
        ArrayList<Unit> units = new ArrayList<>();
        units.add(unit("A-KING", 0, 1, mid, new UnitSpec("König", 18, 4, 1, 1, true)));
        units.add(unit("A-INF", 0, 2, Math.max(1, mid - 1), new UnitSpec("Infanterie", 12, 5, 2, 1, false)));
        // The demo uses one action per activation so a human-vs-AI handoff is immediate and obvious.
        // Flexible move+attack remains available as an explicit unit-editor rule.
        units.add(unit("A-ARC", 0, 2, Math.min(rules.height() - 2, mid + 1),
                new UnitSpec("Fernkämpfer", 8, 3, 1, 3, false)));
        units.add(unit("A-SCT", 0, 1, Math.max(1, mid - 2),
                new UnitSpec("Späher", 7, 3, 3, 1, false)));
        units.add(unit("B-KING", 1, rules.width() - 2, mid, new UnitSpec("König", 18, 4, 1, 1, true)));
        units.add(unit("B-INF", 1, rules.width() - 3, Math.min(rules.height() - 2, mid + 1), new UnitSpec("Infanterie", 12, 5, 2, 1, false)));
        units.add(unit("B-ARC", 1, rules.width() - 3, Math.max(1, mid - 1),
                new UnitSpec("Fernkämpfer", 8, 3, 1, 3, false)));
        units.add(unit("B-SCT", 1, rules.width() - 2, Math.min(rules.height() - 2, mid + 2),
                new UnitSpec("Späher", 7, 3, 3, 1, false)));
        return resetRepetitionHistory(new State(rules, units, Set.of(), Map.of(), null, 0, 0, Map.of()));
    }

    private static Unit unit(String id, int team, int x, int y, UnitSpec spec) {
        return new Unit(id, team, new Position(x, y), spec, spec.maxHealth());
    }

    public State addUnit(State state, int team, Position position, UnitSpec spec) {
        Objects.requireNonNull(state, "state");
        if (!state.rules.contains(position) || state.unitAt(position) != null || state.blocked.contains(position)) {
            throw new IllegalArgumentException("The selected cell is unavailable.");
        }
        if (spec.king() && state.hasKing(team)) throw new IllegalArgumentException("Each team can have only one king.");
        int suffix = 1;
        String id;
        do { id = "U" + String.format(java.util.Locale.ROOT, "%03d", suffix++); }
        while (state.unit(id) != null);
        ArrayList<Unit> units = new ArrayList<>(state.units);
        units.add(new Unit(id, team, position, spec, spec.maxHealth()));
        return copy(state, units, state.blocked, state.usage, state.activeUnitId, state.currentPlayer, state.ply);
    }

    public State updateUnitSpec(State state, String unitId, UnitSpec spec) {
        ArrayList<Unit> units = new ArrayList<>(state.units);
        int index = indexOf(units, unitId);
        if (index < 0) throw new IllegalArgumentException("Unknown unit: " + unitId);
        Unit old = units.get(index);
        if (spec.king() && !old.spec().king() && state.hasKing(old.team())) {
            throw new IllegalArgumentException("This team already has a king.");
        }
        units.set(index, old.withSpec(spec));
        return copy(state, units, state.blocked, state.usage, state.activeUnitId, state.currentPlayer, state.ply);
    }

    public State moveUnitInEditor(State state, String unitId, Position position) {
        if (!state.rules.contains(position) || state.blocked.contains(position)) throw new IllegalArgumentException("Cell is unavailable.");
        if (state.unitAt(position) != null) throw new IllegalArgumentException("Cell is occupied.");
        ArrayList<Unit> units = new ArrayList<>(state.units);
        int index = indexOf(units, unitId);
        if (index < 0) throw new IllegalArgumentException("Unknown unit: " + unitId);
        units.set(index, units.get(index).withPosition(position));
        return copy(state, units, state.blocked, state.usage, state.activeUnitId, state.currentPlayer, state.ply);
    }

    public State removeUnit(State state, String unitId) {
        ArrayList<Unit> units = new ArrayList<>(state.units);
        if (!units.removeIf(unit -> unit.id().equals(unitId))) throw new IllegalArgumentException("Unknown unit: " + unitId);
        HashMap<String, ActionUsage> usage = new HashMap<>(state.usage);
        usage.remove(unitId);
        return copy(state, units, state.blocked, usage,
                state.activeUnitId != null && state.activeUnitId.equals(unitId) ? null : state.activeUnitId,
                state.currentPlayer, state.ply);
    }

    public State toggleBlocked(State state, Position position) {
        if (!state.rules.contains(position)) throw new IllegalArgumentException("Cell is outside the board.");
        if (state.unitAt(position) != null) throw new IllegalArgumentException("Move or remove the unit before blocking this cell.");
        LinkedHashSet<Position> blocked = new LinkedHashSet<>(state.blocked);
        if (!blocked.remove(position)) blocked.add(position);
        return copy(state, state.units, blocked, state.usage, state.activeUnitId, state.currentPlayer, state.ply);
    }

    private static int indexOf(List<Unit> units, String id) {
        for (int i = 0; i < units.size(); i++) if (units.get(i).id().equals(id)) return i;
        return -1;
    }
    private static State copy(State state, List<Unit> units, Set<Position> blocked,
                              Map<String, ActionUsage> usage, String activeUnitId,
                              int currentPlayer, int ply) {
        return new State(state.rules, units, blocked, usage, activeUnitId, currentPlayer, ply,
                state.repetitionCounts);
    }

    @Override public int playerCount() { return 2; }
    @Override public int currentPlayer(State state) { return state.currentPlayer; }

    @Override public List<Action> legalActions(State state) {
        Objects.requireNonNull(state, "state");
        if (isTerminal(state)) return List.of();
        ArrayList<Action> actions = new ArrayList<>();
        List<Unit> candidates = state.activeUnitId() == null
                ? state.units() : List.of(state.unit(state.activeUnitId()));
        for (Unit unit : candidates) {
            if (unit == null || unit.team() != state.currentPlayer()) continue;
            ActionUsage used = state.usage(unit.id());
            if (used.canMove(unit.spec().actionEconomy())) {
                for (Position destination : reachableCells(state, unit)) {
                    actions.add(Action.move(unit.id(), destination));
                }
            }
            if (used.canAttack(unit.spec().actionEconomy()) && unit.spec().attackRange() > 0) {
                for (Unit target : state.units()) {
                    if (target.team() != unit.team() && canAttack(state, unit, target)) {
                        actions.add(Action.attack(unit.id(), target.id()));
                    }
                }
            }
        }
        if (actions.isEmpty()) {
            actions.add(Action.pass());
        } else if (state.activeUnitId() != null) {
            // The one activated flexible unit may forfeit its unused second action.
            actions.add(Action.endTurn());
        }
        return List.copyOf(actions);
    }

    /** Reachable cells for one unit, respecting terrain and other units. */
    public List<Position> reachableCells(State state, Unit unit) {
        int maxSteps = unit.spec().moveRange();
        if (maxSteps == 0) return List.of();
        int[][] directions = state.rules.distanceMetric() == DistanceMetric.MANHATTAN
                ? new int[][]{{1,0},{-1,0},{0,1},{0,-1}}
                : new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
        ArrayDeque<Position> queue = new ArrayDeque<>();
        Map<Position, Integer> steps = new HashMap<>();
        queue.add(unit.position());
        steps.put(unit.position(), 0);
        ArrayList<Position> reachable = new ArrayList<>();
        while (!queue.isEmpty()) {
            Position current = queue.removeFirst();
            int distance = steps.get(current);
            if (distance >= maxSteps) continue;
            for (int[] direction : directions) {
                int nextX = current.x() + direction[0], nextY = current.y() + direction[1];
                if (nextX < 0 || nextY < 0 || nextX >= state.rules.width() || nextY >= state.rules.height()) continue;
                Position next = new Position(nextX, nextY);
                if (state.blocked.contains(next) || steps.containsKey(next) || state.unitAt(next) != null) continue;
                steps.put(next, distance + 1);
                queue.addLast(next);
                reachable.add(next);
            }
        }
        reachable.sort(Comparator.comparingInt(Position::y).thenComparingInt(Position::x));
        return List.copyOf(reachable);
    }

    /** Tests attack geometry independently of whether the unit's turn budget is already spent. */
    public boolean canAttack(State state, Unit attacker, Unit target) {
        if (attacker == null || target == null || attacker.team() == target.team()) return false;
        return state.rules.distance(attacker.position(), target.position()) <= attacker.spec().attackRange()
                && hasLineOfSight(state, attacker.position(), target.position());
    }

    private static boolean hasLineOfSight(State state, Position from, Position to) {
        if (!state.rules.lineOfSightRequired()) return true;
        int dx = to.x() - from.x(), dy = to.y() - from.y();
        if (dx != 0 && dy != 0 && Math.abs(dx) != Math.abs(dy)) return false;
        int sx = Integer.compare(dx, 0), sy = Integer.compare(dy, 0);
        int x = from.x() + sx, y = from.y() + sy;
        while (x != to.x() || y != to.y()) {
            if (state.blocked.contains(new Position(x, y))) return false;
            x += sx;
            y += sy;
        }
        return true;
    }

    @Override public State apply(State state, Action action) {
        Objects.requireNonNull(action, "action");
        if (!legalActions(state).contains(action)) {
            throw new IllegalArgumentException("Illegal action: " + actionKey(action));
        }
        int nextPly = state.ply() + 1;
        if (action.type() == ActionType.END_TURN || action.type() == ActionType.PASS) {
            return recordPosition(copy(state, state.units, state.blocked, Map.of(), null,
                    1 - state.currentPlayer, nextPly));
        }

        ArrayList<Unit> units = new ArrayList<>(state.units);
        Unit actingUnit = state.unit(action.unitId());
        if (action.type() == ActionType.MOVE) {
            int index = indexOf(units, action.unitId());
            units.set(index, units.get(index).withPosition(action.destination()));
        } else if (action.type() == ActionType.ATTACK) {
            Unit target = state.unit(action.targetUnitId());
            int remaining = target.health() - actingUnit.spec().damage();
            if (remaining <= 0) units.removeIf(unit -> unit.id().equals(target.id()));
            else units.set(indexOf(units, target.id()), target.withHealth(remaining));
        }

        HashMap<String, ActionUsage> usage = new HashMap<>(state.usage);
        usage.put(actingUnit.id(), state.usage(actingUnit.id()).after(action.type(), actingUnit.spec().actionEconomy()));
        State candidate = copy(state, units, state.blocked, usage,
                actingUnit.spec().actionEconomy() == ActionEconomy.MOVE_AND_ATTACK
                        ? actingUnit.id() : null,
                state.currentPlayer, nextPly);

        Unit updatedActor = candidate.unit(actingUnit.id());
        boolean flexibleHasSecondAction = actingUnit.spec().actionEconomy() == ActionEconomy.MOVE_AND_ATTACK
                && updatedActor != null && hasRemainingUnitAction(candidate, updatedActor);
        if (flexibleHasSecondAction) {
            return candidate;
        }
        // A single-action activation, or a flexible unit that has no second legal action,
        // consumes this team's activation and hands the turn to the opponent.
        return recordPosition(copy(candidate, candidate.units, candidate.blocked, Map.of(), null,
                1 - state.currentPlayer, nextPly));
    }

    private boolean hasRemainingUnitAction(State state, Unit unit) {
        ActionUsage used = state.usage(unit.id());
        if (used.canMove(unit.spec().actionEconomy()) && !reachableCells(state, unit).isEmpty()) return true;
        if (used.canAttack(unit.spec().actionEconomy()) && unit.spec().attackRange() > 0) {
            for (Unit target : state.units()) {
                if (target.team() != unit.team() && canAttack(state, unit, target)) return true;
            }
        }
        return false;
    }

    @Override public boolean isTerminal(State state) {
        return !state.hasKing(0) || !state.hasKing(1) || state.repetitionCount() >= 3;
    }
    public int winner(State state) {
        boolean team0 = state.hasKing(0), team1 = state.hasKing(1);
        if (team0 == team1 || state.repetitionCount() >= 3) return -1;
        return team0 ? 0 : 1;
    }

    @Override public double[] utilityVector(State state) {
        if (isTerminal(state)) {
            int winner = winner(state);
            if (winner < 0) return new double[]{0.0, 0.0};
            return winner == 0 ? new double[]{100_000.0, -100_000.0} : new double[]{-100_000.0, 100_000.0};
        }
        double score0 = materialScore(state, 0) - materialScore(state, 1);
        return new double[]{score0, -score0};
    }

    private static double materialScore(State state, int team) {
        double score = 0.0;
        for (Unit unit : state.units) {
            if (unit.team() != team) continue;
            UnitSpec spec = unit.spec();
            double survival = (double) unit.health() / spec.maxHealth();
            score += spec.king() ? 75.0 * survival + 30.0 : 9.0 * spec.maxHealth() / 10.0 * survival;
            score += spec.damage() * 1.4 + spec.moveRange() * 1.2 + spec.attackRange() * 1.8;
            if (spec.actionEconomy() == ActionEconomy.MOVE_AND_ATTACK) score += 5.0;
        }
        return score;
    }

    @Override public String stateKey(State state) {
        StringBuilder key = new StringBuilder();
        key.append(state.rules.width()).append('x').append(state.rules.height()).append('|')
                .append(state.rules.distanceMetric()).append('|').append(state.rules.lineOfSightRequired())
                .append("|p=").append(state.currentPlayer).append("|active=").append(state.activeUnitId)
                .append("|ply=").append(state.ply);
        for (Unit unit : state.units) {
            key.append("|u:").append(unit.id()).append(':').append(unit.team()).append(':')
                    .append(unit.position()).append(':').append(unit.health()).append(':')
                    .append(unit.spec().archetype()).append(':').append(unit.spec().maxHealth()).append(':')
                    .append(unit.spec().damage()).append(':').append(unit.spec().moveRange()).append(':')
                    .append(unit.spec().attackRange()).append(':').append(unit.spec().king())
                    .append(':').append(unit.spec().actionEconomy())
                    .append(':').append(unit.spec().symbol())
                    .append(':').append(unit.spec().displayColorRgb());
        }
        state.usage.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry ->
                key.append("|a:").append(entry.getKey()).append(':').append(entry.getValue().singleActionUsed())
                        .append(':').append(entry.getValue().moved()).append(':').append(entry.getValue().attacked()));
        state.blocked.stream().sorted(Comparator.comparingInt(Position::y).thenComparingInt(Position::x))
                .forEach(p -> key.append("|b:").append(p));
        return key.toString();
    }

    @Override public String actionKey(Action action) {
        return switch (action.type()) {
            case MOVE -> "M:" + action.unitId() + ":" + action.destination().x() + ":" + action.destination().y();
            case ATTACK -> "A:" + action.unitId() + ":" + action.targetUnitId();
            case END_TURN -> "Y:END";
            case PASS -> "Z:PASS";
        };
    }
}