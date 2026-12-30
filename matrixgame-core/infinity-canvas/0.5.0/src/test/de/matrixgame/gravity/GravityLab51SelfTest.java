package de.matrixgame.gravity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Deterministic MODEL checks for the 51-core / six-satellite scenario. */
public final class GravityLab51SelfTest {
    private static int passed;

    private GravityLab51SelfTest() { }

    public static void main(String[] args) {
        testFiftyOneUniqueModuleCoordinates();
        testSecondMomentIsIsotropic();
        testFourthMomentRecordsCubicAnisotropy();
        testIcosahedralShellHasFourthOrderIsotropy();
        testRecursiveModuleCountsAndRandomMassLedger();
        testModuleTreeForceConvergesToDirectSummation();
        testDynamicBarnesHutMatchesDirectAndReducesWork();
        testDynamicTreeTrajectoryAndConservationDiagnostics();
        testDynamicBarnesHutThetaParetoSweep();
        testMutualBarnesHutConservesInstantaneousMomentumAndTorque();
        testMutualBarnesHutMultiSeedAccuracyAndCost();
        testMutualBarnesHutLongerConservationRun();
        testGravityEnginesWallClockProbe();
        testHydrogenicOrbitalProbabilityAndNodes();
        testOrbitalMassGridAndGravitationalMultipoles();
        testGaussianCubeElectronDensityImport();
        testHydrogenicGridResolutionConvergence();
        testDynamicBarnesHutMultiSeedSweep();
        testDynamicBarnesHutCloseEncounterSoftening();
        testIcosahedralFarFieldImprovesOnCubic51Set();
        testGeometryCandidateAuditComparesCommonObjective();
        testNewtonianSimilarityScalingIsCovariant();
        testEnergyNormalizationIsWellConditionedNearZeroTotalEnergy();
        testEqualVolumeSphereRadius();
        testResidualMassLedgerIsExactByConstruction();
        testSixSatellitePairsStartWithZeroNetLinearMomentum();
        testOrbitRadiusAndVelocityScaleAreConfigurable();
        testEncounterGuardRespondsToDistanceAndRelativeSpeed();
        testStepDoublingRejectsAnInaccurateLargeStep();
        testAdaptiveRunStaysFiniteAndTracksInvariants();
        testSnapshotCarriesModelProvenance();
        System.out.println("Gravity Lab 51 / 6 self-tests: " + passed + " passed.");
    }

    private static void testGeometryCandidateAuditComparesCommonObjective() {
        List<GravityGeometryCandidateAudit.CandidateSummary> summaries =
                GravityGeometryCandidateAudit.measureCandidates();
        check(summaries.size() == 5,
                "geometry audit compares six, eight, twelve, twenty-seven and fifty-one point candidates");
        String[] names = {"six-axes", "eight-corners", "icosahedral-12",
                "27-grid-core", "51-grid-plus-shell"};
        int[] counts = {6, 8, 12, 27, 51};
        for (int i = 0; i < summaries.size(); i++) {
            GravityGeometryCandidateAudit.CandidateSummary summary = summaries.get(i);
            check(summary.name().equals(names[i]) && summary.pointCount() == counts[i],
                    "geometry candidate identity and point count: " + names[i]);
            check(summary.centroidResidual() < 1e-12,
                    "geometry candidate has zero centre of mass: " + names[i]);
            check(summary.secondMomentIsotropyResidual() < 1e-12,
                    "geometry candidate has isotropic second moment: " + names[i]);
            for (int radius = 0; radius < 4; radius++) {
                check(Double.isFinite(summary.rmsFieldError(radius))
                                && Double.isFinite(summary.maximumFieldError(radius)),
                        "geometry candidate field errors are finite: " + names[i]);
                check(summary.maximumFieldError(radius) >= summary.rmsFieldError(radius),
                        "geometry maximum field error bounds its RMS: " + names[i]);
            }
        }
        GravityGeometryCandidateAudit.CandidateSummary ico = summaries.get(2);
        GravityGeometryCandidateAudit.CandidateSummary core27 = summaries.get(3);
        GravityGeometryCandidateAudit.CandidateSummary module51 = summaries.get(4);
        near(ico.fourthMomentRatio(), 3.0, 1e-12,
                "icosahedral shell fourth-order isotropy");
        near(core27.fourthMomentRatio(), 1.5, 1e-12,
                "27-grid fourth-order anisotropy");
        near(module51.fourthMomentRatio(), 3.5, 1e-12,
                "51-point fourth-order anisotropy");
        check(module51.rmsFieldError(1) < ico.rmsFieldError(1),
                "51-point module is more accurate than icosahedral shell at r/R=2");
        check(ico.rmsFieldError(3) < module51.rmsFieldError(3),
                "icosahedral shell is more accurate than 51-point module at r/R=5");
        check(module51.rmsFieldError(1) < core27.rmsFieldError(1),
                "51-point module improves on 27-grid core at r/R=2");
        System.out.println("Geometry candidate comparison:");
        for (GravityGeometryCandidateAudit.CandidateSummary summary : summaries) {
            System.out.print(summary.toReport());
        }
    }

    private static void testFiftyOneUniqueModuleCoordinates() {
        List<Vec3> points = GravityLab51Scenario.moduleOffsets(1.0);
        Set<String> unique = new HashSet<String>();
        for (Vec3 p : points) unique.add(p.x() + "," + p.y() + "," + p.z());
        check(points.size() == 51 && unique.size() == 51, "51 unique module coordinates");
    }

    private static void testSecondMomentIsIsotropic() {
        List<Vec3> points = GravityLab51Scenario.moduleOffsets(1.0);
        double xx = 0, yy = 0, zz = 0, xy = 0, xz = 0, yz = 0;
        double sx = 0, sy = 0, sz = 0;
        for (Vec3 p : points) {
            sx += p.x(); sy += p.y(); sz += p.z();
            xx += p.x() * p.x(); yy += p.y() * p.y(); zz += p.z() * p.z();
            xy += p.x() * p.y(); xz += p.x() * p.z(); yz += p.y() * p.z();
        }
        near(sx, 0.0, 1e-12, "module centroid x");
        near(sy, 0.0, 1e-12, "module centroid y");
        near(sz, 0.0, 1e-12, "module centroid z");
        near(xx, 58.0, 1e-12, "second moment xx");
        near(yy, 58.0, 1e-12, "second moment yy");
        near(zz, 58.0, 1e-12, "second moment zz");
        near(xy, 0.0, 1e-12, "second moment xy");
        near(xz, 0.0, 1e-12, "second moment xz");
        near(yz, 0.0, 1e-12, "second moment yz");
        pass();
    }

    private static void testFourthMomentRecordsCubicAnisotropy() {
        GravityLab51GeometryAudit.Summary audit = GravityLab51GeometryAudit.measure(1.0);
        near(audit.fourthPure(0), 154.0, 1e-12, "fourth pure moment xxxx");
        near(audit.fourthPure(1), 154.0, 1e-12, "fourth pure moment yyyy");
        near(audit.fourthPure(2), 154.0, 1e-12, "fourth pure moment zzzz");
        near(audit.fourthMixed(0, 1), 44.0, 1e-12, "fourth mixed moment xxyy");
        near(audit.fourthMixed(0, 2), 44.0, 1e-12, "fourth mixed moment xxzz");
        near(audit.fourthMixed(1, 2), 44.0, 1e-12, "fourth mixed moment yyzz");
        near(audit.fourthOrderIsotropyRatio(), 3.5, 1e-12, "fourth-order moment ratio");
        near(audit.fourthOrderCubicResidual(), 22.0, 1e-12, "fourth-order cubic residual");
        check(audit.fourthOrderIsotropyRatio() != 3.0,
                "second-moment isotropy does not imply full rotational isotropy");
        check(audit.radialShellCounts().get(0.0) == 1
                        && audit.radialShellCounts().get(1.0) == 6
                        && audit.radialShellCounts().get(2.0) == 12
                        && audit.radialShellCounts().get(3.0) == 8
                        && audit.radialShellCounts().get(5.0) == 24,
                "radial shell occupancy is exactly 1/6/12/8/24");
    }


    private static void testIcosahedralShellHasFourthOrderIsotropy() {
        List<Vec3> directions = GravityFractalModuleLab.icosahedralDirectionsForAudit();
        check(directions.size() == 12, "icosahedral shell has 12 directions");
        double sx = 0.0, sy = 0.0, sz = 0.0;
        double xx = 0.0, yy = 0.0, zz = 0.0, xy = 0.0, xz = 0.0, yz = 0.0;
        double xxxx = 0.0, yyyy = 0.0, zzzz = 0.0;
        double xxyy = 0.0, xxzz = 0.0, yyzz = 0.0;
        double xxxxxx = 0.0, xxxxyy = 0.0;
        for (Vec3 point : directions) {
            sx += point.x(); sy += point.y(); sz += point.z();
            xx += point.x() * point.x(); yy += point.y() * point.y(); zz += point.z() * point.z();
            xy += point.x() * point.y(); xz += point.x() * point.z(); yz += point.y() * point.z();
            xxxx += Math.pow(point.x(), 4); yyyy += Math.pow(point.y(), 4);
            zzzz += Math.pow(point.z(), 4);
            xxyy += point.x() * point.x() * point.y() * point.y();
            xxzz += point.x() * point.x() * point.z() * point.z();
            yyzz += point.y() * point.y() * point.z() * point.z();
            xxxxxx += Math.pow(point.x(), 6);
            xxxxyy += Math.pow(point.x(), 4) * point.y() * point.y();
        }
        near(sx, 0.0, 1e-12, "icosahedral centroid x");
        near(sy, 0.0, 1e-12, "icosahedral centroid y");
        near(sz, 0.0, 1e-12, "icosahedral centroid z");
        near(xx, 4.0, 1e-12, "icosahedral second moment xx");
        near(yy, 4.0, 1e-12, "icosahedral second moment yy");
        near(zz, 4.0, 1e-12, "icosahedral second moment zz");
        near(xy, 0.0, 1e-12, "icosahedral second moment xy");
        near(xz, 0.0, 1e-12, "icosahedral second moment xz");
        near(yz, 0.0, 1e-12, "icosahedral second moment yz");
        near(xxxx, 2.4, 1e-12, "icosahedral fourth pure xxxx");
        near(yyyy, 2.4, 1e-12, "icosahedral fourth pure yyyy");
        near(zzzz, 2.4, 1e-12, "icosahedral fourth pure zzzz");
        near(xxyy, 0.8, 1e-12, "icosahedral fourth mixed xxyy");
        near(xxzz, 0.8, 1e-12, "icosahedral fourth mixed xxzz");
        near(yyzz, 0.8, 1e-12, "icosahedral fourth mixed yyzz");
        near(xxxx / xxyy, 3.0, 1e-12, "icosahedral fourth-order isotropy ratio");
        near(xxxxxx, 1.6, 1e-12, "icosahedral sixth pure moment");
        near(xxxxxx / xxxxyy, 5.0 + Math.sqrt(5.0), 1e-12,
                "icosahedral sixth-order anisotropy ratio");
    }

