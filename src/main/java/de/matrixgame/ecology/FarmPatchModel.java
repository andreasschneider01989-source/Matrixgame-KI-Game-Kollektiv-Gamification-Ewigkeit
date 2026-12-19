package de.matrixgame.ecology;

/**
 * Deterministic, deliberately small seasonal farm-patch reference model.
 *
 * <p>This is a transparent teaching model, not an agronomic forecast. Every
 * coefficient is supplied by the scenario. It has no third-party dependency
 * and is compatible with Java 11.</p>
 */
public final class FarmPatchModel {
    private FarmPatchModel() { }

    public static final class State {
        public final double soilWaterMm;
        public final double mineralNKgHa;
        public final double availablePKgHa;
        public final double soilOrganicCarbonKgCHa;

        public State(double soilWaterMm, double mineralNKgHa,
                     double availablePKgHa, double soilOrganicCarbonKgCHa) {
            this.soilWaterMm = soilWaterMm;
            this.mineralNKgHa = mineralNKgHa;
            this.availablePKgHa = availablePKgHa;
            this.soilOrganicCarbonKgCHa = soilOrganicCarbonKgCHa;
        }
    }

    public static final class Conditions {
        public final double rainfallMm;
        public final double irrigationMm;
        public final double infiltrationCapacityMm;
        public final double referenceEtDemandMm;
        public final double soilEvaporationShare;
        public final double potentialBiomassKgDmHa;
        public final double fieldCapacityMm;
        public final double wiltingPointMm;
        public final double biomassCarbonFraction;
        public final double soilCarbonDecompositionFraction;
        public final double nLeachingCoefficientPerMm;
        public final double pLeachingCoefficientPerMm;

        public Conditions(double rainfallMm, double irrigationMm,
                          double infiltrationCapacityMm, double referenceEtDemandMm,
                          double soilEvaporationShare, double potentialBiomassKgDmHa,
                          double fieldCapacityMm, double wiltingPointMm,
                          double biomassCarbonFraction, double soilCarbonDecompositionFraction,
                          double nLeachingCoefficientPerMm, double pLeachingCoefficientPerMm) {
            this.rainfallMm = rainfallMm;
            this.irrigationMm = irrigationMm;
            this.infiltrationCapacityMm = infiltrationCapacityMm;
            this.referenceEtDemandMm = referenceEtDemandMm;
            this.soilEvaporationShare = soilEvaporationShare;
            this.potentialBiomassKgDmHa = potentialBiomassKgDmHa;
            this.fieldCapacityMm = fieldCapacityMm;
            this.wiltingPointMm = wiltingPointMm;
            this.biomassCarbonFraction = biomassCarbonFraction;
            this.soilCarbonDecompositionFraction = soilCarbonDecompositionFraction;
            this.nLeachingCoefficientPerMm = nLeachingCoefficientPerMm;
            this.pLeachingCoefficientPerMm = pLeachingCoefficientPerMm;
        }
    }

    public static final class Plan {
        public final String planId;
        public final double infiltrationCapacityMultiplier;
        public final double soilEvaporationReductionFraction;
        public final double fertilizerNKgHa;
        public final double fertilizerPKgHa;
        public final double netBiologicalNInputKgHa;
        public final double netMineralizationNKgHa;
        public final double netMineralizationPKgHa;
        public final double nRequirementKgPerKgDm;
        public final double pRequirementKgPerKgDm;
        public final double harvestFraction;
        public final double residueFraction;
        public final double potentialBiomassMultiplier;

        public Plan(String planId, double infiltrationCapacityMultiplier,
                    double soilEvaporationReductionFraction, double fertilizerNKgHa,
                    double fertilizerPKgHa, double netBiologicalNInputKgHa,
                    double netMineralizationNKgHa, double netMineralizationPKgHa,
                    double nRequirementKgPerKgDm, double pRequirementKgPerKgDm,
                    double harvestFraction, double residueFraction,
                    double potentialBiomassMultiplier) {
            this.planId = planId;
            this.infiltrationCapacityMultiplier = infiltrationCapacityMultiplier;
            this.soilEvaporationReductionFraction = soilEvaporationReductionFraction;
            this.fertilizerNKgHa = fertilizerNKgHa;
            this.fertilizerPKgHa = fertilizerPKgHa;
            this.netBiologicalNInputKgHa = netBiologicalNInputKgHa;
            this.netMineralizationNKgHa = netMineralizationNKgHa;
            this.netMineralizationPKgHa = netMineralizationPKgHa;
            this.nRequirementKgPerKgDm = nRequirementKgPerKgDm;
            this.pRequirementKgPerKgDm = pRequirementKgPerKgDm;
            this.harvestFraction = harvestFraction;
            this.residueFraction = residueFraction;
            this.potentialBiomassMultiplier = potentialBiomassMultiplier;
        }
    }

