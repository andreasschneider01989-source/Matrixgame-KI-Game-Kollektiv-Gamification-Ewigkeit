package matrixgame.personalquest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Offline-first, human-controlled Personal Future Quest contracts.
 * This module only proposes options; it never executes or publishes them.
 */
public final class PersonalFutureQuest {
    private PersonalFutureQuest() { }

    public enum Mode { REGENERATION, STANDARD, EXPLORATION }
    public enum Capacity { LOW, MEDIUM, HIGH }
    public enum Dimension { WELLBEING, COMPETENCE, CONNECTION, SELF_EFFICACY, RESOURCES }
    public enum Category { STABILIZE, CONNECT, CREATE }
    public enum OutcomeStatus { COMPLETED, PARTIAL, DEFERRED, DECLINED, RESTED }
    public enum EvidenceSource { USER_REPORTED, OBSERVED, SYNTHETIC }

    /**
     * Optional self-reports are qualitative context, not an objective score.
     * The generator deliberately does not infer a mode or capacity from them.
     */
    public record DailyState(
            Mode mode,
            Capacity capacity,
            boolean wantsSuggestions,
            Map<Dimension, Integer> selfReports) {
        public DailyState {
            Objects.requireNonNull(mode, "mode");
            Objects.requireNonNull(capacity, "capacity");
            EnumMap<Dimension, Integer> copy = new EnumMap<>(Dimension.class);
            if (selfReports != null) {
                selfReports.forEach((dimension, value) -> {
                    Objects.requireNonNull(dimension, "self-report dimension");
                    if (value == null || value < 0 || value > 10)
                        throw new IllegalArgumentException("Self-reports must be between 0 and 10.");
                    copy.put(dimension, value);
                });
            }
            selfReports = Collections.unmodifiableMap(copy);
        }
    }

    /** A suggestion is an invitation, not an instruction or scheduled action. */
    public record Quest(
            String id,
            Category category,
            String title,
            String nextAction,
            int effort,
            boolean reversible) {
        public Quest {
            requireText(id, "id");
            Objects.requireNonNull(category, "category");
            requireText(title, "title");
            requireText(nextAction, "nextAction");
            if (effort < 1 || effort > 3)
                throw new IllegalArgumentException("Effort must be 1..3.");
        }
    }

    public record DecisionOption(
            String id,
            String label,
            String expectedBenefit,
            String possibleCost,
            String uncertainty) {
        public DecisionOption {
            requireText(id, "id");
            requireText(label, "label");
            requireText(expectedBenefit, "expectedBenefit");
            requireText(possibleCost, "possibleCost");
            requireText(uncertainty, "uncertainty");
        }
    }

    /** No free-text note field: private reflection stays outside this public data contract. */
    public record Outcome(String questId, OutcomeStatus status, boolean userConfirmed) {
        public Outcome {
            requireText(questId, "questId");
            Objects.requireNonNull(status, "status");
        }
    }

    public record Evidence(
            String id,
            EvidenceSource source,
            String summary,
            double confidence) {
        public Evidence {
            requireText(id, "id");
            Objects.requireNonNull(source, "source");
            requireText(summary, "summary");
            if (!Double.isFinite(confidence) || confidence < 0.0 || confidence > 1.0)
                throw new IllegalArgumentException("Confidence must be between 0 and 1.");
        }
    }

    /**
     * Deterministic suggestion generator. Mode and capacity must be selected by
     * the human; self-reported dimensions are never silently converted into scores.
     */
    public static final class QuestGenerator {
        private QuestGenerator() { }

        public static List<Quest> generate(DailyState state) {
            Objects.requireNonNull(state, "state");
            if (!state.wantsSuggestions()) return List.of();

            int effortLimit = switch (state.capacity()) {
                case LOW -> 1;
                case MEDIUM -> 2;
                case HIGH -> 3;
            };

            List<Quest> candidates = switch (state.mode()) {
                case REGENERATION -> List.of(
                        quest("stabilize-001", Category.STABILIZE,
                                "Make the next step gentler",
                                "Choose one small action that makes the immediate situation easier.", 1));
                case STANDARD -> List.of(
                        quest("stabilize-001", Category.STABILIZE,
                                "Stabilize one thing",
                                "Choose one small action that reduces friction in the near term.", 1),
                        quest("connect-001", Category.CONNECT,
                                "Maintain one useful connection",
                                "Send or prepare one considerate message, or identify a useful source of support.", 2),
                        quest("create-001", Category.CREATE,
                                "Create a small visible result",
                                "Spend a bounded block on one chosen skill, task, or project.", 3));
                case EXPLORATION -> List.of(
                        quest("create-002", Category.CREATE,
                                "Run a small reversible experiment",
                                "Test one idea in a bounded way and note what would count as useful evidence.", 2),
                        quest("connect-002", Category.CONNECT,
                                "Compare perspectives",
                                "Ask one trusted person or source for a different perspective.", 1),
                        quest("stabilize-002", Category.STABILIZE,
                                "Protect room to explore",
                                "Remove or defer one avoidable source of friction before experimenting.", 1));
            };

            List<Quest> selected = new ArrayList<>(3);
            for (Quest candidate : candidates) {
                if (candidate.effort() <= effortLimit) selected.add(candidate);
                if (selected.size() == 3) break;
            }
            return List.copyOf(selected);
        }

        private static Quest quest(String id, Category category, String title,
                                   String nextAction, int effort) {
            return new Quest(id, category, title, nextAction, effort, true);
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(name + " must not be blank.");
    }
}
