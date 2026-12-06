package matrixgame.modelverifier;

import java.util.List;

/**
 * Claude-Regel-Kern (Q96): implementiert vs. bewiesen.
 * Start: java matrixgame.modelverifier.Main TEST
 */
public final class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "DEMO";
        if ("TEST".equals(mode)) {
            runTests();
            return;
        }
        for (String line : demo().report()) {
            System.out.println(line);
        }
        System.out.println("Selbsttests: java matrixgame.modelverifier.Main TEST");
    }

    static ModelVerifier demo() {
        ModelVerifier verifier = new ModelVerifier();
        // Softwarequalitaet: Implementierung entspricht der Spezifikation.
        verifier.add(CheckResult.spec("Grid-Randwerte geklemmt", true, "Unit-Test gegen Spezifikation"));
        verifier.add(CheckResult.spec("Seed-Determinismus", true, "Gleicher Seed = identischer Bericht"));
        // Modellebene: Hypothesen, die NIE durch Softwaretests bewiesen werden.
        verifier.add(CheckResult.model("Kopplung erhoehht Kooperation", true,
                "In-Silico-Ergebnis, bleibt HYPOTHESE bis externe Daten"));
        verifier.add(CheckResult.model("Bruecke ohne Consent schadet", true,
                "Zwei-Welten-Experiment Q82, HYPOTHESE"));
        // Nur echte externe Daten duerfen FACT setzen.
        verifier.add(CheckResult.factFromExternalData("Bevoelkerung DE 2024", true,
                "Quelle: World-Bank-Zeitreihe SP.POP.TOTL (pilot, Quelle im RunManifest)"));
        return verifier;
    }

    static void runTests() {
        // T1: Demo laeuft, SPEC- und MODEL-Bilanzen getrennt.
        ModelVerifier demo = demo();
        check("T1 Trennung SPEC/MODEL", demo.specTotal() == 2 && demo.modelTotal() == 3
                && demo.specPassed() == 2 && demo.modelPassed() == 3);

        // T2: Ein bestandener SPEC_CHECK erhoegt die hoechste Evidenz nie ueber MODEL.
        ModelVerifier onlySpec = new ModelVerifier();
        onlySpec.add(CheckResult.spec("alles gruen", true, "perfekte Software"));
        check("T2 perfekte Software bleibt bei MODEL-Evidenz",
                onlySpec.highestAchievedEvidence() == EvidenceClass.MODEL);

        // T3: Nur externe Daten erreichen FACT.
        check("T3 FACT nur via factFromExternalData", demo.highestAchievedEvidence() == EvidenceClass.FACT);

        // T4: SPEC_CHECK mit FACT wird abgelehnt (Kern der Claude-Regel).
        try {
            new CheckResult("betrug", CheckResult.Kind.SPEC_CHECK, true, EvidenceClass.FACT, "x");
            check("T4 SPEC_CHECK+FACT abgelehnt", false);
        } catch (IllegalArgumentException expected) {
            check("T4 SPEC_CHECK+FACT abgelehnt", true);
        }

        // T5: MODEL_CHECK mit FICTION wird abgelehnt (FICTION gehoert in die Spielwelt).
        try {
            new CheckResult("maerchen", CheckResult.Kind.MODEL_CHECK, true, EvidenceClass.FICTION, "x");
            check("T5 MODEL_CHECK+FICTION abgelehnt", false);
        } catch (IllegalArgumentException expected) {
            check("T5 MODEL_CHECK+FICTION abgelehnt", true);
        }

        // T6: Fehlgeschlagene Checks senken nichts, werden aber sichtbar.
        ModelVerifier mixed = new ModelVerifier();
        mixed.add(CheckResult.spec("Randfall", false, "Bug gefunden"));
        mixed.add(CheckResult.model("Hypothese", false, "widerlegt in dieser Runde"));
        List<String> lines = mixed.report();
        check("T6 FAILs sichtbar in Bericht", lines.get(0).startsWith("FAIL") && lines.get(1).startsWith("FAIL"));

        System.out.println("6/6 Selbsttests bestanden (T1 bis T6).");
    }

    static void check(String name, boolean ok) {
        if (!ok) {
            throw new AssertionError("FEHLER: " + name);
        }
        System.out.println("OK " + name);
    }
}