    public static final class Result {
        public final String planId;
        public final double effectiveEtDemandMm;
        public final double actualEtMm;
        public final double waterStressFactor;
        public final double soilWaterNextMm;
        public final double runoffMm;
        public final double drainageMm;
        public final double mineralNNextKgHa;
        public final double availablePNextKgHa;
        public final double nLeachedKgHa;
        public final double pLeachedKgHa;
        public final double nUptakeKgHa;
        public final double pUptakeKgHa;
        public final double biomassProducedKgDmHa;
        public final double harvestableBiomassKgDmHa;
        public final double residueBiomassKgDmHa;
        public final double residueCarbonKgCHa;
        public final double soilCarbonDecomposedKgCHa;
        public final double soilOrganicCarbonNextKgCHa;
        public final double soilCarbonChangeKgCHa;
        public final String limitingFactor;
        public final double waterBalanceResidualMm;
        public final double nBalanceResidualKgHa;
        public final double pBalanceResidualKgHa;
        public final double carbonBalanceResidualKgCHa;

        private Result(String planId, double effectiveEtDemandMm, double actualEtMm,
                       double waterStressFactor, double soilWaterNextMm, double runoffMm,
                       double drainageMm, double mineralNNextKgHa, double availablePNextKgHa,
                       double nLeachedKgHa, double pLeachedKgHa, double nUptakeKgHa,
                       double pUptakeKgHa, double biomassProducedKgDmHa,
                       double harvestableBiomassKgDmHa, double residueBiomassKgDmHa,
                       double residueCarbonKgCHa, double soilCarbonDecomposedKgCHa,
                       double soilOrganicCarbonNextKgCHa, double soilCarbonChangeKgCHa,
                       String limitingFactor, double waterBalanceResidualMm,
                       double nBalanceResidualKgHa, double pBalanceResidualKgHa,
                       double carbonBalanceResidualKgCHa) {
            this.planId = planId;
            this.effectiveEtDemandMm = effectiveEtDemandMm;
            this.actualEtMm = actualEtMm;
            this.waterStressFactor = waterStressFactor;
            this.soilWaterNextMm = soilWaterNextMm;
            this.runoffMm = runoffMm;
            this.drainageMm = drainageMm;
            this.mineralNNextKgHa = mineralNNextKgHa;
            this.availablePNextKgHa = availablePNextKgHa;
            this.nLeachedKgHa = nLeachedKgHa;
            this.pLeachedKgHa = pLeachedKgHa;
            this.nUptakeKgHa = nUptakeKgHa;
            this.pUptakeKgHa = pUptakeKgHa;
            this.biomassProducedKgDmHa = biomassProducedKgDmHa;
            this.harvestableBiomassKgDmHa = harvestableBiomassKgDmHa;
            this.residueBiomassKgDmHa = residueBiomassKgDmHa;
            this.residueCarbonKgCHa = residueCarbonKgCHa;
            this.soilCarbonDecomposedKgCHa = soilCarbonDecomposedKgCHa;
            this.soilOrganicCarbonNextKgCHa = soilOrganicCarbonNextKgCHa;
            this.soilCarbonChangeKgCHa = soilCarbonChangeKgCHa;
            this.limitingFactor = limitingFactor;
            this.waterBalanceResidualMm = waterBalanceResidualMm;
            this.nBalanceResidualKgHa = nBalanceResidualKgHa;
            this.pBalanceResidualKgHa = pBalanceResidualKgHa;
            this.carbonBalanceResidualKgCHa = carbonBalanceResidualKgCHa;
        }
    }

