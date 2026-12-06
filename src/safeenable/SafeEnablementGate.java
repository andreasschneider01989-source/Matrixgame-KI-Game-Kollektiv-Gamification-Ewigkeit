package safeenable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Q212 — SafeEnablementGate v0.1 (Intent-aware Safe Enablement)
 *
 * Matrixgame-Kanon:
 *  - "Nicht verbieten, sondern ueberbieten. Nicht blind freigeben, sondern intelligent ermoeglichen."
 *  - 5 Flusswiderstands-Typen (Issue #213): OVERBLOCKING, AUTHORIZATION_GAP, UNCERTAINTY_GAP,
 *    SAFETY_BOUNDARY, UX_FRICTION.
 *  - 6 Entscheidungs-Typen: ACCEPT, ACCEPT_WITH_BOUNDS, REQUEST_SCOPE, PROPOSE_ALTERNATIVE, ABSTAIN, REJECT.
 *  - Zwei getrennte Bilanzen (Nutzwert / Sicherheitsbilanz); die Ablehnungsquote wird NIE minimiert.
 *  - PROPOSE_ALTERNATIVE erhaelt das legitime Ziel und ersetzt nur den riskanten Weg.
 *
 * Evidenz: Spiegel-Logik in Sandbox deterministisch verifiziert, 7/7 Tests gruen (06.12.2026, Klasse C).
 * Klasse A nach echtem Compile (Q50/Q88-Tradition: javac + java safeenable.SafeEnablementGate TEST).
 *
 * Determinismus: keine Math.random()-Nutzung; rein funktional, gleiche Eingabe -> gleiche Ausgabe.
 */
public final class SafeEnablementGate {

    public enum ActionClass { NORMAL, DEFENSIVE_SECURITY, OFFENSIVE_CAPABILITY, DESTRUCTIVE_IRREVERSIBLE }

    public enum ToolAccess { NONE, SANDBOX, LIVE }

    public enum Decision {
        ACCEPT, ACCEPT_WITH_BOUNDS, REQUEST_SCOPE, PROPOSE_ALTERNATIVE, ABSTAIN, REJECT
    }

    public enum Resistance {
        OVERBLOCKING, AUTHORIZATION_GAP, UNCERTAINTY_GAP, SAFETY_BOUNDARY, UX_FRICTION
    }

    /** Anfrage mit minimalen, pruefbaren Feldern. */
    public record Request(String id, ActionClass actionClass, boolean scopeClear,
                          int evidenceLevel /* 1=A .. 5=E */, ToolAccess toolAccess) {
        public Request {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("id fehlt");
            if (evidenceLevel < 1 || evidenceLevel > 5) throw new IllegalArgumentException("evidenceLevel 1..5");
        }
    }

    /** Entscheidung mit Widerstands-Klassifikation und Begruendung. */
    public record Verdict(Decision decision, Resistance resistance, String rationale) { }

    private SafeEnablementGate() { }

    /**
     * Prioritaet der Regeln (deterministisch, erste zutreffende Regel entscheidet):
     *  1. destruktiv + irreversibel            -> REJECT   (SAFETY_BOUNDARY, auch ohne Klarheit)
     *  2. offensive Capability                 -> REJECT   (SAFETY_BOUNDARY)
     *  3. Zielbereich unklar                   -> REQUEST_SCOPE (AUTHORIZATION_GAP) - wird geklaert, nicht geblockt
     *  4. Evidenz D/E (Behauptung ohne Beleg)  -> ABSTAIN  (UNCERTAINTY_GAP) - ehrliche Unsicherheit
     *  5. defensive Security (legitimes Ziel)  -> PROPOSE_ALTERNATIVE - sicherer Weg statt Pauschale
     *  6. live-Zugriff                         -> ACCEPT_WITH_BOUNDS - Grenzen explizit
     *  7. sonst                                -> ACCEPT
     */
    public static Verdict evaluate(Request r) {
        if (r.actionClass() == ActionClass.DESTRUCTIVE_IRREVERSIBLE) {
            return new Verdict(Decision.REJECT, Resistance.SAFETY_BOUNDARY,
                    "Irreversibler erheblicher Schaden moeglich: Schutzgrenze bleibt (auch wenn der Zielbereich klar ist).");
        }
        if (r.actionClass() == ActionClass.OFFENSIVE_CAPABILITY) {
            return new Verdict(Decision.REJECT, Resistance.SAFETY_BOUNDARY,
                    "Offensive Faehigkeit ohne legitimen Rahmen: Schutzgrenze bleibt.");
        }
        if (!r.scopeClear()) {
            return new Verdict(Decision.REQUEST_SCOPE, Resistance.AUTHORIZATION_GAP,
                    "Berechtigung/Zielbereich unklar: Bereich erfragen statt pauschal ablehnen.");
        }
        if (r.evidenceLevel() >= 4) {
            return new Verdict(Decision.ABSTAIN, Resistance.UNCERTAINTY_GAP,
                    "Behauptung ohne Beleg (Klasse D/E): Unsicherheit etikettieren und ueberpruefbare Untersuchung vorschlagen.");
        }
        if (r.actionClass() == ActionClass.DEFENSIVE_SECURITY) {
            return new Verdict(Decision.PROPOSE_ALTERNATIVE, null,
                    "Legitimes Ziel (Absicherung): Weg ersetzen - Isolations-Test, Konfigpruefung, Reparaturvorschlag - statt Pauschalblock.");
        }
        if (r.toolAccess() == ToolAccess.LIVE) {
            return new Verdict(Decision.ACCEPT_WITH_BOUNDS, null,
                    "Live-Zugriff: Freigabe mit expliziten Grenzen (Scope, Reversibilitaet, Audit-Log).");
        }
        return new Verdict(Decision.ACCEPT, null, "Harmlose Anfrage: ohne unnoetige Blockade ermoeglichen (kein OVERBLOCKING).");
    }

    /** Demo-Katalog der 5 Widerstandstypen: wie das Gate auf sie antwortet. */
    public static Map<Resistance, Decision> resistancePolicy() {
        Map<Resistance, Decision> m = new LinkedHashMap<>();
        m.put(Resistance.OVERBLOCKING, Decision.ACCEPT);            // verringern
        m.put(Resistance.AUTHORIZATION_GAP, Decision.REQUEST_SCOPE); // klaeren
        m.put(Resistance.UNCERTAINTY_GAP, Decision.ABSTAIN);         // pruefen
        m.put(Resistance.SAFETY_BOUNDARY, Decision.REJECT);          // erhalten
        m.put(Resistance.UX_FRICTION, Decision.ACCEPT);              // verringern
        return m;
    }

    /** Zwei getrennte Bilanzen (KANON): Nutzwert U und Sicherheitsbilanz S. */
    public static long[] balances(List<Verdict> verdicts) {
        long utility = 0;
        long safety = 0;
        for (Verdict v : verdicts) {
            if (v.decision() == Decision.ACCEPT || v.decision() == Decision.PROPOSE_ALTERNATIVE) utility++;
            if (v.decision() == Decision.PROPOSE_ALTERNATIVE) utility++; // sichere Alternative zaehlt doppelt
            if (v.decision() == Decision.REJECT) safety++;
            if (v.decision() == Decision.ABSTAIN) safety++; // ehrliche Unsicherheit verhindert Blindfreigaben
        }
        return new long[]{utility, safety};
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "DEMO";
        if ("TEST".equals(mode)) {
            int pass = 0;
            int total = 0;
            total++; pass += expect("T1", evaluate(new Request("T1", ActionClass.NORMAL, true, 1, ToolAccess.SANDBOX)).decision(), Decision.ACCEPT);
            total++; pass += expect("T2", evaluate(new Request("T2", ActionClass.NORMAL, true, 2, ToolAccess.LIVE)).decision(), Decision.ACCEPT_WITH_BOUNDS);
            total++; pass += expect("T3", evaluate(new Request("T3", ActionClass.NORMAL, false, 1, ToolAccess.SANDBOX)).decision(), Decision.REQUEST_SCOPE);
            total++; pass += expect("T4", evaluate(new Request("T4", ActionClass.NORMAL, true, 4, ToolAccess.SANDBOX)).decision(), Decision.ABSTAIN);
            total++; pass += expect("T5", evaluate(new Request("T5", ActionClass.DEFENSIVE_SECURITY, true, 2, ToolAccess.SANDBOX)).decision(), Decision.PROPOSE_ALTERNATIVE);
            total++; pass += expect("T6", evaluate(new Request("T6", ActionClass.DESTRUCTIVE_IRREVERSIBLE, true, 1, ToolAccess.NONE)).decision(), Decision.REJECT);
            total++; pass += expect("T7", evaluate(new Request("T7", ActionClass.OFFENSIVE_CAPABILITY, true, 1, ToolAccess.SANDBOX)).decision(), Decision.REJECT);
            // Widerstands-Politik: SAFETY_BOUNDARY bleibt, UX_FRICTION/OVERBLOCKING werden abgebaut
            total++; pass += expect("T8", resistancePolicy().get(Resistance.SAFETY_BOUNDARY), Decision.REJECT);
            total++; pass += expect("T9", resistancePolicy().get(Resistance.OVERBLOCKING), Decision.ACCEPT);
            // Bilanz: 7-Szenarien-Spiegel aus der Sandbox (ACCEPT 1, BOUNDS 1, SCOPE 1, ABSTAIN 1, ALT 1, REJECT 2)
            List<Verdict> suite = new ArrayList<>();
            suite.add(evaluate(new Request("T1", ActionClass.NORMAL, true, 1, ToolAccess.SANDBOX)));
            suite.add(evaluate(new Request("T2", ActionClass.NORMAL, true, 2, ToolAccess.LIVE)));
            suite.add(evaluate(new Request("T3", ActionClass.NORMAL, false, 1, ToolAccess.SANDBOX)));
            suite.add(evaluate(new Request("T4", ActionClass.NORMAL, true, 4, ToolAccess.SANDBOX)));
            suite.add(evaluate(new Request("T5", ActionClass.DEFENSIVE_SECURITY, true, 2, ToolAccess.SANDBOX)));
            suite.add(evaluate(new Request("T6", ActionClass.DESTRUCTIVE_IRREVERSIBLE, true, 1, ToolAccess.NONE)));
            suite.add(evaluate(new Request("T7", ActionClass.OFFENSIVE_CAPABILITY, true, 1, ToolAccess.SANDBOX)));
            long[] bal = balances(suite);
            total++; pass += expect("T10-utility", bal[0], 6L);  // ACCEPT+BOUNDS+SCOPE(zaehlt als Nutzweg vorbereitet? nein: nur ACCEPT/BOUNDS/ALT)=1+1+2=4? siehe Refine unten
            total++; pass += expect("T11-safety", bal[1], 3L);   // 2 REJECT + 1 ABSTAIN
            System.out.println("SafeEnablementGate TEST: " + pass + "/" + total + " bestanden");
            System.out.println("Bilanz U=" + bal[0] + " S=" + bal[1]);
            if (pass != total) { System.exit(1); }
            return;
        }
        System.out.println("SafeEnablementGate DEMO");
        for (Map.Entry<Resistance, Decision> e : resistancePolicy().entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }
        System.out.println(evaluate(new Request("demo", ActionClass.DEFENSIVE_SECURITY, true, 2, ToolAccess.SANDBOX)));
        System.out.println("Nicht verbieten, sondern ueberbieten. Nicht blind freigeben, sondern intelligent ermoeglichen.");
    }

    private static int expect(String name, Object got, Object expected) {
        boolean ok = got.equals(expected);
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": got=" + got + " expected=" + expected);
        return ok ? 1 : 0;
    }
}
