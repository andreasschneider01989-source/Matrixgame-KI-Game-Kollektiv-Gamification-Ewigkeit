package rhgr;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Headless, reproducible fidelity experiment for Universal Grid Lab v0.13.
 *
 * The existing GameWorld remains authoritative. This adapter only changes
 * decision/perception cadence for explicitly selected peripheral creatures.
 * World ticks, food regeneration, action resolution and lifecycle updates
 * continue to run on every base tick in every mode.
 */
public final class AdaptiveEvolutionScaleLab {
    public static final int CHUNK_SIZE = 64;
    private static final int COARSE_PERCEPTION_RANGE = 3;

    private AdaptiveEvolutionScaleLab() { }

    public enum FidelityMode {
        EXACT_REFERENCE(false, false, false),
        SPATIAL_PERCEPTION_LOD(true, false, false),
        TEMPORAL_DECISION_LOD(false, true, false),
        MODEL_LOD(false, false, true),
        COMBINED_APPROX(true, true, true);

        private final boolean spatial;
        private final boolean temporal;
        private final boolean model;

        FidelityMode(boolean spatial, boolean temporal, boolean model) {
            this.spatial = spatial;
            this.temporal = temporal;
            this.model = model;
        }
        boolean spatial() { return spatial; }
        boolean temporal() { return temporal; }
        boolean model() { return model; }
    }

    public enum FidelityState { EXACT, APPROXIMATE, LOW_ACTIVITY }
    public enum RenderLod { FULL, REGIONAL, CHUNK }

    /** Signed chunk coordinates; floorDiv is required for negative world coordinates. */
    public record RegionKey(long chunkX, long chunkY) implements Comparable<RegionKey> {
        @Override public int compareTo(RegionKey other) {
            int byY = Long.compare(chunkY, other.chunkY);
            return byY != 0 ? byY : Long.compare(chunkX, other.chunkX);
        }
    }

    public record RegionSummary(
            RegionKey key,
            FidelityState fidelity,
            int objectCount,
            int creatureCount,
            int buildingCount,
            int foodCount) { }

    public record RegionPlan(
            RegionKey exactFocus,
            Map<RegionKey, RegionSummary> regions) {
        public RegionPlan {
            Objects.requireNonNull(exactFocus, "exactFocus");
            regions = Collections.unmodifiableMap(new LinkedHashMap<>(regions));
        }
    }

    public record ExperimentConfig(
            long seed,
            int width,
            int height,
            int requestedTicks,
            long focusChunkX,
            long focusChunkY,
            int temporalStride) {
        public ExperimentConfig {
            if (width < 8 || height < 8 || width > 800 || height > 800)
                throw new IllegalArgumentException("World dimensions must be in [8,800].");
            if (requestedTicks < 1 || requestedTicks > 100_000)
                throw new IllegalArgumentException("requestedTicks must be in [1,100000].");
            if (temporalStride < 2 || temporalStride > 64)
                throw new IllegalArgumentException("temporalStride must be in [2,64].");
        }

        public static ExperimentConfig standard() {
            return new ExperimentConfig(20261116L, 320, 200, 60, 0, 0, 2);
        }
    }

    public record OperationMetrics(
            long snapshotObjectViewsBuilt,
            long decisionContextsBuilt,
            long perceivedObjectViews,
            long exactEvolutionPolicyEvaluations,
            long simplifiedEvolutionPolicyEvaluations,
            long skippedDecisionSlots,
            long spatiallyCoarsenedAgentTicks,
            long temporallyCoarsenedAgentTicks) { }

    public record RunReport(
            FidelityMode mode,
            long seed,
            int width,
            int height,
            int requestedTicks,
            int completedTicks,
            List<Integer> teamPopulation,
            int totalPopulation,
            int births,
            int deaths,
            int starvationDeaths,
            int predationKills,
            int foodSpawned,
            int foodCollected,
            int foodRemaining,
            int buildings,
            double storedBuildingResources,
            double buildingDivisions,
            double eliteUnitsProduced,
            int level2UnitsAlive,
            double averageEnergy,
            double averageFitness,
            double averageGeneration,
            int genomeDiversity,
            int gameOver,
            boolean won,
            OperationMetrics operations,
            RegionPlan finalRegionPlan,
            String stateDigest,
            long elapsedMillis) {
        public RunReport {
            teamPopulation = List.copyOf(teamPopulation);
            Objects.requireNonNull(operations, "operations");
            Objects.requireNonNull(finalRegionPlan, "finalRegionPlan");
            Objects.requireNonNull(stateDigest, "stateDigest");
        }
    }