    public static Result runSeason(State state, Conditions conditions, Plan plan) {
        validate(state, conditions, plan);

        // 1) Seasonal water input, runoff, infiltration, drainage and ET.
        double totalWaterInput = conditions.rainfallMm + conditions.irrigationMm;
        double effectiveInfiltrationCapacity = conditions.infiltrationCapacityMm
                * plan.infiltrationCapacityMultiplier;
        double runoff = Math.max(0.0, totalWaterInput - effectiveInfiltrationCapacity);
        double infiltratedWater = totalWaterInput - runoff;
        double preDrainageWater = state.soilWaterMm + infiltratedWater;
        double drainage = Math.max(0.0, preDrainageWater - conditions.fieldCapacityMm);
        double storedWater = Math.min(conditions.fieldCapacityMm, preDrainageWater);

        // Cover reduces only the soil-evaporation share, not crop transpiration.
        double effectiveEtDemand = conditions.referenceEtDemandMm
                * (1.0 - conditions.soilEvaporationShare * plan.soilEvaporationReductionFraction);
        double plantAvailableWater = Math.max(0.0, storedWater - conditions.wiltingPointMm);
        double actualEt = Math.min(effectiveEtDemand, plantAvailableWater);
        double soilWaterNext = storedWater - actualEt;
        double waterStress = effectiveEtDemand > 0.0 ? actualEt / effectiveEtDemand : 1.0;
        double waterResidual = state.soilWaterMm + totalWaterInput - runoff
                - drainage - actualEt - soilWaterNext;

        // 2) Explicit, simplified nutrient inputs and drainage-linked leaching.
        double nInput = plan.fertilizerNKgHa + plan.netMineralizationNKgHa
                + plan.netBiologicalNInputKgHa;
        double pInput = plan.fertilizerPKgHa + plan.netMineralizationPKgHa;
        double nPoolBeforeLeaching = state.mineralNKgHa + nInput;
        double pPoolBeforeLeaching = state.availablePKgHa + pInput;
        double nLeachedFraction = Math.min(1.0, conditions.nLeachingCoefficientPerMm * drainage);
        double pLeachedFraction = Math.min(1.0, conditions.pLeachingCoefficientPerMm * drainage);
        double nLeached = nPoolBeforeLeaching * nLeachedFraction;
        double pLeached = pPoolBeforeLeaching * pLeachedFraction;
        double nAvailable = nPoolBeforeLeaching - nLeached;
        double pAvailable = pPoolBeforeLeaching - pLeached;

        // 3) Biomass is limited by the minimum water, N and P supply factor.
        double potentialBiomass = conditions.potentialBiomassKgDmHa
                * plan.potentialBiomassMultiplier;
        double nFactor = potentialBiomass > 0.0
                ? Math.min(1.0, nAvailable / (potentialBiomass * plan.nRequirementKgPerKgDm)) : 1.0;
        double pFactor = potentialBiomass > 0.0
                ? Math.min(1.0, pAvailable / (potentialBiomass * plan.pRequirementKgPerKgDm)) : 1.0;
        String limitingFactor = "water";
        double limitingValue = waterStress;
        if (nFactor < limitingValue) {
            limitingFactor = "nitrogen";
            limitingValue = nFactor;
        }
        if (pFactor < limitingValue) {
            limitingFactor = "phosphorus";
            limitingValue = pFactor;
        }
        double biomassProduced = potentialBiomass * limitingValue;
        double nUptake = biomassProduced * plan.nRequirementKgPerKgDm;
        double pUptake = biomassProduced * plan.pRequirementKgPerKgDm;
        double nNext = nAvailable - nUptake;
        double pNext = pAvailable - pUptake;
        double nResidual = nPoolBeforeLeaching - nLeached - nUptake - nNext;
        double pResidual = pPoolBeforeLeaching - pLeached - pUptake - pNext;

        // 4) Partition above-ground dry biomass into harvest and residues.
        double harvestableBiomass = biomassProduced * plan.harvestFraction;
        double residueBiomass = biomassProduced * plan.residueFraction;
        double residueCarbon = residueBiomass * conditions.biomassCarbonFraction;
        double harvestedCarbon = harvestableBiomass * conditions.biomassCarbonFraction;

        // 5) First-order seasonal soil-carbon decomposition and residue return.
        double carbonDecomposed = state.soilOrganicCarbonKgCHa
                * conditions.soilCarbonDecompositionFraction;
        double soilCarbonNext = state.soilOrganicCarbonKgCHa - carbonDecomposed + residueCarbon;
        double carbonResidual = state.soilOrganicCarbonKgCHa
                + biomassProduced * conditions.biomassCarbonFraction
                - carbonDecomposed - harvestedCarbon - soilCarbonNext;

        return new Result(plan.planId, effectiveEtDemand, actualEt, waterStress, soilWaterNext,
                runoff, drainage, nNext, pNext, nLeached, pLeached, nUptake, pUptake,
                biomassProduced, harvestableBiomass, residueBiomass, residueCarbon,
                carbonDecomposed, soilCarbonNext,
                soilCarbonNext - state.soilOrganicCarbonKgCHa, limitingFactor,
                waterResidual, nResidual, pResidual, carbonResidual);
    }

