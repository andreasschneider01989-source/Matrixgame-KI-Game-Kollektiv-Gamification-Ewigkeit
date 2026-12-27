package matrixgame.cognition;

import matrixgame.cognition.MemoryTrainingGames.CharacterCard;
import matrixgame.cognition.MemoryTrainingGames.FaceNameSession;
import matrixgame.cognition.MemoryTrainingGames.NBackScore;
import matrixgame.cognition.MemoryTrainingGames.NBackSession;
import matrixgame.cognition.MemoryTrainingGames.NBackTrial;
import matrixgame.cognition.MemoryTrainingGames.RecallAnswer;
import matrixgame.cognition.MemoryTrainingGames.RecallScore;
import java.util.List;

/** Dependency-free checks using fictional profiles and abstract visual tokens. */
public final class MemoryTrainingSelfCheck {
    private MemoryTrainingSelfCheck() { }

    public static void main(String[] args) {
        checkFaceNameRecall();
        checkFourBackSequenceAndScoring();
        System.out.println("MemoryTrainingSelfCheck: 2 checks passed.");
    }

    private static void checkFaceNameRecall() {
        FaceNameSession session = new FaceNameSession(List.of(
                new CharacterCard("npc-001", "face-amber", "Mira", "Botanik", "eine Wanderroute"),
                new CharacterCard("npc-002", "face-cobalt", "Jonas", "Schach", "ein neues Brettspiel")));
        require(session.studyCards().size() == 2, "study phase exposes both synthetic profiles");
        RecallScore score = session.grade("npc-001", new RecallAnswer("Mira", "Botanik", "falsch"));
        require(score.correctFields() == 2, "name and hobby recall are scored independently");
        require(score.accuracy() > 0.66 && score.accuracy() < 0.67, "partial recall accuracy is transparent");
        require(session.suggestedOpener("npc-001").contains("Wanderroute"), "conversation cue recalls context gently");
    }

    private static void checkFourBackSequenceAndScoring() {
        List<String> patterns = List.of("tile-a", "tile-b", "tile-c", "tile-d", "tile-e");
        NBackSession session = NBackSession.generate(4, 40, 12345L, 0.35, patterns);
        List<NBackTrial> trials = session.trials();
        for (int i = 0; i < trials.size(); i++) {
            NBackTrial trial = trials.get(i);
            if (i < 4) {
                require(!trial.correctAnswerIsMatch(), "first four trials have no four-back target");
            } else {
                require(trial.correctAnswerIsMatch() == trial.visualPatternId().equals(trials.get(i - 4).visualPatternId()),
                        "four-back answer matches the stimulus four positions earlier");
            }
            session.submit(i, trial.correctAnswerIsMatch());
        }
        NBackScore score = session.score();
        require(score.answered() == 40, "all responses recorded");
        require(score.hits() + score.correctRejections() == 40, "correct response matrix is complete");
        require(score.accuracy() == 1.0, "accuracy is one for all correct answers");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}