    public record Comparison(
            FidelityMode approximateMode,
            int exactPopulation,
            int approximatePopulation,
            int populationDelta,
            double relativePopulationDelta,
            int birthsDelta,
            int deathsDelta,
            int foodCollectedDelta,
            int buildingsDelta,
            double averageEnergyDelta,
            double averageFitnessDelta,
            boolean sameDigest) { }

    public static RegionKey regionKeyFor(int worldX, int worldY) {
        return new RegionKey(Math.floorDiv((long) worldX, CHUNK_SIZE),
                Math.floorDiv((long) worldY, CHUNK_SIZE));
    }

    /** Camera/render LOD only. This function never enters the fidelity planner. */
    public static RenderLod renderLod(double zoom) {
        if (!Double.isFinite(zoom) || zoom <= 0.0)
            throw new IllegalArgumentException("zoom must be finite and positive.");
        if (zoom >= 7.0) return RenderLod.FULL;
        if (zoom >= 2.0) return RenderLod.REGIONAL;
        return RenderLod.CHUNK;
    }

    /**
     * Build a deterministic sparse-world plan. Empty chunks are included and
     * become LOW_ACTIVITY; active non-focus regions become APPROXIMATE.
     */
    public static RegionPlan planRegions(
            MatrixgameUniversalGridLab_v13_0.GameWorld world,
            long focusChunkX,
            long focusChunkY) {
        Objects.requireNonNull(world, "world");
        RegionKey focus = new RegionKey(focusChunkX, focusChunkY);
        TreeMap<RegionKey, MutableRegion> accumulators = new TreeMap<>();

        long chunksX = ((long) world.width + CHUNK_SIZE - 1) / CHUNK_SIZE;
        long chunksY = ((long) world.height + CHUNK_SIZE - 1) / CHUNK_SIZE;
        for (long cy = 0; cy < chunksY; cy++)
            for (long cx = 0; cx < chunksX; cx++)
                accumulators.put(new RegionKey(cx, cy), new MutableRegion());

        for (MatrixgameUniversalGridLab_v13_0.GameObject object : world.objects) {
            if (!object.alive) continue;
            RegionKey key = regionKeyFor(object.x, object.y);
            MutableRegion region = accumulators.computeIfAbsent(key, ignored -> new MutableRegion());
            region.objects++;
            if ("CREATURE".equals(object.type)) region.creatures++;
            else if ("BUILDING".equals(object.type)) region.buildings++;
            else if ("FOOD".equals(object.type)) region.food++;
        }

        Map<RegionKey, RegionSummary> result = new LinkedHashMap<>();
        for (Map.Entry<RegionKey, MutableRegion> entry : accumulators.entrySet()) {
            RegionKey key = entry.getKey();
            MutableRegion counts = entry.getValue();
            FidelityState state;
            if (key.equals(focus)) state = FidelityState.EXACT;
            else if (counts.creatures > 0 || counts.buildings > 0) state = FidelityState.APPROXIMATE;
            else state = FidelityState.LOW_ACTIVITY;
            result.put(key, new RegionSummary(key, state, counts.objects,
                    counts.creatures, counts.buildings, counts.food));
        }
        return new RegionPlan(focus, result);
    }

