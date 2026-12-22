package matrixgame.learning;

/** A deterministic Boolean-expression exercise. */
public final class BooleanLogicTask {
    private final boolean a, b, c;
    public BooleanLogicTask(boolean a, boolean b, boolean c) { this.a = a; this.b = b; this.c = c; }
    public String expression() { return "(A && !B) || (B && C)"; }
    public boolean expected() { return (a && !b) || (b && c); }
    public String prompt() { return "Berechne: " + expression() + " mit A=" + a + ", B=" + b + ", C=" + c; }

    public boolean accepts(String answer) {
        if (answer == null) return false;
        String value = answer.trim().toLowerCase();
        if (value.equals("true") || value.equals("wahr") || value.equals("1")) return expected();
        if (value.equals("false") || value.equals("falsch") || value.equals("0")) return !expected();
        return false;
    }

    /** Exhaustive equivalence check for up to 20 Boolean variables. */
    public static boolean equivalent(BooleanFunction left, BooleanFunction right, int variables) {
        if (left == null || right == null) throw new IllegalArgumentException("Functions must not be null");
        if (variables < 0 || variables > 20) throw new IllegalArgumentException("variables must be in [0,20]");
        int combinations = 1 << variables;
        boolean[] values = new boolean[variables];
        for (int mask = 0; mask < combinations; mask++) {
            for (int bit = 0; bit < variables; bit++) values[bit] = (mask & (1 << bit)) != 0;
            if (left.evaluate(values.clone()) != right.evaluate(values.clone())) return false;
        }
        return true;
    }

    @FunctionalInterface public interface BooleanFunction { boolean evaluate(boolean[] variables); }
}