    private static void testRecursiveModuleCountsAndRandomMassLedger() {
        int[] expectedCounts = {1, 12, 144, 1728, 20736};
        for (int depth = 0; depth < expectedCounts.length; depth++) {
            GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                    42L, depth, 10.0, 1.0, 0.30, 0.34, 0.5, 2.0);
            check(model.leafCount() == expectedCounts[depth],
                    "12-ary module count at depth " + depth);
            near(model.totalMass(), 10.0, 1e-12, "module total mass");
            check(model.centerOfMass().norm() < 1e-10,
                    "random radial-shell masses preserve the global centre of mass");
            check(model.boundingRadius() <= model.nominalRadius() + 1e-10,
                    "recursive children remain inside the parent support radius");
        }

        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 10.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        double minimumMass = Double.POSITIVE_INFINITY;
        double maximumMass = 0.0;
        double summedMass = 0.0;
        for (MassPoint leaf : model.leaves()) {
            minimumMass = Math.min(minimumMass, leaf.mass());
            maximumMass = Math.max(maximumMass, leaf.mass());
            summedMass += leaf.mass();
        }
        check(model.massShellCount() > 1, "radial shells receive seeded mass multipliers");
        check(maximumMass / minimumMass > 1.1,
                "random shell masses create real but bounded submass contrasts");
        near(summedMass, 10.0, 1e-10, "random shell masses renormalize to exact module mass");

