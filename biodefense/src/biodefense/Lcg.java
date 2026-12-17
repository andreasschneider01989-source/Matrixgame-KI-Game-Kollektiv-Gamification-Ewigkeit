package biodefense;

/** Deterministischer 32-Bit-LCG (Projekt-Konvention MiniRng-42-Stil). */
public final class Lcg {
    private long state;

    public Lcg(long seed) {
        this.state = seed & 0x7fffffffL;
    }

    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive");
        }
        state = (state * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (state % bound);
    }
}
