package de.matrixgame.gravity;

/** Model parameters. No value is silently inferred from display settings. */
public final class GravityConfig {
    private final double gravitationalConstant;
    private final double softeningLength;

    public GravityConfig(double gravitationalConstant, double softeningLength) {
        if (!Double.isFinite(gravitationalConstant) || gravitationalConstant <= 0.0) {
            throw new IllegalArgumentException("gravitationalConstant must be finite and positive");
        }
        if (!Double.isFinite(softeningLength) || softeningLength < 0.0) {
            throw new IllegalArgumentException("softeningLength must be finite and non-negative");
        }
        this.gravitationalConstant = gravitationalConstant;
        this.softeningLength = softeningLength;
    }

    public double gravitationalConstant() { return gravitationalConstant; }
    public double softeningLength() { return softeningLength; }
}
