package matrixgame.tactics;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import matrixgame.tactics.StrategicOperationsCore.Formation;
import matrixgame.tactics.StrategicOperationsCore.Intent;
import matrixgame.tactics.StrategicOperationsCore.Signals;
import matrixgame.tactics.StrategicOperationsCore.SpawnLayout;
import matrixgame.tactics.StrategicOperationsCore.TerrainSample;
import matrixgame.tactics.StrategicOperationsCore.Weather;
import matrixgame.tactics.StrategicOperationsCore.Vector2;

/** Dependency-free deterministic tests for formations, map starts, environment and adaptive AI. */
public final class StrategicOperationsSelfTest {
    private static int checks;
    private StrategicOperationsSelfTest() { }

    public static void main(String[] args) {
        spawnLayouts();
        terrainAndWeather();
        formations();
        adaptiveIntent();
        System.out.println("StrategicOperationsSelfTest: " + checks + " checks passed.");
    }

    private static void spawnLayouts() {
        Vector2 a = StrategicOperationsCore.spawnCenter(SpawnLayout.RADIAL_RANDOM, 2, 6, 420, 0.4, 42);
        Vector2 b = StrategicOperationsCore.spawnCenter(SpawnLayout.RADIAL_RANDOM, 2, 6, 420, 0.4, 42);
        check(a.equals(b), "radial layout is deterministic for a fixed seed");
        Set<Vector2> positions = new HashSet<>();
        for (SpawnLayout layout : SpawnLayout.values()) {
            positions.clear();
            for (int team = 0; team < 6; team++) positions.add(
                    StrategicOperationsCore.spawnCenter(layout, team, 6, 420, 0.2, 123));
            check(positions.size() == 6, layout + " creates six distinct starts");
        }
        Vector2 left = StrategicOperationsCore.spawnCenter(SpawnLayout.OPPOSING_FRONT, 0, 2, 300, 0, 7);
        Vector2 right = StrategicOperationsCore.spawnCenter(SpawnLayout.OPPOSING_FRONT, 1, 2, 300, 0, 7);
        check(Math.signum(left.x()) != Math.signum(right.x()), "duel front starts face each other");
        expectFailure(() -> StrategicOperationsCore.spawnCenter(SpawnLayout.RADIAL_RANDOM, 6, 6, 300, 0, 1),
                "invalid team index is rejected");
        expectFailure(() -> StrategicOperationsCore.spawnCenter(SpawnLayout.RADIAL_RANDOM, 0, 6, 0, 0, 1),
                "invalid map radius is rejected");
    }

    private static void terrainAndWeather() {
        TerrainSample a = StrategicOperationsCore.sampleTerrain(128.5, -63.25, 77);
        TerrainSample b = StrategicOperationsCore.sampleTerrain(128.5, -63.25, 77);
        check(a.equals(b), "terrain sampling is deterministic");
        TerrainSample otherSeed = StrategicOperationsCore.sampleTerrain(128.5, -63.25, 78);
        check(Double.compare(otherSeed.fieldValue(), a.fieldValue()) != 0,
                "seed changes the continuous terrain field even when both samples map to the same terrain class");
        for (int i = 0; i < 200; i++) {
            TerrainSample sample = StrategicOperationsCore.sampleTerrain(i * 19.7 - 1200, i * -11.2 + 450, 987654);
            check(sample.movementFactor() >= 0.54 && sample.movementFactor() <= 1.0,
                    "terrain movement multiplier is bounded");
            check(sample.regenerationFactor() >= 0.90 && sample.regenerationFactor() <= 1.12,
                    "terrain regeneration multiplier is bounded");
        }
        Vector2 windA = StrategicOperationsCore.windForce(Weather.STORM, 100, 17);
        Vector2 windB = StrategicOperationsCore.windForce(Weather.STORM, 100, 17);
        check(windA.equals(windB), "wind field is repeatable");
        check(windA.length() < 0.02, "wind force remains bounded");
        check(Weather.STORM.growth() < Weather.BLOOM.growth(), "weather changes regeneration potential");
        check(Weather.STORM.visibility() < Weather.CALM.visibility(), "weather changes visibility potential");
        check(Weather.STORM.movement() < Weather.CALM.movement(), "weather changes movement potential");
        expectFailure(() -> StrategicOperationsCore.sampleTerrain(Double.NaN, 0, 1), "non-finite terrain input is rejected");
    }

