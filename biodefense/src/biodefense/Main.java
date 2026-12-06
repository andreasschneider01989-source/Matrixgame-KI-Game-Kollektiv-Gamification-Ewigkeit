package biodefense;

import java.util.List;

/**
 * BioDefense-Kern (Q84 Redeliver, Evidenzklasse C bis Compile).
 * Start (Eclipse oder Konsole):
 *   java biodefense.Main DEMO   -> 5 Wellen mit Bericht
 *   java biodefense.Main TEST   -> 5/5 Selbsttests
 */
public final class Main {
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "DEMO";
        if ("TEST".equals(mode)) {
            runTests();
            return;
        }
        Simulation sim = new Simulation(new Lcg(42));
        List<String> report = sim.run(5);
        for (String line : report) {
            System.out.println(line);
        }
        System.out.println("Endstatus: Integrity=" + sim.integrity + " Killed=" + sim.killed
                + " Leaked=" + sim.leaked + " Ticks=" + sim.tick);
        System.out.println("Selbsttests: java biodefense.Main TEST");
    }

    static void runTests() {
        Simulation sim = new Simulation(new Lcg(42));
        List<String> report = sim.run(3);
        check("T1 drei Wellen berichtet", report.size() == 3);

        List<String> again = new Simulation(new Lcg(42)).run(3);
        check("T2 Reproduzierbarkeit (Seed 42)", again.equals(report));

        check("T3 Turm-Deckel waechst 2,3,4 (Budget-Waechter)",
                report.get(0).contains("Turrets=2")
                        && report.get(1).contains("Turrets=3")
                        && report.get(2).contains("Turrets=4"));

        check("T4 Integritaet im Bereich 0..100", sim.integrity >= 0 && sim.integrity <= 100);

        Simulation b = new Simulation(new Lcg(42));
        b.run(3);
        check("T5 identische Endwerte bei gleichem Seed",
                b.integrity == sim.integrity && b.killed == sim.killed && b.leaked == sim.leaked);

        System.out.println("5/5 Selbsttests bestanden.");
    }

    static void check(String name, boolean ok) {
        if (!ok) {
            throw new AssertionError("FEHLER: " + name);
        }
        System.out.println("OK " + name);
    }
}
