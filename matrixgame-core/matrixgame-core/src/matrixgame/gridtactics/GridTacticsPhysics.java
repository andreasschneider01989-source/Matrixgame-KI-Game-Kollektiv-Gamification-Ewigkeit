package matrixgame.gridtactics;

/**
 * Dimensionless conservation ledger for the tactics prototype.
 *
 * One living unit is one abstract mass quantum. Current unit HP is the
 * model's stored health-energy; HP removed by damage is booked as released
 * energy. This is bookkeeping for the game model, not SI mechanics.
 */
public final class GridTacticsPhysics {
    public record ConservationReport(
            int initialMassUnits,
            int livingMassUnits,
            int destroyedMassUnits,
            double initialHealthEnergy,
            double storedHealthEnergy,
            double dissipatedEnergy,
            double massResidual,
            double energyResidual) {
        public boolean massConserved() { return Math.abs(massResidual) < 1.0e-9; }
        public boolean energyConserved() { return Math.abs(energyResidual) < 1.0e-9; }
    }

    private GridTacticsPhysics() { }

    public static ConservationReport measure(GridTacticsGame.State initial,
                                              GridTacticsGame.State current) {
        if (initial == null || current == null) throw new IllegalArgumentException("States are required.");
        int initialMass = initial.units().size();
        int livingMass = current.units().size();
        int destroyedMass = Math.max(0, initialMass - livingMass);
        double initialEnergy = initial.units().stream().mapToInt(GridTacticsGame.Unit::health).sum();
        double storedEnergy = current.units().stream().mapToInt(GridTacticsGame.Unit::health).sum();
        double dissipatedEnergy = Math.max(0.0, initialEnergy - storedEnergy);
        double massResidual = initialMass - (livingMass + destroyedMass);
        double energyResidual = initialEnergy - (storedEnergy + dissipatedEnergy);
        return new ConservationReport(initialMass, livingMass, destroyedMass,
                initialEnergy, storedEnergy, dissipatedEnergy, massResidual, energyResidual);
    }
}
