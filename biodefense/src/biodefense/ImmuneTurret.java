package biodefense;

import java.util.List;

/** Immunabwehr-Turm: trifft das naechste Pathogen in Manhattan-Reichweite. */
public final class ImmuneTurret {
    public final int x;
    public final int y;
    public final int range;
    public final int damage;

    public ImmuneTurret(int x, int y, int range, int damage) {
        if (range < 1 || damage < 1) {
            throw new IllegalArgumentException("range and damage must be >= 1");
        }
        this.x = x;
        this.y = y;
        this.range = range;
        this.damage = damage;
    }

    public Pathogen pickTarget(List<Pathogen> pathogens) {
        Pathogen best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Pathogen p : pathogens) {
            if (p.hp <= 0) {
                continue;
            }
            int dist = Math.abs(p.x - x) + Math.abs(p.y - y);
            if (dist <= range && dist < bestDist) {
                best = p;
                bestDist = dist;
            }
        }
        return best;
    }
}