    private static void validate(State state, Conditions c, Plan p) {
        if (state == null || c == null || p == null) {
            throw new IllegalArgumentException("State, conditions and plan are required.");
        }
        if (p.planId == null || p.planId.trim().isEmpty()) {
            throw new IllegalArgumentException("planId must be a non-empty string.");
        }
        nonNegative(state.soilWaterMm, "soilWaterMm");
        nonNegative(state.mineralNKgHa, "mineralNKgHa");
        nonNegative(state.availablePKgHa, "availablePKgHa");
        nonNegative(state.soilOrganicCarbonKgCHa, "soilOrganicCarbonKgCHa");
        nonNegative(c.rainfallMm, "rainfallMm");
        nonNegative(c.irrigationMm, "irrigationMm");
        nonNegative(c.infiltrationCapacityMm, "infiltrationCapacityMm");
        nonNegative(c.referenceEtDemandMm, "referenceEtDemandMm");
        nonNegative(c.potentialBiomassKgDmHa, "potentialBiomassKgDmHa");
        nonNegative(c.fieldCapacityMm, "fieldCapacityMm");
        nonNegative(c.wiltingPointMm, "wiltingPointMm");
        nonNegative(c.nLeachingCoefficientPerMm, "nLeachingCoefficientPerMm");
        nonNegative(c.pLeachingCoefficientPerMm, "pLeachingCoefficientPerMm");
        fraction(c.soilEvaporationShare, "soilEvaporationShare");
        fraction(c.biomassCarbonFraction, "biomassCarbonFraction");
        fraction(c.soilCarbonDecompositionFraction, "soilCarbonDecompositionFraction");
        if (c.fieldCapacityMm <= 0.0 || c.wiltingPointMm >= c.fieldCapacityMm) {
            throw new IllegalArgumentException("fieldCapacityMm must be positive and above wiltingPointMm.");
        }
        if (state.soilWaterMm < c.wiltingPointMm || state.soilWaterMm > c.fieldCapacityMm) {
            throw new IllegalArgumentException("Initial soil water must lie between wilting point and field capacity.");
        }
        nonNegative(p.infiltrationCapacityMultiplier, "infiltrationCapacityMultiplier");
        if (p.infiltrationCapacityMultiplier <= 0.0) {
            throw new IllegalArgumentException("infiltrationCapacityMultiplier must be positive.");
        }
        fraction(p.soilEvaporationReductionFraction, "soilEvaporationReductionFraction");
        nonNegative(p.fertilizerNKgHa, "fertilizerNKgHa");
        nonNegative(p.fertilizerPKgHa, "fertilizerPKgHa");
        nonNegative(p.netBiologicalNInputKgHa, "netBiologicalNInputKgHa");
        nonNegative(p.netMineralizationNKgHa, "netMineralizationNKgHa");
        nonNegative(p.netMineralizationPKgHa, "netMineralizationPKgHa");
        nonNegative(p.nRequirementKgPerKgDm, "nRequirementKgPerKgDm");
        nonNegative(p.pRequirementKgPerKgDm, "pRequirementKgPerKgDm");
        nonNegative(p.potentialBiomassMultiplier, "potentialBiomassMultiplier");
        if (p.nRequirementKgPerKgDm <= 0.0 || p.pRequirementKgPerKgDm <= 0.0
                || p.potentialBiomassMultiplier <= 0.0) {
            throw new IllegalArgumentException("N/P requirements and biomass multiplier must be positive.");
        }
        fraction(p.harvestFraction, "harvestFraction");
        fraction(p.residueFraction, "residueFraction");
        if (Math.abs(p.harvestFraction + p.residueFraction - 1.0) > 1e-9) {
            throw new IllegalArgumentException("harvestFraction and residueFraction must sum to 1.");
        }
    }

    private static void nonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + " must be finite and non-negative.");
        }
    }

    private static void fraction(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + " must be finite and between 0 and 1.");
        }
    }
}