    private static void formations() {
        for (Formation formation : Formation.values()) {
            List<Vector2> slots = StrategicOperationsCore.formationOffsets(formation, 12, 8, 0.5);
            check(slots.size() == 12, formation + " returns one slot per unit");
            check(slots.stream().allMatch(v -> Double.isFinite(v.x()) && Double.isFinite(v.y())),
                    formation + " produces finite slots");
            check(slots.stream().distinct().count() == 12, formation + " produces unique slots");
        }
        List<Vector2> line = StrategicOperationsCore.formationOffsets(Formation.LINE, 5, 10, 0);
        check(Math.abs(line.get(2).y()) < 1e-9, "line formation is centered around the destination");
        List<Vector2> column = StrategicOperationsCore.formationOffsets(Formation.COLUMN, 4, 9, 0);
        check(column.get(0).x() > column.get(3).x(), "column keeps followers behind the leader");
        List<Vector2> wedge = StrategicOperationsCore.formationOffsets(Formation.WEDGE, 5, 10, 0);
        check(wedge.get(1).x() < 0 && wedge.get(1).y() < 0 && wedge.get(2).y() > 0,
                "wedge opens symmetrically behind its front unit");
        expectFailure(() -> StrategicOperationsCore.formationOffsets(Formation.LINE, 3, 0, 0), "zero spacing is rejected");
    }

    private static void adaptiveIntent() {
        var danger = StrategicOperationsCore.chooseIntent(new Signals(1.0, 0.7, 0.4, 0.6, 0.1, 0.4));
        check(danger.intent() == Intent.DEFEND, "adaptive agent protects the team under high threat");
        check(danger.rankedScores().size() == Intent.values().length, "agent exposes all ranked candidate intents");
        check(danger.confidence() >= 0.0 && danger.confidence() <= 1.0, "confidence is normalized");
        var scarcity = StrategicOperationsCore.chooseIntent(new Signals(0.1, 0.0, 0.2, 0.4, 0.2, 0.2));
        check(scarcity.intent() == Intent.RESUPPLY, "adaptive agent resupplies when stores are empty");
        var science = StrategicOperationsCore.chooseIntent(new Signals(0.1, 0.8, 1.0, 0.2, 0.2, 0.2));
        check(science.intent() == Intent.RESEARCH, "adaptive agent researches when technology gap dominates");
        var green = StrategicOperationsCore.chooseIntent(new Signals(0.1, 0.8, 0.2, 0.1, 1.0, 0.2));
        check(green.intent() == Intent.RESTORE, "adaptive agent restores severely degraded habitat");
        var expansion = StrategicOperationsCore.chooseIntent(new Signals(0.05, 0.8, 0.1, 1.0, 0.1, 0.1));
        check(expansion.intent() == Intent.EXPAND, "adaptive agent expands when opportunity is high and threat is low");
        var diplomacy = StrategicOperationsCore.chooseIntent(new Signals(0.1, 0.8, 0.1, 0.1, 0.1, 1.0));
        check(diplomacy.intent() == Intent.DIPLOMACY, "adaptive agent recognizes high alliance potential");
        expectFailure(() -> StrategicOperationsCore.chooseIntent(new Signals(1.1, 0, 0, 0, 0, 0)),
                "out-of-range strategy signals are rejected");
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private static void expectFailure(Runnable action, String message) {
        boolean failed = false;
        try { action.run(); } catch (IllegalArgumentException expected) { failed = true; }
        check(failed, message);
    }
}
