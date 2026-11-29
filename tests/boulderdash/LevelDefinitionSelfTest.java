package matrixgame.boulderdash;

import java.util.List;

public final class LevelDefinitionSelfTest {
    private static final List<String> VALID = List.of(
        "##########",
        "#P..d...E#",
        "#..G.....#",
        "#........#",
        "#....R...#",
        "#........#",
        "#........#",
        "##########"
    );
    public static void main(String[] args) {
        LevelDefinition original = new LevelDefinition(1, 10, 8, 42L, 1, VALID);
        LevelDefinition copy = LevelDefinition.fromJson(original.toJson());
        check(copy.width() == 10 && copy.height() == 8 && copy.seed() == 42L, "round-trip metadata");
        check(copy.rows().equals(VALID), "round-trip rows");
        expectFailure(() -> LevelDefinition.fromJson(original.toJson().replace("\"schemaVersion\": 1", "\"schemaVersion\": 99")), "unknown version");
        expectFailure(() -> new LevelDefinition(1, 10, 8, 1L, 2, VALID), "unreachable gem target");
        expectFailure(() -> new LevelDefinition(1, 10, 8, 1L, 1, List.of(
            "##########", "#P..#...E#", "#..G#....#", "#...#....#", "#...#....#", "#...#....#", "#...#....#", "##########")), "unreachable exit");
        expectFailure(() -> new LevelDefinition(1, 10, 8, 1L, 1, List.of(
            "##########", "#P..d...E#", "#..G.....#", "#........#", "#....R...#", "#.......X#", "#........#", "##########")), "unknown tile");
        System.out.println("LevelDefinition self-tests: 5 passed.");
    }
    private static void expectFailure(Runnable action, String label) {
        try { action.run(); throw new AssertionError("Expected failure: " + label); }
        catch (IllegalArgumentException expected) { }
    }
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
}