        List<GravityFractalModuleLab.DensityBin> profile = model.densityProfile(16);
        check(profile.size() == 16, "radial density profile has requested bin count");
        near(profile.get(profile.size() - 1).cumulativeMass(), 10.0, 1e-10,
                "radial density profile conserves total mass");
        for (GravityFractalModuleLab.DensityBin bin : profile) {
            check(Double.isFinite(bin.density()) && bin.density() >= 0.0,
                    "radial density bins remain finite and non-negative");
        }
    }

    private static void testModuleTreeForceConvergesToDirectSummation() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        Vec3 probe = new Vec3(4.0 * model.boundingRadius(), 0.0, 0.0);
        Vec3 exact = GravityFractalModuleLab.directAcceleration(model.leaves(), probe, 1.0);
        GravityFractalModuleLab.FieldEstimate uncompressed =
                model.accelerationAt(probe, 1.0, 0.0);
        nearVectorRelative(uncompressed.acceleration(), exact, 2e-13,
                "theta zero module traversal equals direct summation");
        check(uncompressed.leafInteractions() == model.leafCount(),
                "theta zero visits every leaf");

        GravityFractalModuleLab.FieldEstimate compressed =
                model.accelerationAt(probe, 1.0, 0.50);
        check(compressed.acceptedModules() > 0,
                "finite opening angle accepts a distant aggregate module");
        check(compressed.sourceEvaluations() < model.leafCount(),
                "module aggregation reduces source evaluations");
        check(GravityFractalModuleLab.relativeFieldError(compressed.acceleration(), exact) < 2e-4,
                "far-field module approximation remains within the tested error budget");
    }


    private static void testDynamicBarnesHutMatchesDirectAndReducesWork() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        List<MassPoint> bodies = model.leaves();
        GravityConfig gravity = new GravityConfig(1.0, 0.005);
        Vec3[] direct = GravityEngine.accelerations(bodies, gravity);
        BarnesHutGravityEngine.AccelerationResult exactTree =
                BarnesHutGravityEngine.accelerations(bodies, gravity, 0.0);
        Vec3[] exactTreeValues = exactTree.accelerations();
        for (int i = 0; i < direct.length; i++) {
            nearVectorRelative(exactTreeValues[i], direct[i], 2e-12,
                    "dynamic tree theta=0 acceleration equals direct force");
        }
        check(exactTree.directInteractions() == (long) bodies.size() * (bodies.size() - 1),
                "theta=0 dynamic tree evaluates every ordered source-target pair");

        BarnesHutGravityEngine.AccelerationResult fineApproximation =
                BarnesHutGravityEngine.accelerations(bodies, gravity, 0.25);
        BarnesHutGravityEngine.AccelerationResult approximate =
                BarnesHutGravityEngine.accelerations(bodies, gravity, 0.50);
        Vec3[] fineValues = fineApproximation.accelerations();
        Vec3[] approximateValues = approximate.accelerations();
        double fineMaximumRelativeError = 0.0;
        double maximumRelativeError = 0.0;
        for (int i = 0; i < direct.length; i++) {
            double denominator = Math.max(1e-12, direct[i].norm());
            fineMaximumRelativeError = Math.max(fineMaximumRelativeError,
                    fineValues[i].subtract(direct[i]).norm() / denominator);
            maximumRelativeError = Math.max(maximumRelativeError,
                    approximateValues[i].subtract(direct[i]).norm() / denominator);
        }
        System.out.printf(java.util.Locale.ROOT,
                "Dynamic Barnes-Hut force: N=%d theta025 maxRelativeError=%.6g costRatio=%.6g; "
                        + "theta050 maxRelativeError=%.6g costRatio=%.6g%n",
                bodies.size(), fineMaximumRelativeError,
                (double) fineApproximation.sourceEvaluations()
                        / fineApproximation.directPairEvaluationBudget(),
                maximumRelativeError,
                (double) approximate.sourceEvaluations()
                        / approximate.directPairEvaluationBudget());
        check(approximate.acceptedModules() > 0,
                "dynamic Barnes-Hut accepts distant modules for at least some targets");
        check(approximate.sourceEvaluations() < approximate.directPairEvaluationBudget(),
                "dynamic Barnes-Hut reduces source evaluations against direct summation");
        check(maximumRelativeError < 0.05,
                "dynamic Barnes-Hut maximum acceleration error stays below 5 percent at theta=0.50");

        GravityState initial = new GravityState(0.0, bodies);
        double dt = 1e-5;
        GravityState directNext = GravityEngine.step(initial, gravity, dt);
        BarnesHutGravityEngine.StepResult treeNext =
                BarnesHutGravityEngine.step(initial, gravity, dt, 0.0);
        check(treeNext.state().bodies().size() == directNext.bodies().size(),
                "dynamic tree Verlet preserves the body count");
        for (int i = 0; i < directNext.bodies().size(); i++) {
            nearVectorRelative(treeNext.state().bodies().get(i).position(),
                    directNext.bodies().get(i).position(), 2e-12,
                    "dynamic tree theta=0 Verlet position equals direct");
            nearVectorRelative(treeNext.state().bodies().get(i).velocity(),
                    directNext.bodies().get(i).velocity(), 2e-12,
                    "dynamic tree theta=0 Verlet velocity equals direct");
        }
        check(treeNext.totalSourceEvaluations()
                        == 2L * bodies.size() * (bodies.size() - 1),
                "two-force-evaluation Verlet step records its exact direct work budget");
    }


    private static void testDynamicTreeTrajectoryAndConservationDiagnostics() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        Vec3 rotationAxis = new Vec3(0.31, 0.53, 0.77);
        rotationAxis = rotationAxis.scale(1.0 / rotationAxis.norm());
        List<MassPoint> movingBodies = new java.util.ArrayList<MassPoint>();
        for (MassPoint body : model.leaves()) {
            Vec3 velocity = rotationAxis.cross(body.position()).scale(0.04);
            movingBodies.add(body.withKinematics(body.position(), velocity));
        }
        GravityState directState = new GravityState(0.0, movingBodies);
        GravityState treeState = directState;
        GravityConfig gravity = new GravityConfig(1.0, 0.01);
        GravityDiagnostics.Summary initial = GravityDiagnostics.measure(directState, gravity);
        double dt = 1e-4;
        int steps = 8;
        long treeEvaluations = 0L;
        double theta = 0.50;
        for (int step = 0; step < steps; step++) {
            directState = GravityEngine.step(directState, gravity, dt);
            BarnesHutGravityEngine.StepResult result =
                    BarnesHutGravityEngine.step(treeState, gravity, dt, theta);
            treeState = result.state();
            treeEvaluations += result.totalSourceEvaluations();
        }
        GravityDiagnostics.Summary directFinal = GravityDiagnostics.measure(directState, gravity);
        GravityDiagnostics.Summary treeFinal = GravityDiagnostics.measure(treeState, gravity);

        double positionSquared = 0.0;
        double velocitySquared = 0.0;
        double directSpeedSquared = 0.0;
        for (int i = 0; i < directState.bodies().size(); i++) {
            MassPoint directBody = directState.bodies().get(i);
            MassPoint treeBody = treeState.bodies().get(i);
            positionSquared += treeBody.position().subtract(directBody.position()).normSquared();
            velocitySquared += treeBody.velocity().subtract(directBody.velocity()).normSquared();
            directSpeedSquared += directBody.velocity().normSquared();
        }
        double positionRms = Math.sqrt(positionSquared / directState.bodies().size())
                / model.boundingRadius();
        double velocityRms = Math.sqrt(velocitySquared
                / directState.bodies().size())
                / Math.max(1e-12, Math.sqrt(directSpeedSquared / directState.bodies().size()));
        double treeEnergyDrift = Math.abs(GravityLab51ParameterSweep.normalizedEnergyChange(
                initial, treeFinal));
        double directEnergyDrift = Math.abs(GravityLab51ParameterSweep.normalizedEnergyChange(
                initial, directFinal));
        double treeMomentumDrift = treeFinal.linearMomentum().subtract(initial.linearMomentum()).norm();
        double directMomentumDrift = directFinal.linearMomentum().subtract(initial.linearMomentum()).norm();
        double initialAngularMomentumNorm = Math.max(1e-12, initial.angularMomentum().norm());
        double treeAngularMomentumDrift = treeFinal.angularMomentum()
                .subtract(initial.angularMomentum()).norm() / initialAngularMomentumNorm;
        double directAngularMomentumDrift = directFinal.angularMomentum()
                .subtract(initial.angularMomentum()).norm() / initialAngularMomentumNorm;
        long directBudget = 2L * steps * movingBodies.size() * (movingBodies.size() - 1);

        System.out.printf(java.util.Locale.ROOT,
                "Dynamic tree trajectory: N=%d steps=%d theta=%.2f positionRms/R=%.6g velocityRms/V=%.6g%n",
                movingBodies.size(), steps, theta, positionRms, velocityRms);
        System.out.printf(java.util.Locale.ROOT,
                "Dynamic tree costs: sourceEvaluations=%d directBudget=%d ratio=%.6g%n",
                treeEvaluations, directBudget, (double) treeEvaluations / directBudget);
        System.out.printf(java.util.Locale.ROOT,
                "Dynamic tree diagnostics: energyDriftTree=%.6g energyDriftDirect=%.6g "
                        + "momentumDriftTree=%.6g momentumDriftDirect=%.6g "
                        + "angularMomentumDriftTree=%.6g angularMomentumDriftDirect=%.6g%n",
                treeEnergyDrift, directEnergyDrift, treeMomentumDrift, directMomentumDrift,
                treeAngularMomentumDrift, directAngularMomentumDrift);

        check(Double.isFinite(positionRms) && Double.isFinite(velocityRms),
                "dynamic tree trajectory discrepancies are finite");
        check(positionRms < 0.02,
                "dynamic tree position RMS remains below 2 percent of root radius over the test window");
        check(velocityRms < 0.10,
                "dynamic tree velocity RMS remains below 10 percent of reference RMS speed");
        check(treeEvaluations < directBudget,
                "dynamic tree multi-step run uses fewer source evaluations than direct summation");
        check(Double.isFinite(treeEnergyDrift) && Double.isFinite(treeMomentumDrift)
                        && Double.isFinite(treeAngularMomentumDrift),
                "dynamic tree energy, linear-momentum and angular-momentum diagnostics remain finite");
        check(directAngularMomentumDrift < 1e-10,
                "direct reference angular-momentum drift remains small over the short test window");
        check(directEnergyDrift < 1e-6,
                "direct reference energy diagnostic remains small over the short test window");
        check(directMomentumDrift < 1e-10,
                "direct reference momentum drift remains small over the short test window");
    }

    private static void testMutualBarnesHutConservesInstantaneousMomentumAndTorque() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        List<MassPoint> bodies = model.leaves();
        GravityConfig gravity = new GravityConfig(1.0, 0.01);
        Vec3[] direct = GravityEngine.accelerations(bodies, gravity);

        MutualBarnesHutGravityEngine.AccelerationResult exact =
                MutualBarnesHutGravityEngine.accelerations(bodies, gravity, 0.0);
        Vec3[] exactValues = exact.accelerations();
        for (int i = 0; i < direct.length; i++) {
            nearVectorRelative(exactValues[i], direct[i], 3e-12,
                    "mutual tree theta=0 acceleration equals direct force");
        }
        check(exact.directPairInteractions() == (long) bodies.size()
                        * (bodies.size() - 1) / 2L,
                "mutual tree theta=0 evaluates every unordered direct pair exactly once");

        MutualBarnesHutGravityEngine.AccelerationResult approximate =
                MutualBarnesHutGravityEngine.accelerations(bodies, gravity, 0.50);
        Vec3[] approximateValues = approximate.accelerations();
        double maximumRelativeError = 0.0;
        Vec3 netForce = Vec3.ZERO;
        Vec3 netTorque = Vec3.ZERO;
        double forceScale = 0.0;
        double torqueScale = 0.0;
        for (int i = 0; i < bodies.size(); i++) {
            double denominator = Math.max(1e-12, direct[i].norm());
            maximumRelativeError = Math.max(maximumRelativeError,
                    approximateValues[i].subtract(direct[i]).norm() / denominator);
            Vec3 force = approximateValues[i].scale(bodies.get(i).mass());
            Vec3 torque = bodies.get(i).position().cross(force);
            netForce = netForce.add(force);
            netTorque = netTorque.add(torque);
            forceScale += force.norm();
            torqueScale += torque.norm();
        }
        double relativeForceResidual = netForce.norm() / Math.max(1e-12, forceScale);
        double relativeTorqueResidual = netTorque.norm() / Math.max(1e-12, torqueScale);
        System.out.printf(java.util.Locale.ROOT,
                "Mutual Barnes-Hut: theta=0.50 maxRelativeError=%.6g "
                        + "interactionRatio=%.6g acceptedCellPairs=%d "
                        + "relativeForceResidual=%.6g relativeTorqueResidual=%.6g%n",
                maximumRelativeError,
                (double) approximate.interactionCount() / approximate.directPairBudget(),
                approximate.acceptedCellPairs(), relativeForceResidual, relativeTorqueResidual);
        check(approximate.acceptedCellPairs() > 0,
                "mutual Barnes-Hut accepts at least one distant cell pair");
        check(Double.isFinite(maximumRelativeError) && maximumRelativeError < 0.25,
                "mutual Barnes-Hut force approximation remains finite and within 25 percent");
        check(relativeForceResidual < 1e-11,
                "mutual cell-cell interactions preserve total force to roundoff");
        check(relativeTorqueResidual < 1e-11,
                "mutual cell-cell interactions preserve total torque to roundoff");

        Vec3 rotationAxis = new Vec3(0.31, 0.53, 0.77);
        rotationAxis = rotationAxis.scale(1.0 / rotationAxis.norm());
        List<MassPoint> moving = new java.util.ArrayList<MassPoint>();
        for (MassPoint body : bodies) {
            moving.add(body.withKinematics(body.position(),
                    rotationAxis.cross(body.position()).scale(0.04)));
        }
        GravityState initial = new GravityState(0.0, moving);
        GravityDiagnostics.Summary before = GravityDiagnostics.measure(initial, gravity);
        MutualBarnesHutGravityEngine.StepResult advanced =
                MutualBarnesHutGravityEngine.step(initial, gravity, 1e-4, 0.50);
        GravityDiagnostics.Summary after = GravityDiagnostics.measure(advanced.state(), gravity);
        double angularDrift = after.angularMomentum().subtract(before.angularMomentum()).norm()
                / Math.max(1e-12, before.angularMomentum().norm());
        double momentumDrift = after.linearMomentum().subtract(before.linearMomentum()).norm();
        double energyDrift = Math.abs(GravityLab51ParameterSweep.normalizedEnergyChange(before, after));
        System.out.printf(java.util.Locale.ROOT,
                "Mutual Barnes-Hut one-step drift: angularMomentum=%.6g linearMomentum=%.6g "
                        + "normalizedEnergy=%.6g%n",
                angularDrift, momentumDrift, energyDrift);
        check(angularDrift < 1e-10,
                "mutual tree one-step angular momentum is conserved to numerical tolerance");
        check(momentumDrift < 1e-10,
                "mutual tree one-step linear momentum is conserved to numerical tolerance");
        check(Double.isFinite(energyDrift),
                "mutual tree one-step energy diagnostic remains finite");
    }

    private static void testDynamicBarnesHutThetaParetoSweep() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        List<MassPoint> bodies = model.leaves();
        GravityConfig gravity = new GravityConfig(1.0, 0.01);
        Vec3[] direct = GravityEngine.accelerations(bodies, gravity);
        double[] openingAngles = {0.0, 0.10, 0.15, 0.20, 0.25, 0.35, 0.50, 0.65, 0.80};
        long previousEvaluations = Long.MAX_VALUE;
        System.out.println("Barnes-Hut Pareto sweep: theta, maxRelativeAccelerationError, costRatio");
        for (double theta : openingAngles) {
            BarnesHutGravityEngine.AccelerationResult tree =
                    BarnesHutGravityEngine.accelerations(bodies, gravity, theta);
            Vec3[] approximate = tree.accelerations();
            double maximumRelativeError = 0.0;
            for (int i = 0; i < direct.length; i++) {
                double denominator = Math.max(1e-12, direct[i].norm());
                maximumRelativeError = Math.max(maximumRelativeError,
                        approximate[i].subtract(direct[i]).norm() / denominator);
            }
            double costRatio = (double) tree.sourceEvaluations()
                    / tree.directPairEvaluationBudget();
            System.out.printf(java.util.Locale.ROOT,
                    "  theta=%.2f error=%.8g costRatio=%.8g%n",
                    theta, maximumRelativeError, costRatio);
            check(Double.isFinite(maximumRelativeError) && Double.isFinite(costRatio),
                    "Barnes-Hut Pareto error and cost remain finite");
            check(tree.sourceEvaluations() <= previousEvaluations,
                    "larger Barnes-Hut opening angles do not increase source evaluations");
            if (theta == 0.0) {
                check(maximumRelativeError < 2e-12 && costRatio == 1.0,
                        "theta=0 Pareto endpoint is the exact direct reference");
            }
            previousEvaluations = tree.sourceEvaluations();
        }
    }

    private static void testDynamicBarnesHutMultiSeedSweep() {
        long[] seeds = {7L, 42L, 2026L};
        for (long seed : seeds) {
            GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                    seed, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
            List<MassPoint> bodies = model.leaves();
            GravityConfig gravity = new GravityConfig(1.0, 0.01);
            Vec3[] direct = GravityEngine.accelerations(bodies, gravity);
            BarnesHutGravityEngine.AccelerationResult fine =
                    BarnesHutGravityEngine.accelerations(bodies, gravity, 0.25);
            BarnesHutGravityEngine.AccelerationResult coarse =
                    BarnesHutGravityEngine.accelerations(bodies, gravity, 0.50);
            Vec3[] fineValues = fine.accelerations();
            Vec3[] coarseValues = coarse.accelerations();
            double fineError = 0.0;
            double coarseError = 0.0;
            for (int i = 0; i < direct.length; i++) {
                double denominator = Math.max(1e-12, direct[i].norm());
                fineError = Math.max(fineError,
                        fineValues[i].subtract(direct[i]).norm() / denominator);
                coarseError = Math.max(coarseError,
                        coarseValues[i].subtract(direct[i]).norm() / denominator);
            }
            double fineCost = (double) fine.sourceEvaluations()
                    / fine.directPairEvaluationBudget();
            double coarseCost = (double) coarse.sourceEvaluations()
                    / coarse.directPairEvaluationBudget();
            System.out.printf(java.util.Locale.ROOT,
                    "Multi-seed Barnes-Hut: seed=%d N=%d fineError=%.6g fineCost=%.6g "
                            + "coarseError=%.6g coarseCost=%.6g%n",
                    seed, bodies.size(), fineError, fineCost, coarseError, coarseCost);
            check(Double.isFinite(fineError) && Double.isFinite(coarseError),
                    "multi-seed Barnes-Hut errors remain finite");
            check(fineError < 0.05 && coarseError < 0.05,
                    "multi-seed Barnes-Hut maximum acceleration errors stay below 5 percent");
            check(fine.sourceEvaluations() <= fine.directPairEvaluationBudget()
                            && coarse.sourceEvaluations() <= coarse.directPairEvaluationBudget(),
                    "multi-seed tree work does not exceed the direct interaction budget");
        }
    }

    private static void testDynamicBarnesHutCloseEncounterSoftening() {
        List<MassPoint> bodies = new java.util.ArrayList<MassPoint>();
        bodies.add(new MassPoint("close-a", 1.0,
                new Vec3(-1e-5, 0.0, 0.0), Vec3.ZERO));
        bodies.add(new MassPoint("close-b", 1.0,
                new Vec3(1e-5, 0.0, 0.0), Vec3.ZERO));
        for (int i = 0; i < 12; i++) {
            double angle = 2.0 * Math.PI * i / 12.0;
            bodies.add(new MassPoint("outer-" + i, 0.1,
                    new Vec3(2.0 + 0.2 * Math.cos(angle),
                            0.2 * Math.sin(angle), 0.05 * (i % 3 - 1)), Vec3.ZERO));
        }

        GravityConfig softened = new GravityConfig(1.0, 1e-3);
        GravityConfig weaklySoftened = new GravityConfig(1.0, 1e-5);
        Vec3[] softenedDirect = GravityEngine.accelerations(bodies, softened);
        Vec3[] weaklySoftenedDirect = GravityEngine.accelerations(bodies, weaklySoftened);
        BarnesHutGravityEngine.AccelerationResult softenedTree =
                BarnesHutGravityEngine.accelerations(bodies, softened, 0.50);
        Vec3[] treeValues = softenedTree.accelerations();

        for (int i = 0; i < bodies.size(); i++) {
            check(Double.isFinite(softenedDirect[i].norm())
                            && Double.isFinite(treeValues[i].norm()),
                    "close-encounter softened accelerations remain finite");
        }
        check(softenedDirect[0].norm() < weaklySoftenedDirect[0].norm(),
                "stronger Plummer-style softening bounds the close-pair acceleration");
        double targetError = treeValues[0].subtract(softenedDirect[0]).norm()
                / Math.max(1e-12, softenedDirect[0].norm());
        check(targetError < 0.02,
                "close-pair target remains accurate while distant nodes may be aggregated");

        GravityState encounter = new GravityState(0.0, bodies);
        BarnesHutGravityEngine.StepResult advanced =
                BarnesHutGravityEngine.step(encounter, softened, 1e-7, 0.50);
        check(Double.isFinite(advanced.state().time())
                        && advanced.state().time() > encounter.time(),
                "softened close-encounter step advances the simulation clock");
        for (MassPoint body : advanced.state().bodies()) {
            check(Double.isFinite(body.position().norm())
                            && Double.isFinite(body.velocity().norm()),
                    "softened close-encounter state remains finite");
        }
    }

    private static void testMutualBarnesHutMultiSeedAccuracyAndCost() {
        long[] seeds = {7L, 42L, 2026L};
        double[] thetas = {0.25, 0.50};
        for (long seed : seeds) {
            GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                    seed, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
            List<MassPoint> bodies = model.leaves();
            GravityConfig gravity = new GravityConfig(1.0, 0.01);
            Vec3[] direct = GravityEngine.accelerations(bodies, gravity);
            for (double theta : thetas) {
                MutualBarnesHutGravityEngine.AccelerationResult result =
                        MutualBarnesHutGravityEngine.accelerations(bodies, gravity, theta);
                Vec3[] approximate = result.accelerations();
                double maximumRelativeError = 0.0;
                Vec3 netForce = Vec3.ZERO;
                Vec3 netTorque = Vec3.ZERO;
                double forceScale = 0.0;
                double torqueScale = 0.0;
                for (int i = 0; i < direct.length; i++) {
                    double denominator = Math.max(1e-12, direct[i].norm());
                    maximumRelativeError = Math.max(maximumRelativeError,
                            approximate[i].subtract(direct[i]).norm() / denominator);
                    Vec3 force = approximate[i].scale(bodies.get(i).mass());
                    Vec3 torque = bodies.get(i).position().cross(force);
                    netForce = netForce.add(force);
                    netTorque = netTorque.add(torque);
                    forceScale += force.norm();
                    torqueScale += torque.norm();
                }
                double forceResidual = netForce.norm() / Math.max(1e-12, forceScale);
                double torqueResidual = netTorque.norm() / Math.max(1e-12, torqueScale);
                double interactionRatio = (double) result.interactionCount()
                        / result.directPairBudget();
                System.out.printf(java.util.Locale.ROOT,
                        "Mutual Barnes-Hut multi-seed: seed=%d theta=%.2f error=%.6g "
                                + "interactionRatio=%.6g forceResidual=%.6g torqueResidual=%.6g%n",
                        seed, theta, maximumRelativeError, interactionRatio,
                        forceResidual, torqueResidual);
                check(Double.isFinite(maximumRelativeError) && maximumRelativeError < 0.25,
                        "mutual tree multi-seed force error remains below 25 percent");
                check(Double.isFinite(interactionRatio) && interactionRatio <= 1.0,
                        "mutual tree interaction proxy does not exceed direct pair budget");
                check(forceResidual < 1e-11 && torqueResidual < 1e-11,
                        "mutual tree multi-seed force and torque residuals remain at roundoff scale");
            }
        }
    }

    private static void testMutualBarnesHutLongerConservationRun() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 2, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        Vec3 rotationAxis = new Vec3(0.31, 0.53, 0.77);
        rotationAxis = rotationAxis.scale(1.0 / rotationAxis.norm());
        List<MassPoint> moving = new java.util.ArrayList<MassPoint>();
        for (MassPoint body : model.leaves()) {
            moving.add(body.withKinematics(body.position(),
                    rotationAxis.cross(body.position()).scale(0.04)));
        }
        GravityConfig gravity = new GravityConfig(1.0, 0.01);
        GravityState state = new GravityState(0.0, moving);
        GravityDiagnostics.Summary initial = GravityDiagnostics.measure(state, gravity);
        double dt = 1e-4;
        int steps = 128;
        long interactions = 0L;
        for (int i = 0; i < steps; i++) {
            MutualBarnesHutGravityEngine.StepResult result =
                    MutualBarnesHutGravityEngine.step(state, gravity, dt, 0.50);
            state = result.state();
            interactions += result.totalInteractions();
        }
        GravityDiagnostics.Summary after = GravityDiagnostics.measure(state, gravity);
        double angularDrift = after.angularMomentum().subtract(initial.angularMomentum()).norm()
                / Math.max(1e-12, initial.angularMomentum().norm());
        double momentumDrift = after.linearMomentum().subtract(initial.linearMomentum()).norm();
        double energyDrift = Math.abs(
                GravityLab51ParameterSweep.normalizedEnergyChange(initial, after));
        System.out.printf(java.util.Locale.ROOT,
                "Mutual Barnes-Hut longer run: N=%d steps=%d dt=%.2g interactionCount=%d "
                        + "angularMomentumDrift=%.6g linearMomentumDrift=%.6g energyDrift=%.6g%n",
                moving.size(), steps, dt, interactions, angularDrift, momentumDrift, energyDrift);
        check(state.time() > 0.0 && Double.isFinite(state.time()),
                "mutual tree longer-run simulation clock advances");
        check(Double.isFinite(angularDrift) && angularDrift < 1e-10,
                "mutual tree longer-run angular momentum remains conserved to numerical tolerance");
        check(Double.isFinite(momentumDrift) && momentumDrift < 1e-10,
                "mutual tree longer-run linear momentum remains conserved to numerical tolerance");
        check(Double.isFinite(energyDrift) && energyDrift < 1e-3,
                "mutual tree longer-run normalized energy drift remains below 0.1 percent");
    }

    private static void testGravityEnginesWallClockProbe() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        List<MassPoint> bodies = model.leaves();
        GravityConfig gravity = new GravityConfig(1.0, 0.01);
        double theta = 0.50;

        // Warm up all three code paths before collecting diagnostic timings.
        for (int i = 0; i < 5; i++) {
            GravityEngine.accelerations(bodies, gravity);
            BarnesHutGravityEngine.accelerations(bodies, gravity, theta);
            MutualBarnesHutGravityEngine.accelerations(bodies, gravity, theta);
        }

        int repeats = 9;
        long[] directTimes = new long[repeats];
        long[] targetLocalTimes = new long[repeats];
        long[] mutualTimes = new long[repeats];
        for (int i = 0; i < repeats; i++) {
            long start = System.nanoTime();
            GravityEngine.accelerations(bodies, gravity);
            directTimes[i] = System.nanoTime() - start;

            start = System.nanoTime();
            BarnesHutGravityEngine.accelerations(bodies, gravity, theta);
            targetLocalTimes[i] = System.nanoTime() - start;

            start = System.nanoTime();
            MutualBarnesHutGravityEngine.accelerations(bodies, gravity, theta);
            mutualTimes[i] = System.nanoTime() - start;
        }
        java.util.Arrays.sort(directTimes);
        java.util.Arrays.sort(targetLocalTimes);
        java.util.Arrays.sort(mutualTimes);
        long directMedian = directTimes[repeats / 2];
        long targetLocalMedian = targetLocalTimes[repeats / 2];
        long mutualMedian = mutualTimes[repeats / 2];
        System.out.printf(java.util.Locale.ROOT,
                "Gravity wall-clock probe (CI dependent): N=%d theta=%.2f repeats=%d "
                        + "directMedianMs=%.4f targetLocalMedianMs=%.4f mutualMedianMs=%.4f "
                        + "targetLocal/direct=%.4f mutual/direct=%.4f%n",
                bodies.size(), theta, repeats,
                directMedian / 1e6, targetLocalMedian / 1e6, mutualMedian / 1e6,
                (double) targetLocalMedian / directMedian,
                (double) mutualMedian / directMedian);
        check(directMedian > 0L && targetLocalMedian > 0L && mutualMedian > 0L,
                "gravity wall-clock diagnostic produces positive median durations");
    }

    private static void testHydrogenicOrbitalProbabilityAndNodes() {
        double a0 = HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS;
        HydrogenicOrbitalMassSource oneS =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.ONE_S, 1.0);
        HydrogenicOrbitalMassSource twoS =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.TWO_S, 1.0);
        HydrogenicOrbitalMassSource threeDz2 =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.THREE_D_Z2, 1.0);
        double oneSNorm = oneS.integrateRadialProbability(40.0, 20000);
        double twoSNorm = twoS.integrateRadialProbability(60.0, 20000);
        double threeDNorm = threeDz2.integrateRadialProbability(120.0, 20000);
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic radial normalization: 1s=%.12g 2s=%.12g 3d=%.12g%n",
                oneSNorm, twoSNorm, threeDNorm);
        check(Math.abs(oneSNorm - 1.0) < 1e-10,
                "hydrogenic 1s radial probability normalizes to one");
        check(Math.abs(twoSNorm - 1.0) < 1e-10,
                "hydrogenic 2s radial probability normalizes to one");
        check(Math.abs(threeDNorm - 1.0) < 1e-10,
                "hydrogenic 3d radial probability normalizes to one");

        Vec3 xAxis = new Vec3(3.0 * a0, 0.0, 0.0);
        Vec3 zAxis = new Vec3(0.0, 0.0, 3.0 * a0);
        near(oneS.probabilityDensity(xAxis), oneS.probabilityDensity(zAxis), 1e-12,
                "hydrogenic 1s probability density is spherically symmetric");
        near(twoS.radialWavefunction(2.0 * a0), 0.0, 1e-14,
                "hydrogenic 2s radial wavefunction has its expected node at 2 a0");

        double dRadius = 5.0 * a0;
        double coneCosine = 1.0 / Math.sqrt(3.0);
        Vec3 dConeNode = new Vec3(
                dRadius * Math.sqrt(1.0 - coneCosine * coneCosine),
                0.0, dRadius * coneCosine);
        double dNodeAmplitude = Math.abs(threeDz2.wavefunction(dConeNode));
        double dReferenceAmplitude = Math.abs(
                threeDz2.wavefunction(new Vec3(0.0, 0.0, dRadius)));
        check(dNodeAmplitude / dReferenceAmplitude < 1e-12,
                "hydrogenic 3d z-squared angular wavefunction has its conical node");
        double dAlongZ = threeDz2.probabilityDensity(new Vec3(0.0, 0.0, dRadius));
        double dAlongX = threeDz2.probabilityDensity(new Vec3(dRadius, 0.0, 0.0));
        near(dAlongZ / dAlongX, 4.0, 1e-11,
                "hydrogenic 3d z-squared axis density ratio is four");

        HydrogenicOrbitalMassSource dxy =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.THREE_D_XY, 1.0);
        near(dxy.probabilityDensity(new Vec3(dRadius, 0.0, 0.0)), 0.0, 1e-30,
                "hydrogenic 3d xy orbital has its x-axis angular node");
        check(dxy.probabilityDensity(new Vec3(
                        dRadius / Math.sqrt(2.0), dRadius / Math.sqrt(2.0), 0.0)) > 0.0,
                "hydrogenic 3d xy orbital has nonzero density between its nodal axes");
    }

    private static void testHydrogenicGridResolutionConvergence() {
        HydrogenicOrbitalMassSource oneS =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.ONE_S, 1.0);
        int[] sResolutions = {24, 32, 48, 64};
        double previousSMomentError = Double.POSITIVE_INFINITY;
        double previousSCapture = 0.0;
        for (int resolution : sResolutions) {
            HydrogenicOrbitalMassSource.GridResult grid = oneS.discretize(resolution, 12.0);
            double momentError = relativeDifference(grid.secondMomentXXBohrSquared(), 1.0);
            System.out.printf(java.util.Locale.ROOT,
                    "Hydrogenic 1s grid convergence: n=%d capture=%.9f Mxx=%.9f error=%.6g%n",
                    resolution, grid.capturedProbability(),
                    grid.secondMomentXXBohrSquared(), momentError);
            check(grid.capturedProbability() > previousSCapture,
                    "1s captured probability converges upward as voxel resolution increases");
            check(momentError < previousSMomentError,
                    "1s second-moment error decreases as voxel resolution increases");
            check(grid.centerOfMassMeters().norm()
                            < 1e-9 * HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS,
                    "1s grid-refinement centre of mass remains at the origin");
            previousSCapture = grid.capturedProbability();
            previousSMomentError = momentError;
        }

        HydrogenicOrbitalMassSource threeDz2 =
                new HydrogenicOrbitalMassSource(
                        HydrogenicOrbitalMassSource.Orbital.THREE_D_Z2, 1.0);
        HydrogenicOrbitalMassSource.GridResult fixedBoxReference =
                threeDz2.discretize(64, 24.0);
        double referenceXX = fixedBoxReference.secondMomentXXBohrSquared();
        double referenceZZ = fixedBoxReference.secondMomentZZBohrSquared();
        int[] fixedBoxResolutions = {16, 20, 28, 40};
        double previousResolutionError = Double.POSITIVE_INFINITY;
        for (int resolution : fixedBoxResolutions) {
            HydrogenicOrbitalMassSource.GridResult grid = threeDz2.discretize(resolution, 24.0);
            double resolutionError = Math.hypot(
                    grid.secondMomentXXBohrSquared() - referenceXX,
                    grid.secondMomentZZBohrSquared() - referenceZZ);
            System.out.printf(java.util.Locale.ROOT,
                    "Hydrogenic 3d_z2 fixed-box resolution: n=%d capture=%.9f "
                            + "Mxx=%.9f Mzz=%.9f errorToN64Reference=%.6g%n",
                    resolution, grid.capturedProbability(),
                    grid.secondMomentXXBohrSquared(), grid.secondMomentZZBohrSquared(),
                    resolutionError);
            check(resolutionError < previousResolutionError,
                    "3d_z2 moment discretization error decreases against a common fixed-box reference");
            check(grid.centerOfMassMeters().norm()
                            < 1e-9 * HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS,
                    "3d_z2 fixed-box refinement centre of mass remains at the nucleus");
            previousResolutionError = resolutionError;
        }

        int[] extentResolutions = {48, 72, 96};
        double[] halfExtents = {16.0, 24.0, 32.0};
        double previousExtentCapture = 0.0;
        double previousXXAnalyticError = Double.POSITIVE_INFINITY;
        double previousZZAnalyticError = Double.POSITIVE_INFINITY;
        for (int i = 0; i < extentResolutions.length; i++) {
            HydrogenicOrbitalMassSource.GridResult grid =
                    threeDz2.discretize(extentResolutions[i], halfExtents[i]);
            double xxError = relativeDifference(grid.secondMomentXXBohrSquared(), 30.0);
            double zzError = relativeDifference(grid.secondMomentZZBohrSquared(), 66.0);
            double spacing = 2.0 * halfExtents[i] / extentResolutions[i];
            System.out.printf(java.util.Locale.ROOT,
                    "Hydrogenic 3d_z2 extent sweep: n=%d halfExtent=%.1f a0 "
                            + "spacing=%.6f a0 capture=%.9f Mxx=%.9f Mzz=%.9f "
                            + "analyticErrors=(%.6g,%.6g)%n",
                    extentResolutions[i], halfExtents[i], spacing,
                    grid.capturedProbability(), grid.secondMomentXXBohrSquared(),
                    grid.secondMomentZZBohrSquared(), xxError, zzError);
            check(grid.capturedProbability() > previousExtentCapture,
                    "3d_z2 captured probability increases as spatial extent grows");
            check(xxError < previousXXAnalyticError && zzError < previousZZAnalyticError,
                    "3d_z2 moments converge toward the full-space analytic values as the box expands");
            check(grid.centerOfMassMeters().norm()
                            < 1e-9 * HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS,
                    "3d_z2 expanding-grid centre of mass remains at the nucleus");
            previousExtentCapture = grid.capturedProbability();
            previousXXAnalyticError = xxError;
            previousZZAnalyticError = zzError;
        }
    }

    private static void testGaussianCubeElectronDensityImport() {
        String bohrCube =
                "Hydrogen test density\n"
                + "Total electron density; scalar grid\n"
                + "1 0 0 0 1\n"
                + "2 1 0 0\n"
                + "2 0 1 0\n"
                + "2 0 0 1\n"
                + "1 1.0 0 0 0\n"
                + "1 1 1 1 1 1\n"
                + "1 1\n";
        GaussianCubeElectronDensitySource.GridResult bohr;
        try {
            bohr = GaussianCubeElectronDensitySource.read(
                    new java.io.StringReader(bohrCube),
                    GaussianCubeElectronDensitySource.LengthUnit.BOHR,
                    GaussianCubeElectronDensitySource.DensityUnit.ELECTRONS_PER_BOHR_CUBED,
                    1.0, 1e-12);
        } catch (java.io.IOException exception) {
            throw new AssertionError("valid Bohr CUBE density must import", exception);
        }
        check(Math.abs(bohr.integratedElectronCount() - 1.0) < 1e-12,
                "Bohr CUBE trapezoidal integration recovers one electron");
        check(bohr.massPoints().size() == 8,
                "Bohr CUBE constant density creates eight occupied source points");
        check(relativeDifference(bohr.representedElectronMassKg(),
                        GaussianCubeElectronDensitySource.ELECTRON_MASS_KG) < 1e-12,
                "Bohr CUBE source mass equals one electron mass");
        double halfBohr = 0.5 * GaussianCubeElectronDensitySource.BOHR_RADIUS_METERS;
        nearVectorRelative(bohr.centerOfMassMeters(),
                new Vec3(halfBohr, halfBohr, halfBohr), 1e-12,
                "Bohr CUBE symmetric grid has its expected centre of mass");
        near(bohr.secondMomentXXMetersSquared() / Math.pow(
                        GaussianCubeElectronDensitySource.BOHR_RADIUS_METERS, 2),
                0.25, 1e-12, "Bohr CUBE trapezoidal second moment is correct");
        check(bohr.atoms().size() == 1 && bohr.atoms().get(0).atomicNumber() == 1,
                "Bohr CUBE atom identity is preserved");

        String angstromShearedCube =
                "Sheared Angstrom grid\n"
                + "Single scalar electron density\n"
                + "1 0 0 0\n"
                + "-2 1 0 0\n"
                + "2 0.5 1 0\n"
                + "2 0 0 1\n"
                + "1 1.0 0 0 0\n"
                + "1 1 1 1 1 1 1 1\n";
        GaussianCubeElectronDensitySource.GridResult angstrom;
        try {
            angstrom = GaussianCubeElectronDensitySource.read(
                    new java.io.StringReader(angstromShearedCube),
                    GaussianCubeElectronDensitySource.LengthUnit.ANGSTROM,
                    GaussianCubeElectronDensitySource.DensityUnit.ELECTRONS_PER_ANGSTROM_CUBED,
                    1.0, 1e-12);
        } catch (java.io.IOException exception) {
            throw new AssertionError("valid sheared Angstrom CUBE density must import", exception);
        }
        check(Math.abs(angstrom.integratedElectronCount() - 1.0) < 1e-12,
                "sheared Angstrom CUBE uses determinant volume for electron integration");
        double angstromScale = GaussianCubeElectronDensitySource.ANGSTROM_METERS;
        nearVectorRelative(angstrom.centerOfMassMeters(),
                new Vec3(0.75 * angstromScale, 0.5 * angstromScale, 0.5 * angstromScale),
                1e-12, "sheared CUBE retains the full non-orthogonal axis geometry");
        check(relativeDifference(angstrom.cellVolumeMetersCubed(),
                        angstromScale * angstromScale * angstromScale) < 1e-12,
                "sheared CUBE determinant gives the correct cell volume");

        String cornerCube =
                "Corner sample\n"
                + "Point order x outer z inner\n"
                + "1 0 0 0\n"
                + "2 1 0 0\n"
                + "2 0 1 0\n"
                + "2 0 0 1\n"
                + "1 1.0 0 0 0\n"
                + "0 0 0 0 0 0 0 8\n";
        GaussianCubeElectronDensitySource.GridResult corner;
        try {
            corner = GaussianCubeElectronDensitySource.read(
                    new java.io.StringReader(cornerCube),
                    GaussianCubeElectronDensitySource.LengthUnit.BOHR,
                    GaussianCubeElectronDensitySource.DensityUnit.ELECTRONS_PER_BOHR_CUBED,
                    1.0, 1e-12);
        } catch (java.io.IOException exception) {
            throw new AssertionError("valid corner-sampled CUBE density must import", exception);
        }
        nearVectorRelative(corner.centerOfMassMeters(),
                new Vec3(GaussianCubeElectronDensitySource.BOHR_RADIUS_METERS,
                        GaussianCubeElectronDensitySource.BOHR_RADIUS_METERS,
                        GaussianCubeElectronDensitySource.BOHR_RADIUS_METERS),
                1e-12, "CUBE x-y-z flattening order maps the final scalar to the final corner");

        expectCubeImportFailure(bohrCube.replace("1 0 0 0 1", "-1 0 0 0 1"),
                "negative NATOMS multi-dataset CUBE is rejected");
        expectCubeImportFailure(bohrCube.replace("1 0 0 0 1", "1 0 0 0 2"),
                "multi-channel NVAL CUBE is rejected");
        expectCubeImportFailure(bohrCube.replace("1 1 1 1 1 1\n", "1 1 1 1 1 1 -0.5\n"),
                "signed difference density is rejected as total electron density");
        expectCubeImportFailure(bohrCube.replace("1 1\n", "1 1 1\n"),
                "extra CUBE scalar values are rejected");
        expectCubeImportFailure(bohrCube.replace("1 1\n", ""),
                "truncated CUBE scalar data is rejected");

        System.out.printf(java.util.Locale.ROOT,
                "Gaussian CUBE tests: Bohr electrons=%.12g mass=%.12g kg; "
                        + "Angstrom sheared electrons=%.12g; corner COM=(%.4g,%.4g,%.4g) m%n",
                bohr.integratedElectronCount(), bohr.representedElectronMassKg(),
                angstrom.integratedElectronCount(), corner.centerOfMassMeters().x(),
                corner.centerOfMassMeters().y(), corner.centerOfMassMeters().z());
    }

    private static void expectCubeImportFailure(String cubeText, String label) {
        boolean failedAsExpected = false;
        try {
            GaussianCubeElectronDensitySource.read(
                    new java.io.StringReader(cubeText),
                    GaussianCubeElectronDensitySource.LengthUnit.BOHR,
                    GaussianCubeElectronDensitySource.DensityUnit.ELECTRONS_PER_BOHR_CUBED,
                    Double.NaN, 0.0);
        } catch (java.io.IOException | IllegalArgumentException exception) {
            failedAsExpected = true;
        }
        check(failedAsExpected, label);
    }

    private static void testOrbitalMassGridAndGravitationalMultipoles() {
        double a0 = HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS;
        double electronMass = HydrogenicOrbitalMassSource.ELECTRON_MASS_KG;

        HydrogenicOrbitalMassSource oneS =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.ONE_S, 1.0);
        HydrogenicOrbitalMassSource.GridResult oneSGrid = oneS.discretize(48, 12.0);
        check(oneSGrid.capturedProbability() > 0.995
                        && oneSGrid.capturedProbability() < 1.0,
                "1s voxel grid reports a finite captured fraction below unity");
        check(oneSGrid.omittedProbability() > 0.0,
                "1s voxel grid exposes the omitted tail instead of renormalizing it away");
        check(oneSGrid.representedElectronMassKg()
                        < HydrogenicOrbitalMassSource.ELECTRON_MASS_KG,
                "1s grid represented mass reflects its captured probability");
        check(oneSGrid.centerOfMassMeters().norm() < 1e-9 * a0,
                "1s voxel source centre of mass remains at the nucleus");
        check(relativeDifference(oneSGrid.secondMomentXXBohrSquared(),
                        oneSGrid.secondMomentYYBohrSquared()) < 1e-10
                        && relativeDifference(oneSGrid.secondMomentYYBohrSquared(),
                        oneSGrid.secondMomentZZBohrSquared()) < 1e-10,
                "1s voxel second-moment tensor is isotropic under cubic sampling");
        check(relativeDifference(oneSGrid.secondMomentXXBohrSquared(), 1.0) < 0.01
                        && relativeDifference(oneSGrid.secondMomentYYBohrSquared(), 1.0) < 0.01
                        && relativeDifference(oneSGrid.secondMomentZZBohrSquared(), 1.0) < 0.01,
                "1s voxel second moments converge near the hydrogenic analytic value");

        double pointMassSum = 0.0;
        for (MassPoint point : oneSGrid.massPoints()) pointMassSum += point.mass();
        check(relativeDifference(pointMassSum, oneSGrid.representedElectronMassKg()) < 1e-10,
                "1s voxel masses sum to the explicitly represented electron mass");

        double gravitationalConstant = 6.67430e-11;
        double probeRadius = 100.0 * a0;
        Vec3 sFieldX = GravityFractalModuleLab.directAcceleration(oneSGrid.massPoints(),
                new Vec3(probeRadius, 0.0, 0.0), gravitationalConstant);
        Vec3 sFieldZ = GravityFractalModuleLab.directAcceleration(oneSGrid.massPoints(),
                new Vec3(0.0, 0.0, probeRadius), gravitationalConstant);
        double sMonopole = gravitationalConstant
                * oneSGrid.representedElectronMassKg() / (probeRadius * probeRadius);
        double sErrorX = Math.abs(sFieldX.norm() - sMonopole) / sMonopole;
        double sErrorZ = Math.abs(sFieldZ.norm() - sMonopole) / sMonopole;
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic 1s far-field monopole residual: x=%.6g z=%.6g%n",
                sErrorX, sErrorZ);
        check(sErrorX < 1e-8 && sErrorZ < 1e-8,
                "spherically symmetric 1s mass source approaches its exterior monopole field");

        HydrogenicOrbitalMassSource twoS =
                new HydrogenicOrbitalMassSource(HydrogenicOrbitalMassSource.Orbital.TWO_S, 1.0);
        HydrogenicOrbitalMassSource.GridResult twoSGrid = twoS.discretize(40, 24.0);
        check(twoSGrid.capturedProbability() > 0.99,
                "2s voxel grid captures more than 99 percent of the radial probability");
        check(twoSGrid.centerOfMassMeters().norm() < 1e-9 * a0,
                "2s voxel source centre of mass remains at the nucleus");
        check(relativeDifference(twoSGrid.secondMomentXXBohrSquared(), 14.0) < 0.01
                        && relativeDifference(twoSGrid.secondMomentYYBohrSquared(), 14.0) < 0.01
                        && relativeDifference(twoSGrid.secondMomentZZBohrSquared(), 14.0) < 0.01,
                "2s voxel second moments converge near the hydrogenic analytic value");

        HydrogenicOrbitalMassSource.GridResult dGrid = threeDz2Grid();
        check(dGrid.capturedProbability() > 0.995,
                "3d voxel grid captures more than 99.5 percent of the radial probability");
        check(dGrid.centerOfMassMeters().norm() < 1e-9 * a0,
                "3d z-squared voxel source centre of mass remains at the nucleus");
        check(relativeDifference(dGrid.secondMomentXXBohrSquared(), 30.0) < 0.02
                        && relativeDifference(dGrid.secondMomentYYBohrSquared(), 30.0) < 0.02
                        && relativeDifference(dGrid.secondMomentZZBohrSquared(), 66.0) < 0.02,
                "3d z-squared voxel moments reproduce its expected anisotropic second moments");
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic voxel capture: 1s=%.9f 2s=%.9f 3d_z2=%.9f; "
                        + "moments1s=(%.6f,%.6f,%.6f) "
                        + "moments2s=(%.6f,%.6f,%.6f) "
                        + "moments3d_z2=(%.6f,%.6f,%.6f)%n",
                oneSGrid.capturedProbability(), twoSGrid.capturedProbability(),
                dGrid.capturedProbability(),
                oneSGrid.secondMomentXXBohrSquared(),
                oneSGrid.secondMomentYYBohrSquared(),
                oneSGrid.secondMomentZZBohrSquared(),
                twoSGrid.secondMomentXXBohrSquared(),
                twoSGrid.secondMomentYYBohrSquared(),
                twoSGrid.secondMomentZZBohrSquared(),
                dGrid.secondMomentXXBohrSquared(),
                dGrid.secondMomentYYBohrSquared(),
                dGrid.secondMomentZZBohrSquared());
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic occupied voxels: 1s=%d/=%d 2s=%d/%d 3d_z2=%d/%d%n",
                oneSGrid.voxelCount(), 48 * 48 * 48,
                twoSGrid.voxelCount(), 40 * 40 * 40,
                dGrid.voxelCount(), 40 * 40 * 40);
        check(oneSGrid.voxelCount() > 0 && oneSGrid.voxelCount() <= 48 * 48 * 48
                        && twoSGrid.voxelCount() > 0 && twoSGrid.voxelCount() <= 40 * 40 * 40
                        && dGrid.voxelCount() > 0 && dGrid.voxelCount() <= 40 * 40 * 40,
                "hydrogenic voxel sources contain finite occupied cells and allow exact orbital nodes");

        checkDOrbitalGridMoments(HydrogenicOrbitalMassSource.Orbital.THREE_D_XZ,
                32, 24.0, 54.0, 18.0, 54.0);
        checkDOrbitalGridMoments(HydrogenicOrbitalMassSource.Orbital.THREE_D_YZ,
                32, 24.0, 18.0, 54.0, 54.0);
        checkDOrbitalGridMoments(HydrogenicOrbitalMassSource.Orbital.THREE_D_X2_MINUS_Y2,
                32, 24.0, 54.0, 54.0, 18.0);
        checkDOrbitalGridMoments(HydrogenicOrbitalMassSource.Orbital.THREE_D_XY,
                32, 24.0, 54.0, 54.0, 18.0);

        Vec3 dFieldX = GravityFractalModuleLab.directAcceleration(dGrid.massPoints(),
                new Vec3(probeRadius, 0.0, 0.0), gravitationalConstant);
        Vec3 dFieldZ = GravityFractalModuleLab.directAcceleration(dGrid.massPoints(),
                new Vec3(0.0, 0.0, probeRadius), gravitationalConstant);
        double dAxisRatio = dFieldZ.norm() / dFieldX.norm();
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic 3d z-squared far-field anisotropy: fieldZ/fieldX=%.8g%n",
                dAxisRatio);
        check(dAxisRatio > 1.005,
                "3d z-squared probability mass source exhibits a measurable quadrupole field");
    }

    private static void checkDOrbitalGridMoments(
            HydrogenicOrbitalMassSource.Orbital orbital, int resolution,
            double extentBohrRadii, double expectedXX, double expectedYY,
            double expectedZZ) {
        HydrogenicOrbitalMassSource.GridResult grid =
                new HydrogenicOrbitalMassSource(orbital, 1.0)
                        .discretize(resolution, extentBohrRadii);
        check(grid.capturedProbability() > 0.995,
                orbital.spectroscopicLabel() + " grid captures more than 99.5 percent");
        check(grid.centerOfMassMeters().norm()
                        < 1e-9 * HydrogenicOrbitalMassSource.BOHR_RADIUS_METERS,
                orbital.spectroscopicLabel() + " voxel centre of mass remains at the nucleus");
        System.out.printf(java.util.Locale.ROOT,
                "Hydrogenic voxel %s: capture=%.9f moments=(%.6f,%.6f,%.6f) "
                        + "occupied=%d/%d%n",
                orbital.spectroscopicLabel(), grid.capturedProbability(),
                grid.secondMomentXXBohrSquared(), grid.secondMomentYYBohrSquared(),
                grid.secondMomentZZBohrSquared(), grid.voxelCount(),
                resolution * resolution * resolution);
        check(relativeDifference(grid.secondMomentXXBohrSquared(), expectedXX) < 0.02
                        && relativeDifference(grid.secondMomentYYBohrSquared(), expectedYY) < 0.02
                        && relativeDifference(grid.secondMomentZZBohrSquared(), expectedZZ) < 0.02,
                orbital.spectroscopicLabel() + " voxel moments reproduce its analytic angular symmetry");
    }

    private static HydrogenicOrbitalMassSource.GridResult threeDz2Grid() {
        return new HydrogenicOrbitalMassSource(
                HydrogenicOrbitalMassSource.Orbital.THREE_D_Z2, 1.0).discretize(40, 24.0);
    }

    private static void testIcosahedralFarFieldImprovesOnCubic51Set() {
        GravityFractalModuleLab.Model model = GravityFractalModuleLab.generate(
                42L, 3, 1.0, 1.0, 0.30, 0.34, 0.5, 2.0);
        Vec3 fractalProbe = new Vec3(4.0 * model.boundingRadius(), 0.0, 0.0);
        Vec3 fractalExact = GravityFractalModuleLab.directAcceleration(
                model.leaves(), fractalProbe, 1.0);
        Vec3 fractalMonopole = GravityFractalModuleLab.directAcceleration(
                java.util.Collections.singletonList(
                        new MassPoint("fractal-monopole", 1.0, Vec3.ZERO, Vec3.ZERO)),
                fractalProbe, 1.0);
        double fractalError = GravityFractalModuleLab.relativeFieldError(
                fractalMonopole, fractalExact);

        List<MassPoint> cubic51 = new java.util.ArrayList<MassPoint>();
        double inverseOuterRadius = 1.0 / Math.sqrt(5.0);
        for (int i = 0; i < GravityLab51Scenario.moduleOffsets(1.0).size(); i++) {
            cubic51.add(new MassPoint("cubic51-" + i, 1.0 / 51.0,
                    GravityLab51Scenario.moduleOffsets(1.0).get(i).scale(inverseOuterRadius),
                    Vec3.ZERO));
        }
        Vec3 cubicProbe = new Vec3(4.0, 0.0, 0.0);
        Vec3 cubicExact = GravityFractalModuleLab.directAcceleration(cubic51, cubicProbe, 1.0);
        Vec3 cubicMonopole = GravityFractalModuleLab.directAcceleration(
                java.util.Collections.singletonList(
                        new MassPoint("cubic51-monopole", 1.0, Vec3.ZERO, Vec3.ZERO)),
                cubicProbe, 1.0);
        double cubicError = GravityFractalModuleLab.relativeFieldError(cubicMonopole, cubicExact);
        check(fractalError < 2e-4, "icosahedral far-field monopole residual is small");
        check(fractalError < cubicError * 0.5,
                "fourth-order isotropic module improves the tested far field over the cubic 51 set");
    }

    private static void testNewtonianSimilarityScalingIsCovariant() {
        GravityConfig gravity = new GravityConfig(1.0, 0.0);
        GravityState original = GravityLab51Scenario.create(
                GravityLab51Scenario.RESIDUAL_PER_SATELLITE, 2.8, 1.03);

        // Newtonian similarity transform: r' = lambda r, m' = mu m,
        // t' = sqrt(lambda^3 / mu) t, v' = sqrt(mu / lambda) v.
        double lambda = 3.7;
        double mu = 5.2;
        double timeScale = Math.sqrt(lambda * lambda * lambda / mu);
        double velocityScale = lambda / timeScale;

        List<MassPoint> scaledBodies = new java.util.ArrayList<MassPoint>();
        for (MassPoint body : original.bodies()) {
            scaledBodies.add(new MassPoint(body.id(), mu * body.mass(),
                    body.position().scale(lambda), body.velocity().scale(velocityScale)));
        }
        GravityState scaled = new GravityState(0.0, scaledBodies);

        Vec3[] originalAcceleration = GravityEngine.accelerations(original.bodies(), gravity);
        Vec3[] scaledAcceleration = GravityEngine.accelerations(scaled.bodies(), gravity);
        double accelerationScale = mu / (lambda * lambda);
        for (int i = 0; i < originalAcceleration.length; i++) {
            nearVectorRelative(scaledAcceleration[i],
                    originalAcceleration[i].scale(accelerationScale), 2e-12,
                    "Newton acceleration similarity");
        }

        double dt = 0.0007;
        GravityState originalNext = GravityEngine.step(original, gravity, dt);
        GravityState scaledNext = GravityEngine.step(scaled, gravity, dt * timeScale);
        for (int i = 0; i < originalNext.bodies().size(); i++) {
            nearVectorRelative(scaledNext.bodies().get(i).position(),
                    originalNext.bodies().get(i).position().scale(lambda), 2e-12,
                    "Newton trajectory position similarity");
            nearVectorRelative(scaledNext.bodies().get(i).velocity(),
                    originalNext.bodies().get(i).velocity().scale(velocityScale), 2e-12,
                    "Newton trajectory velocity similarity");
        }
        pass();
    }

    private static void nearVectorRelative(Vec3 actual, Vec3 expected,
                                           double tolerance, String label) {
        double scale = Math.max(1.0, expected.norm());
        double relativeError = actual.subtract(expected).norm() / scale;
        if (!Double.isFinite(relativeError) || relativeError > tolerance) {
            throw new AssertionError(label + ": relative error " + relativeError
                    + " exceeds " + tolerance + "; actual=" + actual + ", expected=" + expected);
        }
        passed++;
    }

    private static void testEnergyNormalizationIsWellConditionedNearZeroTotalEnergy() {
        GravityConfig gravity = new GravityConfig(1.0, 0.0);
        GravityState initial = new GravityState(0.0, java.util.Arrays.asList(
                new MassPoint("left", 1.0, new Vec3(-0.5, 0.0, 0.0),
                        new Vec3(0.0, -1.0, 0.0)),
                new MassPoint("right", 1.0, new Vec3(0.5, 0.0, 0.0),
                        new Vec3(0.0, 1.0, 0.0))));
        GravityDiagnostics.Summary before = GravityDiagnostics.measure(initial, gravity);
        near(before.totalEnergy(), 0.0, 1e-14, "near-zero initial total energy");
        GravityState afterState = GravityEngine.step(initial, gravity, 0.001);
        GravityDiagnostics.Summary after = GravityDiagnostics.measure(afterState, gravity);
        double scaledChange = GravityLab51ParameterSweep.normalizedEnergyChange(before, after);
        check(Double.isFinite(scaledChange), "scaled energy diagnostic remains finite near E0=0");
        check(Math.abs(scaledChange) < 1e-5,
                "energy change is normalized by |K0|+|U0| instead of near-zero |E0|");
    }

    private static void testEqualVolumeSphereRadius() {
        double radius = GravityLab51Scenario.equalVolumeSphereRadius(1.0);
        near((4.0 / 3.0) * Math.PI * radius * radius * radius, 51.0, 1e-12,
                "equal-volume sphere");
        pass();
    }

    private static void testResidualMassLedgerIsExactByConstruction() {
        GravityState state = GravityLab51Scenario.residualBalancedState();
        GravityDiagnostics.Summary summary = GravityDiagnostics.measure(
                state, new GravityConfig(1.0, 0.0));
        near(summary.totalMass(), GravityLab51Scenario.CODATA_2022_PROTON_ELECTRON_RATIO,
                1e-12, "residual mass preset");
        check(state.bodies().size() == 7, "one core plus six satellites");
    }

    private static void testSixSatellitePairsStartWithZeroNetLinearMomentum() {
        GravityState state = GravityLab51Scenario.residualBalancedState();
        GravityDiagnostics.Summary summary = GravityDiagnostics.measure(
                state, new GravityConfig(1.0, 0.0));
        near(summary.linearMomentum().norm(), 0.0, 1e-12, "initial total momentum");
        check(state.bodies().size() - 1 == 6, "six dynamic satellite bodies");
    }

    private static void testOrbitRadiusAndVelocityScaleAreConfigurable() {
        GravityState state = GravityLab51Scenario.create(2.0, 4.0, 0.5);
        MassPoint firstSatellite = state.bodies().get(1);
        near(firstSatellite.position().norm(), 4.0, 1e-12, "configured orbital radius");
        near(firstSatellite.velocity().norm(), 0.5 * Math.sqrt(1836.0 / 4.0),
                1e-12, "configured circular-speed multiplier");
        GravityDiagnostics.Summary summary = GravityDiagnostics.measure(
                state, new GravityConfig(1.0, 0.0));
        near(summary.totalMass(), 1836.0 + 6.0 * 2.0, 1e-12,
                "configured satellite mass total");
    }

    private static void testEncounterGuardRespondsToDistanceAndRelativeSpeed() {
        GravityConfig gravity = new GravityConfig(1.0, 0.0);
        GravityState farSlow = twoBody(1.0, 0.0);
        GravityState closeSlow = twoBody(0.25, 0.0);
        GravityState farFast = twoBody(1.0, 100.0);
        double a = TimestepAdvisor.suggest(farSlow, gravity, 0.1, 1.0);
        double b = TimestepAdvisor.suggest(closeSlow, gravity, 0.1, 1.0);
        double c = TimestepAdvisor.suggest(farFast, gravity, 0.1, 1.0);
        check(b < a, "closer pair receives smaller time-step bound");
        check(c < a, "faster encounter receives smaller time-step bound");
    }

    private static void testStepDoublingRejectsAnInaccurateLargeStep() {
        GravityState binary = new GravityState(0.0, java.util.Arrays.asList(
                new MassPoint("left", 1.0, new Vec3(-0.5, 0.0, 0.0),
                        new Vec3(0.0, -Math.sqrt(0.5), 0.0)),
                new MassPoint("right", 1.0, new Vec3(0.5, 0.0, 0.0),
                        new Vec3(0.0, Math.sqrt(0.5), 0.0))));
        AdaptiveGravityIntegrator.Options strict = new AdaptiveGravityIntegrator.Options(
                1e-12, 1e-12, 1e-12, 1e-12,
                1e-9, 0.5, 0.85, 0.2, 2.0, 50);
        AdaptiveGravityIntegrator.StepResult result = AdaptiveGravityIntegrator.advance(
                binary, new GravityConfig(1.0, 0.0), 0.5, strict);
        check(result.rejectedAttempts() > 0, "step doubling rejects an inaccurate large proposal");
        check(result.acceptedDt() < 0.5, "step doubling retries at a smaller step");
        check(result.normalizedError() <= 1.0, "accepted adaptive step meets error tolerance");
    }

    private static void testAdaptiveRunStaysFiniteAndTracksInvariants() {
        GravityConfig gravity = new GravityConfig(GravityLab51Scenario.G_MODEL, 0.0);
        AdaptiveGravityIntegrator.Options options = options();
        GravityState state = GravityLab51Scenario.residualBalancedState();
        GravityDiagnostics.Summary initial = GravityDiagnostics.measure(state, gravity);
        double proposed = 0.002;
        for (int i = 0; i < 250; i++) {
            AdaptiveGravityIntegrator.StepResult step =
                    GravityLabStepper.advance(state, gravity, proposed, options, 0.035);
            state = step.state();
            proposed = step.nextSuggestedDt();
        }
        GravityDiagnostics.Summary after = GravityDiagnostics.measure(state, gravity);
        check(Double.isFinite(state.time()) && state.time() > 0.0, "adaptive clock advances");
        check(after.totalEnergy() != 0.0 && Double.isFinite(after.totalEnergy()), "finite total energy");
        check(after.linearMomentum().subtract(initial.linearMomentum()).norm() < 1e-9,
                "linear momentum drift is small");
        check(Math.abs((after.totalEnergy() - initial.totalEnergy()) / initial.totalEnergy()) < 2e-4,
                "energy drift remains within model tolerance over the test window");
    }

    private static void testSnapshotCarriesModelProvenance() {
        String json = GravitySnapshotJson.export("test-51-6",
                "51 module nodes are a geometry overlay; gravity uses a central monopole. MODEL only.",
                java.util.Collections.singletonList(GravityLab51Scenario.residualBalancedState()));
        check(json.contains("\"epistemicStatus\": \"MODEL\""), "snapshot epistemic status");
        check(json.contains("monopole"), "snapshot provenance");
        check(json.contains("\"sat-xy-plus\""), "snapshot satellite bodies");
    }

    private static GravityState twoBody(double separation, double relativeSpeed) {
        return new GravityState(0.0, java.util.Arrays.asList(
                new MassPoint("a", 1.0, new Vec3(-separation / 2.0, 0.0, 0.0),
                        new Vec3(0.0, relativeSpeed / 2.0, 0.0)),
                new MassPoint("b", 1.0, new Vec3(separation / 2.0, 0.0, 0.0),
                        new Vec3(0.0, -relativeSpeed / 2.0, 0.0))));
    }

    private static AdaptiveGravityIntegrator.Options options() {
        return new AdaptiveGravityIntegrator.Options(
                1e-10, 2e-9, 1e-10, 2e-9,
                1e-9, 0.02, 0.85, 0.2, 2.0, 50);
    }

    private static double relativeDifference(double actual, double expected) {
        return Math.abs(actual - expected) / Math.max(Math.abs(expected), 1e-300);
    }

    private static void near(double actual, double expected, double tolerance, String label) {
        if (!Double.isFinite(actual) || Math.abs(actual - expected) > tolerance) {
            throw new AssertionError(label + ": expected " + expected + " +/- " + tolerance + ", got " + actual);
        }
        passed++;
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        passed++;
    }

    private static void pass() { passed++; }
}
