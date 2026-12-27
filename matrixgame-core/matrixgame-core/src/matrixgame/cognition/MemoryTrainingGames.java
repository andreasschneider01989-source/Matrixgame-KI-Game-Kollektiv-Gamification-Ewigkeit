package matrixgame.cognition;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/** Data-only face/name/context recall and visual N-back task contracts. */
public final class MemoryTrainingGames {
    private MemoryTrainingGames() { }

    public record CharacterCard(String characterId, String facePatternId, String name,
                                String hobby, String recentConversationTopic) {
        public CharacterCard {
            requireText(characterId, "characterId");
            requireText(facePatternId, "facePatternId");
            requireText(name, "name");
            requireText(hobby, "hobby");
            requireText(recentConversationTopic, "recentConversationTopic");
        }
    }

    public record RecallAnswer(String name, String hobby, String recentConversationTopic) { }

    public record RecallScore(String characterId, boolean nameCorrect,
                              boolean hobbyCorrect, boolean topicCorrect) {
        public int correctFields() {
            return (nameCorrect ? 1 : 0) + (hobbyCorrect ? 1 : 0) + (topicCorrect ? 1 : 0);
        }
        public int totalFields() { return 3; }
        public double accuracy() { return correctFields() / 3.0; }
    }

    public static final class FaceNameSession {
        private final Map<String, CharacterCard> cardsById;

        public FaceNameSession(List<CharacterCard> cards) {
            Objects.requireNonNull(cards, "cards");
            if (cards.isEmpty()) throw new IllegalArgumentException("At least one character is required.");
            Map<String, CharacterCard> copy = new HashMap<>();
            Set<String> faceIds = new HashSet<>();
            for (CharacterCard card : cards) {
                Objects.requireNonNull(card, "card");
                if (copy.putIfAbsent(card.characterId(), card) != null) {
                    throw new IllegalArgumentException("characterId values must be unique.");
                }
                if (!faceIds.add(card.facePatternId())) {
                    throw new IllegalArgumentException("facePatternId values must be unique per session.");
                }
            }
            cardsById = Map.copyOf(copy);
        }

        /** The UI maps facePatternId to a fictional face illustration or animation. */
        public List<CharacterCard> studyCards() {
            return List.copyOf(cardsById.values().stream()
                    .sorted((a, b) -> a.characterId().compareTo(b.characterId())).toList());
        }

        public RecallScore grade(String characterId, RecallAnswer answer) {
            CharacterCard target = cardsById.get(characterId);
            if (target == null) throw new IllegalArgumentException("Unknown characterId.");
            Objects.requireNonNull(answer, "answer");
            return new RecallScore(characterId,
                    same(target.name(), answer.name()),
                    same(target.hobby(), answer.hobby()),
                    same(target.recentConversationTopic(), answer.recentConversationTopic()));
        }

        /** Human-reviewed opener suggestion; it never sends a message. */
        public String suggestedOpener(String characterId) {
            CharacterCard card = cardsById.get(characterId);
            if (card == null) throw new IllegalArgumentException("Unknown characterId.");
            return "Du hattest einmal " + card.recentConversationTopic()
                    + " erwähnt. Ist das für dich noch aktuell?";
        }
    }

    public record NBackTrial(int index, String visualPatternId, int referenceIndex,
                             String referencePatternId, boolean correctAnswerIsMatch) { }

    public record NBackScore(int answered, int totalTrials, int hits, int misses,
                             int falseAlarms, int correctRejections) {
        public double accuracy() {
            return answered == 0 ? 0.0 : (hits + correctRejections) / (double) answered;
        }
        public int unanswered() { return totalTrials - answered; }
    }

    /** Fixed-lag N-back session. Use lag=4 for the requested four-previous-images exercise. */
    public static final class NBackSession {
        private final int lag;
        private final List<NBackTrial> trials;
        private final Map<Integer, Boolean> answers = new HashMap<>();

        private NBackSession(int lag, List<NBackTrial> trials) {
            this.lag = lag;
            this.trials = List.copyOf(trials);
        }

        public static NBackSession generate(int lag, int trialCount, long seed,
                                            double matchProbability, List<String> visualPatternIds) {
            if (lag < 1 || trialCount <= lag) throw new IllegalArgumentException("Need trialCount > lag >= 1.");
            if (!Double.isFinite(matchProbability) || matchProbability < 0.0 || matchProbability > 1.0) {
                throw new IllegalArgumentException("matchProbability must be in [0,1].");
            }
            Objects.requireNonNull(visualPatternIds, "visualPatternIds");
            List<String> patterns = List.copyOf(visualPatternIds);
            if (patterns.size() < 2 || patterns.stream().anyMatch(p -> p == null || p.isBlank())
                    || new HashSet<>(patterns).size() != patterns.size()) {
                throw new IllegalArgumentException("At least two unique, non-blank visual pattern IDs are required.");
            }
            Random random = new Random(seed);
            List<NBackTrial> generated = new ArrayList<>(trialCount);
            List<String> sequence = new ArrayList<>(trialCount);
            for (int i = 0; i < trialCount; i++) {
                String reference = i >= lag ? sequence.get(i - lag) : null;
                boolean match = i >= lag && random.nextDouble() < matchProbability;
                String visual;
                if (match) {
                    visual = reference;
                } else {
                    List<String> choices = new ArrayList<>(patterns);
                    if (reference != null) choices.remove(reference);
                    visual = choices.get(random.nextInt(choices.size()));
                }
                sequence.add(visual);
                generated.add(new NBackTrial(i, visual, i - lag, reference, match));
            }
            return new NBackSession(lag, generated);
        }

        public int lag() { return lag; }
        public List<NBackTrial> trials() { return trials; }

        public void submit(int trialIndex, boolean userSaysMatch) {
            if (trialIndex < 0 || trialIndex >= trials.size()) {
                throw new IndexOutOfBoundsException("Unknown trial index.");
            }
            if (answers.putIfAbsent(trialIndex, userSaysMatch) != null) {
                throw new IllegalStateException("A trial can only be answered once.");
            }
        }

        public NBackScore score() {
            int hits = 0;
            int misses = 0;
            int falseAlarms = 0;
            int correctRejections = 0;
            for (Map.Entry<Integer, Boolean> answer : answers.entrySet()) {
                boolean target = trials.get(answer.getKey()).correctAnswerIsMatch();
                boolean response = answer.getValue();
                if (target && response) hits++;
                else if (target) misses++;
                else if (response) falseAlarms++;
                else correctRejections++;
            }
            return new NBackScore(answers.size(), trials.size(), hits, misses,
                    falseAlarms, correctRejections);
        }
    }

    private static boolean same(String expected, String actual) {
        return normalize(expected).equals(normalize(actual));
    }

    private static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text.strip(), Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be blank.");
    }
}