    public static RunReport run(FidelityMode mode, ExperimentConfig config) {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(config, "config");
        long started = System.nanoTime();
        MatrixgameUniversalGridLab_v13_0.GameWorld world =
                MatrixgameUniversalGridLab_v13_0.GameWorld.createEvolutionScenario(
                        config.seed(), config.width(), config.height());

        long skippedDecisionSlots = 0;
        long spatiallyCoarsenedAgentTicks = 0;
        long temporallyCoarsenedAgentTicks = 0;
        int completedTicks = 0;

        for (int step = 0; step < config.requestedTicks() && !world.gameOver; step++) {
            RegionPlan plan = planRegions(world, config.focusChunkX(), config.focusChunkY());
            Map<MatrixgameUniversalGridLab_v13_0.GameObject, Boolean> priorSpatial = new LinkedHashMap<>();
            Map<MatrixgameUniversalGridLab_v13_0.GameObject, Boolean> priorModel = new LinkedHashMap<>();
            List<String> temporarilyHumanControlled = new ArrayList<>();

            try {
                for (MatrixgameUniversalGridLab_v13_0.GameObject object : world.objects) {
                    if (!object.alive || !"CREATURE".equals(object.type)) continue;
                    RegionKey key = regionKeyFor(object.x, object.y);
                    RegionSummary region = plan.regions().get(key);
                    boolean approximate = region != null
                            && region.fidelity() == FidelityState.APPROXIMATE;

                    priorSpatial.put(object, object.reducePerceptionForScaling);
                    priorModel.put(object, object.useSimplifiedEvolutionPolicy);

                    object.reducePerceptionForScaling = mode.spatial() && approximate;
                    object.useSimplifiedEvolutionPolicy = mode.model() && approximate;
                    if (mode.spatial() && approximate) spatiallyCoarsenedAgentTicks++;

                    boolean skipThisDecision = mode.temporal() && approximate
                            && Math.floorMod(world.tick, config.temporalStride()) != 0
                            && !world.humanControlledIds.contains(object.id);
                    if (skipThisDecision) {
                        world.humanControlledIds.add(object.id);
                        temporarilyHumanControlled.add(object.id);
                        skippedDecisionSlots++;
                        temporallyCoarsenedAgentTicks++;
                    }
                }

                world.tick();
                completedTicks++;
            } finally {
                for (Map.Entry<MatrixgameUniversalGridLab_v13_0.GameObject, Boolean> entry : priorSpatial.entrySet())
                    entry.getKey().reducePerceptionForScaling = entry.getValue();
                for (Map.Entry<MatrixgameUniversalGridLab_v13_0.GameObject, Boolean> entry : priorModel.entrySet())
                    entry.getKey().useSimplifiedEvolutionPolicy = entry.getValue();
                for (String id : temporarilyHumanControlled)
                    world.humanControlledIds.remove(id);
            }
        }

        RegionPlan finalPlan = planRegions(world, config.focusChunkX(), config.focusChunkY());
        List<MatrixgameUniversalGridLab_v13_0.GameObject> creatures = world.objects.stream()
                .filter(object -> object.alive && object.type.equals("CREATURE")).toList();
        List<Integer> populations = new ArrayList<>();
        for (int team = 0; team < 6; team++) populations.add(world.teamPopulationCount(team));

        double energy = creatures.stream().mapToDouble(o -> o.value("energy")).average().orElse(0.0);
        double fitness = creatures.stream().mapToDouble(o -> o.value("fitness")).average().orElse(0.0);
        double generation = creatures.stream().mapToDouble(o -> o.value("generation")).average().orElse(0.0);
        int diversity = (int) creatures.stream().map(o -> o.genome).filter(Objects::nonNull).distinct().count();
        List<MatrixgameUniversalGridLab_v13_0.GameObject> buildings = world.objects.stream()
                .filter(object -> object.alive && object.type.equals("BUILDING")).toList();

        OperationMetrics operations = new OperationMetrics(
                world.snapshotViewsBuilt,
                world.decisionContextBuilds,
                world.perceivedObjectViews,
                world.exactEvolutionPolicyEvaluations,
                world.simplifiedEvolutionPolicyEvaluations,
                skippedDecisionSlots,
                spatiallyCoarsenedAgentTicks,
                temporallyCoarsenedAgentTicks);

        long elapsedMillis = (System.nanoTime() - started) / 1_000_000L;
        return new RunReport(
                mode, config.seed(), config.width(), config.height(), config.requestedTicks(),
                completedTicks, populations, creatures.size(), world.births, world.deaths,
                world.starvationDeaths, world.predationKills, world.foodSpawned,
                world.foodCollected, world.countType("FOOD"), buildings.size(),
                buildings.stream().mapToDouble(o -> o.value("storedResources")).sum(),
                buildings.stream().mapToDouble(o -> o.value("buildingDivisions")).sum(),
                buildings.stream().mapToDouble(o -> o.value("eliteUnitsProduced")).sum(),
                (int) creatures.stream().filter(o -> o.value("unitLevel") >= 2.0).count(),
                energy, fitness, generation, diversity, world.gameOver ? 1 : 0, world.won,
                operations, finalPlan, stateDigest(world), elapsedMillis);
    }

    public static Comparison compare(RunReport exact, RunReport candidate) {
        Objects.requireNonNull(exact, "exact");
        Objects.requireNonNull(candidate, "candidate");
        if (exact.mode() != FidelityMode.EXACT_REFERENCE)
            throw new IllegalArgumentException("First report must be EXACT_REFERENCE.");
        if (exact.seed() != candidate.seed() || exact.width() != candidate.width()
                || exact.height() != candidate.height() || exact.requestedTicks() != candidate.requestedTicks())
            throw new IllegalArgumentException("Reports must use identical seed, world dimensions and requested ticks.");
        int delta = candidate.totalPopulation() - exact.totalPopulation();
        return new Comparison(candidate.mode(), exact.totalPopulation(), candidate.totalPopulation(),
                delta, delta / (double) Math.max(1, exact.totalPopulation()),
                candidate.births() - exact.births(), candidate.deaths() - exact.deaths(),
                candidate.foodCollected() - exact.foodCollected(),
                candidate.buildings() - exact.buildings(),
                candidate.averageEnergy() - exact.averageEnergy(),
                candidate.averageFitness() - exact.averageFitness(),
                exact.stateDigest().equals(candidate.stateDigest()));
    }

