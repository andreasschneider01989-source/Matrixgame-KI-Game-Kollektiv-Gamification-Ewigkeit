package matrixgame.tactics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Deterministic tactical and environmental rules for Matrixgame.
 * All values are dimensionless game parameters, not calibrated field measurements.
 */
public final class StrategicOperationsCore {
    private StrategicOperationsCore() { }

    public enum SpawnLayout {
        RADIAL_RANDOM("Ring – klassischer Start"),
        OPPOSING_FRONT("Gegenüberliegende Fronten"),
        TRIAD("Dreiecks-/Mehrpol-System"),
        CLUSTERED("Bündnisse in Clustern"),
        CORRIDOR("Korridor – gestaffelte Linien");
        private final String label;
        SpawnLayout(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Weather {
        CALM("Klar", 0.940, 1.00, 1.00, 1.00, 1.00, 0.0000, 0.0000),
        WINDY("Wind", 0.935, 0.99, 1.00, 0.96, 1.00, 0.0040, -0.0025),
        RAIN("Regen", 0.925, 0.94, 1.08, 0.91, 0.98, 0.0015, 0.0010),
        STORM("Sturm", 0.900, 0.86, 0.92, 0.78, 1.02, 0.0090, -0.0060),
        DROUGHT("Dürre", 0.940, 0.98, 0.62, 1.04, 1.00, 0.0010, 0.0005),
        BLOOM("Wachstumsphase", 0.940, 1.00, 1.28, 1.00, 1.00, 0.0005, 0.0000);

        private final String label;
        private final double drag, movement, growth, visibility, gravity, windX, windY;
        Weather(String label, double drag, double movement, double growth, double visibility,
                double gravity, double windX, double windY) {
            this.label = label; this.drag = drag; this.movement = movement; this.growth = growth;
            this.visibility = visibility; this.gravity = gravity; this.windX = windX; this.windY = windY;
        }
        public double drag() { return drag; }
        public double movement() { return movement; }
        public double growth() { return growth; }
        public double visibility() { return visibility; }
        public double gravity() { return gravity; }
        public double windX() { return windX; }
        public double windY() { return windY; }
        @Override public String toString() { return label; }
    }

    public enum Terrain {
        OPEN(1.00, 1.00), FOREST(0.90, 1.04), RIDGE(0.82, 0.94), MARSH(0.69, 1.12), WATER(0.54, 0.90);
        private final double movement, regeneration;
        Terrain(double movement, double regeneration) { this.movement = movement; this.regeneration = regeneration; }
        public double movement() { return movement; }
        public double regeneration() { return regeneration; }
    }

    public enum Formation {
        WEDGE("Keil"), LINE("Linie"), COLUMN("Kolonne"), RING("Ring"), SCREEN("Breite Sicherung");
        private final String label;
        Formation(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Intent { DEFEND, RESUPPLY, RESEARCH, EXPAND, RESTORE, DIPLOMACY }

    public record Vector2(double x, double y) {
        public Vector2 {
            if (!Double.isFinite(x) || !Double.isFinite(y))
                throw new IllegalArgumentException("Vector components must be finite");
        }
        public Vector2 add(Vector2 other) { return new Vector2(x + other.x, y + other.y); }
        public Vector2 rotate(double angle) {
            double c = Math.cos(angle), s = Math.sin(angle);
            return new Vector2(x * c - y * s, x * s + y * c);
        }
        public double length() { return Math.hypot(x, y); }
    }

    public record TerrainSample(Terrain type, double movementFactor, double regenerationFactor,
                                 double fieldValue) {
        public TerrainSample {
            if (type == null || !Double.isFinite(movementFactor) || !Double.isFinite(regenerationFactor)
                    || !Double.isFinite(fieldValue))
                throw new IllegalArgumentException("terrain sample values must be finite and typed");
        }
    }

    public record Signals(double threat, double supply, double technologyGap,
                          double expansionOpportunity, double habitatDeficit,
                          double alliancePotential) {
        public Signals {
            checkUnit(threat, "threat"); checkUnit(supply, "supply");
            checkUnit(technologyGap, "technologyGap"); checkUnit(expansionOpportunity, "expansionOpportunity");
            checkUnit(habitatDeficit, "habitatDeficit"); checkUnit(alliancePotential, "alliancePotential");
        }
    }

    public record StrategyDecision(Intent intent, double confidence, String rationale,
                                   List<IntentScore> rankedScores) { }
    public record IntentScore(Intent intent, double score) { }

    /** Seeded but bounded start layouts. The classic radial layout remains the default. */
    public static Vector2 spawnCenter(SpawnLayout layout, int team, int teamCount,
            double radius, double rotation, long seed) {
        if (layout == null) throw new IllegalArgumentException("layout is required");
        if (teamCount < 1 || teamCount > 6 || team < 0 || team >= teamCount)
            throw new IllegalArgumentException("team must be inside a 1..6 team setup");
        if (!(radius > 0) || !Double.isFinite(radius) || !Double.isFinite(rotation))
            throw new IllegalArgumentException("radius and rotation must be finite; radius must be positive");
        double angle = rotation + team * (Math.PI * 2.0 / teamCount);
        return switch (layout) {
            case RADIAL_RANDOM, TRIAD -> {
                double jitter = layout == SpawnLayout.RADIAL_RANDOM ? hashUnit(seed, team) * 0.16 - 0.08 : 0.0;
                double r = radius * (1.0 + (layout == SpawnLayout.RADIAL_RANDOM ? hashUnit(seed ^ 0x4f1bbcdcL, team) * 0.12 - 0.06 : 0.0));
                yield new Vector2(Math.cos(angle + jitter) * r, Math.sin(angle + jitter) * r);
            }
            case OPPOSING_FRONT -> {
                if (teamCount == 1) yield new Vector2(0, 0);
                double side = (team & 1) == 0 ? -1.0 : 1.0;
                int lane = team / 2;
                double y = (lane - (teamCount - 1) / 4.0) * Math.max(105.0, radius * 0.30);
                yield new Vector2(side * radius, y);
            }
            case CLUSTERED -> {
                int clusterCount = Math.max(1, (teamCount + 1) / 2);
                int cluster = team / 2;
                int member = team % 2;
                double clusterAngle = rotation + cluster * (Math.PI * 2.0 / clusterCount);
                double centerRadius = radius * 0.88;
                double lateral = member == 0 ? -1.0 : 1.0;
                Vector2 center = new Vector2(Math.cos(clusterAngle) * centerRadius, Math.sin(clusterAngle) * centerRadius);
                Vector2 local = new Vector2(-Math.sin(clusterAngle) * lateral * 48.0,
                        Math.cos(clusterAngle) * lateral * 48.0);
                yield center.add(local);
            }
            case CORRIDOR -> {
                double x = (team & 1) == 0 ? -radius : radius;
                int lane = team / 2;
                double y = (lane - (teamCount - 1) / 4.0) * Math.max(135.0, radius * 0.38);
                yield new Vector2(x, y);
            }
        };
    }

    /** Deterministic continuous-ish terrain field; no per-tick random calls are required. */
    public static TerrainSample sampleTerrain(double x, double y, long seed) {
        if (!Double.isFinite(x) || !Double.isFinite(y))
            throw new IllegalArgumentException("terrain coordinates must be finite");
        double phase = (seed & 0xffffL) * 0.00019;
        double broad = Math.sin(x / 175.0 + phase) * 0.34
                + Math.cos(y / 143.0 - phase * 1.7) * 0.31
                + Math.sin((x + y) / 91.0 + phase * 0.7) * 0.20;
        long cellX = (long) Math.floor(x / 53.0);
        long cellY = (long) Math.floor(y / 53.0);
        double detail = hashUnit(seed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellY * 0xC2B2AE3D27D4EB4FL), 17) - 0.5;
        double value = Math.max(-1.0, Math.min(1.0, broad + detail * 0.48));
        Terrain type = value < -0.39 ? Terrain.WATER
                : value < -0.07 ? Terrain.MARSH
                : value < 0.23 ? Terrain.OPEN
                : value < 0.56 ? Terrain.FOREST : Terrain.RIDGE;
        return new TerrainSample(type, type.movement(), type.regeneration(), value);
    }

    /** Small periodic wind force; bounded to avoid unphysical runaway drift in the game model. */
    public static Vector2 windForce(Weather weather, long tick, int entityId) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        double phase = tick * 0.035 + entityId * 0.71;
        double gust = 0.65 + 0.35 * Math.sin(phase);
        return new Vector2(weather.windX * gust, weather.windY * (0.7 + 0.3 * Math.cos(phase * 0.83)));
    }

    /** Local slot positions in a formation, rotated toward the clicked destination. */
    public static List<Vector2> formationOffsets(Formation formation, int unitCount,
            double spacing, double headingRadians) {
        if (formation == null) throw new IllegalArgumentException("formation is required");
        if (unitCount < 0 || unitCount > 1800) throw new IllegalArgumentException("unitCount must be in [0, 1800]");
        if (!(spacing > 0.0) || !Double.isFinite(spacing) || !Double.isFinite(headingRadians))
            throw new IllegalArgumentException("spacing and heading must be finite; spacing must be positive");
        ArrayList<Vector2> result = new ArrayList<>(unitCount);
        for (int i = 0; i < unitCount; i++) {
            double forward = 0, lateral = 0;
            switch (formation) {
                case LINE -> lateral = (i - (unitCount - 1) / 2.0) * spacing;
                case COLUMN -> forward = -i * spacing;
                case RING -> {
                    double radius = Math.max(spacing, spacing * unitCount / (2.0 * Math.PI));
                    double angle = unitCount <= 1 ? 0 : (2.0 * Math.PI * i / unitCount);
                    forward = Math.cos(angle) * radius;
                    lateral = Math.sin(angle) * radius;
                }
                case WEDGE -> {
                    if (i == 0) { forward = 0; lateral = 0; }
                    else {
                        int row = (i + 1) / 2;
                        forward = -row * spacing;
                        lateral = (i % 2 == 1 ? -1 : 1) * row * spacing * 0.78;
                    }
                }
                case SCREEN -> {
                    int rankWidth = Math.max(1, (int) Math.ceil(Math.sqrt(unitCount * 1.8)));
                    int row = i / rankWidth;
                    int column = i % rankWidth;
                    forward = -row * spacing;
                    int rowCount = Math.min(rankWidth, unitCount - row * rankWidth);
                    lateral = (column - (rowCount - 1) / 2.0) * spacing;
                }
            }
            result.add(new Vector2(forward, lateral).rotate(headingRadians));
        }
        return List.copyOf(result);
    }

    /** Utility-based strategy choice with a ranked, explainable output. */
    public static StrategyDecision chooseIntent(Signals signals) {
        if (signals == null) throw new IllegalArgumentException("signals are required");
        ArrayList<IntentScore> ranked = new ArrayList<>();
        ranked.add(new IntentScore(Intent.DEFEND, signals.threat * 1.15 + (1 - signals.supply) * 0.10));
        ranked.add(new IntentScore(Intent.RESUPPLY, (1 - signals.supply) * 0.95 + (1 - signals.expansionOpportunity) * 0.10));
        ranked.add(new IntentScore(Intent.RESEARCH, signals.technologyGap * 0.92 + signals.supply * 0.12));
        ranked.add(new IntentScore(Intent.EXPAND, signals.expansionOpportunity * 0.84 + signals.supply * 0.22 - signals.threat * 0.28));
        ranked.add(new IntentScore(Intent.RESTORE, signals.habitatDeficit * 0.95 + (1 - signals.threat) * 0.08));
        ranked.add(new IntentScore(Intent.DIPLOMACY, signals.alliancePotential * 0.78 + signals.threat * 0.16));
        ranked.sort(Comparator.comparingDouble(IntentScore::score).reversed().thenComparing(s -> s.intent().ordinal()));
        IntentScore first = ranked.get(0);
        double second = ranked.size() > 1 ? ranked.get(1).score() : first.score();
        double confidence = Math.max(0.0, Math.min(1.0, (first.score() - second) / Math.max(0.20, Math.abs(first.score()))));
        String reason = switch (first.intent()) {
            case DEFEND -> "Bedrohungsdruck priorisiert den Schutz eigener Einheiten und Infrastruktur.";
            case RESUPPLY -> "Knappheit priorisiert Versorgung und sichere Ressourcenwege.";
            case RESEARCH -> "Der Technologieabstand rechtfertigt zusätzliche Forschungsinvestitionen.";
            case EXPAND -> "Verfügbare Ressourcen und geringe lokale Gefahr begünstigen Expansion.";
            case RESTORE -> "Ein schwaches Habitat rechtfertigt ökologische Regeneration.";
            case DIPLOMACY -> "Kooperationspotenzial spricht für Beziehungen und Handel.";
        };
        return new StrategyDecision(first.intent(), confidence, reason, List.copyOf(ranked));
    }

    private static double hashUnit(long seed, int salt) {
        long z = seed + 0x9E3779B97F4A7C15L * (salt + 1L);
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * 0x1.0p-53;
    }

    private static void checkUnit(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0)
            throw new IllegalArgumentException(name + " must be in [0, 1]");
    }
}
