package rhgr;

import java.util.Map;

public final class AdaptiveEvolutionScaleSelfTest {
    private AdaptiveEvolutionScaleSelfTest() { }

    public static void main(String[] args) {
        int passed = 0;
        testSignedChunkMath(); passed++;
        testRenderZoomDoesNotChangeFidelityPlan(); passed++;
        testRegionStates(); passed++;
        testExactRunIsDeterministic(); passed++;
        testSpatialPerceptionReducesObservedInputs(); passed++;
        testTemporalLodReducesDecisionContexts(); passed++;
        testModelLodUsesSimplifiedPolicy(); passed++;
        testCombinedModeIsReproducible(); passed++;
        testComparisonReportsMeasuredDeltas(); passed++;
        System.out.println("AdaptiveEvolutionScaleSelfTest: " + passed + " test groups passed.");
    }

    private static AdaptiveEvolutionScaleLab.ExperimentConfig config(int ticks) {
        return new AdaptiveEvolutionScaleLab.ExperimentConfig(
                20261116L, 128, 128, ticks, 0, 0, 2);
    }

    private static void testSignedChunkMath() {
        check(AdaptiveEvolutionScaleLab.regionKeyFor(-1, -1)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(-1, -1)), "negative coordinate -1");
        check(AdaptiveEvolutionScaleLab.regionKeyFor(-64, -64)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(-1, -1)), "negative chunk lower edge");
        check(AdaptiveEvolutionScaleLab.regionKeyFor(-65, -65)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(-2, -2)), "negative coordinate below edge");
        check(AdaptiveEvolutionScaleLab.regionKeyFor(63, 63)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(0, 0)), "positive chunk upper edge");
        check(AdaptiveEvolutionScaleLab.regionKeyFor(64, 64)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(1, 1)), "next positive chunk");
    }

    private static void testRenderZoomDoesNotChangeFidelityPlan() {
        MatrixgameUniversalGridLab_v13_0.GameWorld world =
                MatrixgameUniversalGridLab_v13_0.GameWorld.createEvolutionScenario(20261116L, 128, 128);
        AdaptiveEvolutionScaleLab.RegionPlan before =
                AdaptiveEvolutionScaleLab.planRegions(world, 0, 0);
        AdaptiveEvolutionScaleLab.RenderLod near = AdaptiveEvolutionScaleLab.renderLod(28.0);
        AdaptiveEvolutionScaleLab.RenderLod middle = AdaptiveEvolutionScaleLab.renderLod(3.0);
        AdaptiveEvolutionScaleLab.RenderLod far = AdaptiveEvolutionScaleLab.renderLod(0.5);
        AdaptiveEvolutionScaleLab.RegionPlan after =
                AdaptiveEvolutionScaleLab.planRegions(world, 0, 0);
        check(near == AdaptiveEvolutionScaleLab.RenderLod.FULL, "near view uses full render LOD");
        check(middle == AdaptiveEvolutionScaleLab.RenderLod.REGIONAL, "middle view uses regional render LOD");
        check(far == AdaptiveEvolutionScaleLab.RenderLod.CHUNK, "far view uses chunk render LOD");
        check(before.equals(after), "camera zoom must not alter simulation fidelity plan");
    }

    private static void testRegionStates() {
        MatrixgameUniversalGridLab_v13_0.GameWorld world =
                MatrixgameUniversalGridLab_v13_0.GameWorld.createEvolutionScenario(88L, 320, 200);
        // Retain one exact focus zone and one remote active zone; make a distant chunk inactive.
        Set<AdaptiveEvolutionScaleLab.RegionKey> activeZones = Set.of(
                new AdaptiveEvolutionScaleLab.RegionKey(0, 0),
                new AdaptiveEvolutionScaleLab.RegionKey(2, 0));
        world.objects.removeIf(object ->
                ("CREATURE".equals(object.type) || "BUILDING".equals(object.type))
                        && !activeZones.contains(AdaptiveEvolutionScaleLab.regionKeyFor(object.x, object.y)));
        world.objects.removeIf(object -> "FOOD".equals(object.type)
                && AdaptiveEvolutionScaleLab.regionKeyFor(object.x, object.y)
                .equals(new AdaptiveEvolutionScaleLab.RegionKey(4, 3)));
        AdaptiveEvolutionScaleLab.RegionPlan plan =
                AdaptiveEvolutionScaleLab.planRegions(world, 0, 0);
        check(plan.regions().get(new AdaptiveEvolutionScaleLab.RegionKey(0, 0)).fidelity()
                == AdaptiveEvolutionScaleLab.FidelityState.EXACT, "focus region must be exact");
        check(plan.regions().get(new AdaptiveEvolutionScaleLab.RegionKey(2, 0)).fidelity()
                == AdaptiveEvolutionScaleLab.FidelityState.APPROXIMATE,
                "remote region containing creatures must be approximate");
        check(plan.regions().get(new AdaptiveEvolutionScaleLab.RegionKey(4, 3)).fidelity()
                == AdaptiveEvolutionScaleLab.FidelityState.LOW_ACTIVITY, "empty remote region is low activity");
    }

    private static void testExactRunIsDeterministic() {
        AdaptiveEvolutionScaleLab.RunReport a = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.EXACT_REFERENCE, config(18));
        AdaptiveEvolutionScaleLab.RunReport b = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.EXACT_REFERENCE, config(18));
        check(a.stateDigest().equals(b.stateDigest()), "exact mode must be reproducible for identical seeds");
        check(a.completedTicks() == 18 && b.completedTicks() == 18, "exact mode advances each requested base tick");
        check(a.operations().skippedDecisionSlots() == 0, "exact mode never skips decisions");
        check(a.operations().simplifiedEvolutionPolicyEvaluations() == 0,
                "exact mode never selects simplified evolution policy");
    }

    private static void testSpatialPerceptionReducesObservedInputs() {
        AdaptiveEvolutionScaleLab.RunReport exact = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.EXACT_REFERENCE, config(18));
        AdaptiveEvolutionScaleLab.RunReport spatial = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.SPATIAL_PERCEPTION_LOD, config(18));
        check(spatial.operations().spatiallyCoarsenedAgentTicks() > 0,
                "spatial mode must affect agents in remote active regions");
        check(spatial.operations().perceivedObjectViews() < exact.operations().perceivedObjectViews(),
                "spatial mode should reduce total perceived object views in this fixed fixture");
        check(spatial.completedTicks() == exact.completedTicks(),
                "spatial mode still advances every exact world tick");
    }

    private static void testTemporalLodReducesDecisionContexts() {
        AdaptiveEvolutionScaleLab.RunReport exact = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.EXACT_REFERENCE, config(18));
        AdaptiveEvolutionScaleLab.RunReport temporal = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.TEMPORAL_DECISION_LOD, config(18));
        check(temporal.operations().skippedDecisionSlots() > 0,
                "temporal mode must skip peripheral decision slots");
        check(temporal.operations().decisionContextsBuilt() < exact.operations().decisionContextsBuilt(),
                "temporal mode must reduce decision-context construction");
        check(temporal.completedTicks() == exact.completedTicks(),
                "temporal mode keeps all base world/lifecycle ticks");
    }

    private static void testModelLodUsesSimplifiedPolicy() {
        AdaptiveEvolutionScaleLab.RunReport model = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.MODEL_LOD, config(18));
        check(model.operations().simplifiedEvolutionPolicyEvaluations() > 0,
                "model LOD must evaluate the simple EvolutionController on remote agents");
        check(model.completedTicks() == 18, "model LOD keeps all base world ticks");
    }

    private static void testCombinedModeIsReproducible() {
        AdaptiveEvolutionScaleLab.RunReport a = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.COMBINED_APPROX, config(18));
        AdaptiveEvolutionScaleLab.RunReport b = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.COMBINED_APPROX, config(18));
        check(a.stateDigest().equals(b.stateDigest()),
                "combined approximation must be deterministic for a fixed seed and configuration");
        check(a.operations().skippedDecisionSlots() > 0, "combined mode must apply temporal LOD");
        check(a.operations().simplifiedEvolutionPolicyEvaluations() > 0,
                "combined mode must apply model LOD");
        check(a.operations().spatiallyCoarsenedAgentTicks() > 0,
                "combined mode must apply spatial perception LOD");
    }

    private static void testComparisonReportsMeasuredDeltas() {
        AdaptiveEvolutionScaleLab.RunReport exact = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.EXACT_REFERENCE, config(12));
        AdaptiveEvolutionScaleLab.RunReport candidate = AdaptiveEvolutionScaleLab.run(
                AdaptiveEvolutionScaleLab.FidelityMode.SPATIAL_PERCEPTION_LOD, config(12));
        AdaptiveEvolutionScaleLab.Comparison comparison = AdaptiveEvolutionScaleLab.compare(exact, candidate);
        check(comparison.approximateMode() == AdaptiveEvolutionScaleLab.FidelityMode.SPATIAL_PERCEPTION_LOD,
                "comparison must identify the tested approximation");
        check(Double.isFinite(comparison.relativePopulationDelta()),
                "relative population delta must be finite");
        check(comparison.sameDigest() == exact.stateDigest().equals(candidate.stateDigest()),
                "comparison digest status must match the canonical state digests");
        System.out.printf(java.util.Locale.ROOT,
                "SAMPLE_COMPARE %s popDelta=%+d relativePopulationDelta=%+.4f birthsDelta=%+d "
                + "deathsDelta=%+d foodDelta=%+d buildingsDelta=%+d energyDelta=%+.4f fitnessDelta=%+.4f%n",
                comparison.approximateMode(), comparison.populationDelta(),
                comparison.relativePopulationDelta(), comparison.birthsDelta(), comparison.deathsDelta(),
                comparison.foodCollectedDelta(), comparison.buildingsDelta(),
                comparison.averageEnergyDelta(), comparison.averageFitnessDelta());
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("ADAPTIVE SCALE TEST FAILED: " + message);
    }
}
