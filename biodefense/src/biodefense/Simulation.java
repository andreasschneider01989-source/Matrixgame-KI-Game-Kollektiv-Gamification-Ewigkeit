package biodefense;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Die Hauptschleife: Welle fuer Welle, deterministisch mit festem Seed. */
public final class Simulation {
    public final Grid grid;
    public final Lcg rng;
    public final StrategyModule strategy = new StrategyModule();

    public int integrity = 100;
    public int killed;
    public int leaked;
    public int tick;

    public Simulation(Lcg rng) {
        this.grid = new Grid(12, 8);
        this.rng = rng;
    }

    public List<String> run(int waves) {
        if (waves < 1) {
            throw new IllegalArgumentException("waves must be >= 1");
        }
        List<String> report = new ArrayList<>();
        List<ImmuneTurret> turrets = new ArrayList<>();
        for (int w = 0; w < waves; w++) {
            turrets = strategy.planTurrets(w, turrets, grid, rng);
            List<Pathogen> pathogens = new WaveFactory().create(w, rng, grid);
            int waveTick = 0;
            while (!pathogens.isEmpty() && waveTick < 200) {
                waveTick++;
                tick++;
                for (ImmuneTurret t : turrets) {
                    Pathogen target = t.pickTarget(pathogens);
                    if (target != null) {
                        target.hp -= t.damage;
                    }
                }
                Iterator<Pathogen> it = pathogens.iterator();
                while (it.hasNext()) {
                    Pathogen p = it.next();
                    if (p.hp <= 0) {
                        it.remove();
                        killed++;
                    }
                }
                for (Pathogen p : pathogens) {
                    p.moveStep();
                }
                it = pathogens.iterator();
                while (it.hasNext()) {
                    Pathogen p = it.next();
                    if (p.reachedExit(grid.width)) {
                        it.remove();
                        leaked++;
                        integrity = Math.max(0, integrity - 10);
                    }
                }
            }
            report.add("Welle " + (w + 1) + ": Integrity=" + integrity + " Killed=" + killed
                    + " Leaked=" + leaked + " Turrets=" + turrets.size());
        }
        return report;
    }
}
