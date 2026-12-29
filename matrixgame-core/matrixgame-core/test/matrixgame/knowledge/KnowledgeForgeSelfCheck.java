package matrixgame.knowledge;

import matrixgame.core.Claim;
import matrixgame.core.Pal;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Dependency-freie Vertragstests für die Datenstruktur-Schmiede. */
public final class KnowledgeForgeSelfCheck {
    private static int failed;

    private KnowledgeForgeSelfCheck() { }

    public static void main(String[] args) {
        KnowledgeForge forge = new KnowledgeForge();
        KnowledgeRecord a = record("RS-001", Pal.MODEL, "Java", "learning");
        KnowledgeRecord b = record("RS-002", Pal.HYPOTHESIS, "java", "testing");
        KnowledgeRecord c = record("RS-003", Pal.MODEL, "testing");

        forge.add(a);
        forge.add(b);
        forge.add(c);
        check(forge.size() == 3, "Primärspeicher zählt eindeutige Datensätze");
        check(forge.findById("RS-002").orElseThrow().equals(b), "Suche über stabile ID");
        check(forge.findByStatus(Pal.MODEL).equals(List.of(a, c)), "Statusindex erhält Einfügereihenfolge");
        check(forge.findByTag(" JAVA ").equals(List.of(a, b)), "Tagindex normalisiert Großschreibung und Leerraum");
        check(forge.findByTag("missing").isEmpty(), "unbekannter Tag liefert leere Liste");

        boolean duplicateRejected = false;
        try { forge.add(record("RS-001", Pal.FACT, "different")); }
        catch (IllegalArgumentException expected) { duplicateRejected = true; }
        check(duplicateRejected, "doppelte IDs werden abgelehnt");
        check(forge.findByStatus(Pal.MODEL).equals(List.of(a, c)), "abgelehnter Datensatz verändert Index nicht");

        check(forge.remove("RS-002").orElseThrow().equals(b), "Entfernen liefert den entfernten Datensatz");
        check(forge.findByTag("java").equals(List.of(a)), "Entfernen bereinigt Tagindex");
        check(forge.findByStatus(Pal.HYPOTHESIS).isEmpty(), "Entfernen bereinigt Statusindex");
        check(forge.remove("RS-404").isEmpty(), "unbekannte ID kann folgenlos entfernt werden");
        check(forge.size() == 2, "Größe stimmt nach Entfernen");

        boolean resultIsImmutable = false;
        try { forge.all().clear(); }
        catch (UnsupportedOperationException expected) { resultIsImmutable = true; }
        check(resultIsImmutable, "Suchergebnisse geben keine veränderbare interne Liste frei");

        LinkedHashSet<String> mutableTags = new LinkedHashSet<>(Set.of("alpha"));
        KnowledgeRecord immutableRecord = new KnowledgeRecord("RS-004",
                new Claim("synthetic example", Pal.FICTION, 0.0), mutableTags);
        mutableTags.add("outside-change");
        check(!immutableRecord.tags().contains("outside-change"), "Record kopiert Eingabe-Tags defensiv");

        boolean blankTagRejected = false;
        try { record("RS-005", Pal.FACT, "   "); }
        catch (IllegalArgumentException expected) { blankTagRejected = true; }
        check(blankTagRejected, "leere Tags werden abgelehnt");

        boolean badIdRejected = false;
        try { record("bad id", Pal.FACT, "valid"); }
        catch (IllegalArgumentException expected) { badIdRejected = true; }
        check(badIdRejected, "ungültige stabile IDs werden abgelehnt");

        if (failed > 0) {
            System.out.println(failed + " Test(s) fehlgeschlagen.");
            System.exit(1);
        }
        System.out.println("Alle Datenstruktur-Schmiede-Checks bestanden.");
    }

    private static KnowledgeRecord record(String id, Pal status, String... tags) {
        return new KnowledgeRecord(id, new Claim("synthetic claim " + id, status, 0.5), Set.of(tags));
    }

    private static void check(boolean condition, String label) {
        System.out.println((condition ? "PASS " : "FAIL ") + label);
        if (!condition) failed++;
    }
}