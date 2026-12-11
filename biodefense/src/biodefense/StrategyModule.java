package biodefense;

import java.util.ArrayList;
import java.util.List;

/**
 * Strategie-Modul: plant Turm-Platzierungen pro Welle.
 * WAECHTER (Q83): BUDGET_CAP ist ein Deckel gegen Ueberoptimierung,
 * analog zum Zustimmungs-Gate aus den Zwei-Welten-Experimenten.
 */
public final class StrategyModule {
    public static final int BUDGET_CAP = 8;

    public List<ImmuneTurret> planTurrets(int waveIndex, List<ImmuneTurret> existing, Grid grid, Lcg rng) {
        List<ImmuneTurret> plan = new ArrayList<>(existing);
        int want = Math.min(BUDGET_CAP, 2 + waveIndex);
        while (plan.size() < want) {
            int x = 4 + rng.nextInt(4);
            int y = rng.nextInt(grid.height);
            plan.add(new ImmuneTurret(x, y, 4, 3 + waveIndex / 2));
        }
        return plan;
    }
}
