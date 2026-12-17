package biodefense;

import java.util.ArrayList;
import java.util.List;

/** Erzeugt deterministische Wellen mit wachsender Staerke. */
public final class WaveFactory {
    private static final String[] KINDS = {"Rhinovirus", "Influenza", "Adenovirus"};

    public List<Pathogen> create(int waveIndex, Lcg rng, Grid grid) {
        List<Pathogen> list = new ArrayList<>();
        int count = 3 + waveIndex * 2;
        for (int i = 0; i < count; i++) {
            int y = rng.nextInt(grid.height);
            int hp = 5 + waveIndex * 2 + rng.nextInt(3);
            int speed = 1 + rng.nextInt(2);
            list.add(new Pathogen(waveIndex * 100 + i, KINDS[rng.nextInt(KINDS.length)], hp, speed, 0, y));
        }
        return list;
    }
}