    /** Stable digest of canonical model state; elapsed runtime and camera state are excluded. */
    public static String stateDigest(MatrixgameUniversalGridLab_v13_0.GameWorld world) {
        Objects.requireNonNull(world, "world");
        StringBuilder canonical = new StringBuilder(16_384);
        canonical.append(world.seed).append('|').append(world.width).append('x').append(world.height)
                .append('|').append(world.tick).append('|').append(world.births).append('|')
                .append(world.deaths).append('|').append(world.foodCollected).append('|')
                .append(world.foodSpawned).append('|').append(world.level2UnitsProduced).append('|')
                .append(world.predationKills).append('|').append(world.gameOver).append('|').append(world.won);

        List<MatrixgameUniversalGridLab_v13_0.GameObject> sorted = new ArrayList<>(world.objects);
        sorted.sort(Comparator.comparing(o -> o.id));
        for (MatrixgameUniversalGridLab_v13_0.GameObject object : sorted) {
            canonical.append('\n').append(object.id).append('|').append(object.type).append('|')
                    .append(object.x).append(',').append(object.y).append('|').append(object.alive);
            object.variables.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> canonical.append('|').append(entry.getKey()).append('=')
                            .append(Double.toHexString(entry.getValue())));
            if (object.genome != null) canonical.append("|genome=").append(object.genome);
            object.learnedActionValues.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> canonical.append("|q:").append(entry.getKey()).append('=')
                            .append(Double.toHexString(entry.getValue())));
            object.learnedActionVisits.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> canonical.append("|n:").append(entry.getKey()).append('=').append(entry.getValue()));
        }
        for (int a = 0; a < 6; a++)
            for (int b = 0; b < 6; b++)
                canonical.append("|r").append(a).append(',').append(b).append('=')
                        .append(Double.toHexString(world.teamRelations[a][b]));

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is required by Java 17.", impossible);
        }
    }

    /** Run a deterministic same-seed comparison suite and print a compact metrics table. */
    public static void main(String[] args) {
        int width = args.length > 0 ? Integer.parseInt(args[0]) : 320;
        int height = args.length > 1 ? Integer.parseInt(args[1]) : 200;
        int ticks = args.length > 2 ? Integer.parseInt(args[2]) : 30;
        ExperimentConfig config = new ExperimentConfig(20261116L, width, height, ticks, 0, 0, 2);

        RunReport exact = run(FidelityMode.EXACT_REFERENCE, config);
        printReport(exact, null, null);
        for (FidelityMode mode : List.of(
                FidelityMode.SPATIAL_PERCEPTION_LOD,
                FidelityMode.TEMPORAL_DECISION_LOD,
                FidelityMode.MODEL_LOD,
                FidelityMode.COMBINED_APPROX)) {
            RunReport candidate = run(mode, config);
            printReport(candidate, compare(exact, candidate), exact);
        }
    }

    private static void printReport(RunReport report, Comparison comparison, RunReport exactReference) {
        OperationMetrics ops = report.operations();
        String delta = comparison == null ? "reference"
                : String.format(Locale.ROOT,
                    "popΔ=%+d (%+.1f%%) birthsΔ=%+d deathsΔ=%+d foodΔ=%+d buildingsΔ=%+d "
                    + "ctxΔ=%+d perceivedΔ=%+d",
                    comparison.populationDelta(), comparison.relativePopulationDelta() * 100.0,
                    comparison.birthsDelta(), comparison.deathsDelta(), comparison.foodCollectedDelta(),
                    comparison.buildingsDelta(),
                    ops.decisionContextsBuilt() - exactReference.operations().decisionContextsBuilt(),
                    ops.perceivedObjectViews() - exactReference.operations().perceivedObjectViews());
        System.out.printf(Locale.ROOT,
                "%s | ticks=%d | pop=%d teams=%s | births=%d deaths=%d | food=%d | buildings=%d | "
                + "energy=%.3f fitness=%.3f | contexts=%d perceived=%d | exactPolicy=%d simplePolicy=%d "
                + "skipped=%d | runtime=%dms | digest=%s | %s%n",
                report.mode(), report.completedTicks(), report.totalPopulation(), report.teamPopulation(),
                report.births(), report.deaths(), report.foodCollected(), report.buildings(),
                report.averageEnergy(), report.averageFitness(), ops.decisionContextsBuilt(),
                ops.perceivedObjectViews(), ops.exactEvolutionPolicyEvaluations(),
                ops.simplifiedEvolutionPolicyEvaluations(), ops.skippedDecisionSlots(),
                report.elapsedMillis(), report.stateDigest().substring(0, 12), delta);
    }

    private static final class MutableRegion {
        int objects;
        int creatures;
        int buildings;
        int food;
    }
}
