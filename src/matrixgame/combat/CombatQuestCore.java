package matrixgame.combat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data-driven, observable learning progression for the combined-arms branch.
 * XP is game progression only; it is not a measure of a player's personal worth.
 */
public final class CombatQuestCore {
    private CombatQuestCore() { }

    public enum Metric {
        TOWER_LINE_INSPECTIONS,
        RESOURCE_MASS_DELIVERED,
        FRONTIER_OUTPOSTS_BUILT,
        SCREENED_TICKS,
        SIEGE_RESEARCH_LEVEL,
        ENEMY_TOWERS_DESTROYED,
        PROJECTILES_INTERCEPTED
    }

    public record QuestDefinition(String id, String title, String objective,
            Metric metric, double threshold, List<String> prerequisites,
            int xpReward, String hint) {
        public QuestDefinition {
            if (id == null || id.isBlank() || title == null || title.isBlank()
                    || objective == null || objective.isBlank() || metric == null
                    || prerequisites == null || hint == null || hint.isBlank())
                throw new IllegalArgumentException("quest fields are required");
            if (!Double.isFinite(threshold) || threshold <= 0.0)
                throw new IllegalArgumentException("threshold must be finite and positive");
            if (xpReward <= 0) throw new IllegalArgumentException("xpReward must be positive");
            prerequisites = List.copyOf(prerequisites);
        }
    }

    private static final List<QuestDefinition> QUESTS = List.of(
        new QuestDefinition("observe-tower-line", "Die Front verstehen",
                "Untersuche mindestens einen gegnerischen Turm und seine Reichweite.",
                Metric.TOWER_LINE_INSPECTIONS, 1, List.of(), 10,
                "Wähle einen Turm aus. Lies Reichweite, HP und Bedrohungsradius im Inspector."),
        new QuestDefinition("secure-supply", "Nachschub sichern",
                "Liefere mindestens 40 ME Ressourcen an ein eigenes Depot.",
                Metric.RESOURCE_MASS_DELIVERED, 40, List.of("observe-tower-line"), 20,
                "Sorge für eine stabile Lieferkette, bevor du eine neue Front eröffnest."),
        new QuestDefinition("forward-outpost", "Einen Brückenkopf bauen",
                "Errichte einen vorgeschobenen Außenposten an einer strategischen Position.",
                Metric.FRONTIER_OUTPOSTS_BUILT, 1, List.of("secure-supply"), 30,
                "Nutze Bauarbeiter und sichere den Bauplatz mit eigenen Soldaten."),
        new QuestDefinition("screen-the-builders", "Die Bauarbeiter abschirmen",
                "Halte eine Soldaten-Schutzlinie mindestens 80 Ticks lang.",
                Metric.SCREENED_TICKS, 80, List.of("forward-outpost"), 35,
                "Soldaten halten die Front; Bauarbeiter errichten dahinter die nächste Turmreihe."),
        new QuestDefinition("research-siege", "Belagerung erforschen",
                "Erreiche mindestens Forschungsstufe 1 für Belagerungstechnik.",
                Metric.SIEGE_RESEARCH_LEVEL, 1, List.of("screen-the-builders"), 50,
                "Baue Forschung und Materialverarbeitung aus. Reichweite bleibt endlich."),
        new QuestDefinition("break-tower-line", "Die Turmlinie durchbrechen",
                "Zerstöre mindestens einen gegnerischen Turm mit einem koordinierten Angriff.",
                Metric.ENEMY_TOWERS_DESTROYED, 1, List.of("research-siege"), 100,
                "Schütze Belagerungseinheiten mit einer Soldatenlinie und greife aus Distanz an."),
        new QuestDefinition("intercept-projectile", "Abwehrsystem testen",
                "Fange mindestens ein feindliches Projektil mit einem Abwehrsystem ab.",
                Metric.PROJECTILES_INTERCEPTED, 1, List.of("research-siege"), 80,
                "Prüfe Flugzeit, Abfangzeit und Energiekosten, bevor du den Laser aktivierst.")
    );

    public static List<QuestDefinition> definitions() { return QUESTS; }

    public static final class Progress {
        private final Map<Metric, Double> metrics = new EnumMap<>(Metric.class);
        private final Set<String> completed = new HashSet<>();
        private int xp;
        private int totalXp;
        private int level = 1;

        /** Adds a cumulative event value, such as delivered mass or screened ticks. */
        public void addMetric(Metric metric, double amount) {
            requireMetric(metric);
            requireFiniteNonNegative(amount, "amount");
            double updated = metric(metric) + amount;
            if (!Double.isFinite(updated))
                throw new IllegalArgumentException("metric total must remain finite");
            metrics.put(metric, updated);
        }

        /** Stores a monotonic state value, such as the highest research level reached. */
        public void setMetricAtLeast(Metric metric, double value) {
            requireMetric(metric);
            requireFiniteNonNegative(value, "value");
            metrics.merge(metric, value, Math::max);
        }

        public double metric(Metric metric) {
            requireMetric(metric);
            return metrics.getOrDefault(metric, 0.0);
        }

        /** Completes all currently eligible quests; repeated calls are idempotent. */
        public List<QuestDefinition> evaluate() {
            List<QuestDefinition> newlyCompleted = new ArrayList<>();
            boolean changed;
            do {
                changed = false;
                for (QuestDefinition quest : QUESTS) {
                    if (completed.contains(quest.id())) continue;
                    if (!completed.containsAll(quest.prerequisites())) continue;
                    if (metric(quest.metric()) + 1e-12 < quest.threshold()) continue;
                    completed.add(quest.id());
                    awardXp(quest.xpReward());
                    newlyCompleted.add(quest);
                    changed = true;
                }
            } while (changed);
            return List.copyOf(newlyCompleted);
        }

        public List<QuestDefinition> unlockedQuests() {
            List<QuestDefinition> unlocked = new ArrayList<>();
            for (QuestDefinition quest : QUESTS) {
                if (!completed.contains(quest.id())
                        && completed.containsAll(quest.prerequisites())) unlocked.add(quest);
            }
            return List.copyOf(unlocked);
        }

        public QuestDefinition currentQuest() {
            List<QuestDefinition> unlocked = unlockedQuests();
            return unlocked.isEmpty() ? null : unlocked.get(0);
        }

        public String currentHint() {
            QuestDefinition quest = currentQuest();
            return quest == null
                    ? "Alle Kampf-Lernquests abgeschlossen. Experimentiere mit weiteren Strategien."
                    : quest.title() + ": " + quest.hint();
        }

        public boolean isCompleted(String questId) { return completed.contains(questId); }
        public Set<String> completedQuestIds() { return Set.copyOf(completed); }
        public int xp() { return xp; }
        public int totalXp() { return totalXp; }
        public int level() { return level; }
        public int xpNeeded() { return 100 * level; }

        private void awardXp(int amount) {
            xp += amount;
            totalXp += amount;
            while (xp >= xpNeeded()) {
                xp -= xpNeeded();
                level++;
            }
        }
    }

    private static void requireMetric(Metric metric) {
        if (metric == null) throw new IllegalArgumentException("metric is required");
    }

    private static void requireFiniteNonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0)
            throw new IllegalArgumentException(name + " must be finite and non-negative");
    }
}
