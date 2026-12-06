package backtest;

import java.util.ArrayList;
import java.util.List;

/**
 * Q67 — RollingOriginBacktest v0.1 (WORLD MEMORY 001, Issue #67)
 *
 * Zweck: systematischer Lern- und Vergleichsmechanismus ueber dem Forecast Ledger Core (PR #216).
 * Rolling-Origin-Backtest: an jedem Origin wird NUR mit Daten gefittet, die zum Origin-Zeitpunkt
 * beim Provider verfuegbar waren (Verfuegbarkeits-Lag wird respektiert). Evaluation der Prognose
 * erfolgt ERST nach Horizont + Veroeffentlichungslag. Nie-Verfuegbare Datensaetze fallen aus
 * Training UND Evaluation heraus (Ledger-Vertrag).
 *
 * Baselines (v0.1): NAIVE (letzter verfuegbarer Wert) und MA28 (gleitender 28-Tage-Mittelwert).
 * Metriken: MAE, RMSE, MASE (skaliert mit in-sample MAE der Naive-1-Schritt-Forecasts).
 *
 * Evidenzkanon: Spiegel-Logik in Sandbox deterministisch verifiziert (06.12.2026, Klasse C).
 * Erwartete Referenzwerte (synthetische Serie, Trend+Sinus/28, Lag 1, 2 nie-verfuegbare Tage):
 *   Origins insgesamt 54, evaluiert 52 (2 Ziele durch nie-verfuegbare Historie verwaist).
 *   MAE  NAIVE 1.989615 / MA28 1.384045
 *   RMSE NAIVE 2.233340 / MA28 1.678639
 *   Scale 0.297274, MASE NAIVE 6.692871 / MA28 4.655791
 *   Gewinner: MA28. Ehrlicher Befund: MASE > 1 fuer beide -> ein 7-Tage-Horizont ist mit
 *   Niveau-Baselines hart; eine Phasen-Baseline (t-28) ist der naechste Kandidat (Baseline-Zoo).
 * Klasse A nach echtem Compile: javac -Xlint:all -Werror + java backtest.RollingOriginBacktest TEST
 */
public final class RollingOriginBacktest {

    public record Observation(int day, double value, int availableAtDay) { }
    public record Metrics(int origins, int evaluated, double maeNaive, double maeMa,
                          double rmseNaive, double rmseMa, double scale, double maseNaive, double maseMa) { }

    private final List<Observation> series;

    public RollingOriginBacktest(List<Observation> series) {
        this.series = List.copyOf(series);
    }

    /** Wert nur dann sichtbar, wenn er zum Cutoff-Zeitpunkt beim Provider verfuegbar war (Ledger-Vertrag). */
    public Double knownAt(int cutoff, int day) {
        for (Observation o : series) {
            if (o.day() == day) return o.availableAtDay() <= cutoff ? o.value() : null;
        }
        return null;
    }

    /** Letzter zum Cutoff verfuegbarer Beobachtungstag. */
    public int latestKnownDay(int cutoff) {
        for (int d = cutoff; d >= 1; d--) {
            if (knownAt(cutoff, d) != null) return d;
        }
        return -1;
    }

    public Metrics run(int horizon, int maWindow, int minHistory, int lastDay) {
        List<Double> errsNaive = new ArrayList<>();
        List<Double> errsMa = new ArrayList<>();
        int origins = 0;
        for (int origin = minHistory; origin + horizon + 1 <= lastDay; origin++) {
            origins++;
            int lastDay2 = latestKnownDay(origin);
            if (lastDay2 < 1) continue;
            Double naive = knownAt(origin, lastDay2);
            List<Double> vals = new ArrayList<>();
            for (int d = lastDay2; d >= 1 && vals.size() < maWindow; d--) {
                Double v = knownAt(origin, d);
                if (v != null) vals.add(v);
            }
            Double ma = vals.size() == maWindow ? vals.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN) : null;
            Double actual = knownAt(origin + horizon + 1, origin + horizon);
            if (actual == null) continue;
            if (naive != null) errsNaive.add(Math.abs(actual - naive));
            if (ma != null && !ma.isNaN()) errsMa.add(Math.abs(actual - ma));
        }
        double maeN = mean(errsNaive), maeM = mean(errsMa);
        double rmseN = sqrtMean(errsNaive), rmseM = sqrtMean(errsMa);
        // in-sample Scale: MAE der Naive-1-Schritt-Forecasts ueber verfuegbare Tage
        double ins = 0; int n = 0;
        for (int d = 2; d <= lastDay; d++) {
            Double a = knownAt(lastDay, d), b = knownAt(lastDay, d - 1);
            if (a != null && b != null) { ins += Math.abs(a - b); n++; }
        }
        double scale = n > 0 ? ins / n : Double.NaN;
        return new Metrics(origins, errsNaive.size(), maeN, maeM, rmseN, rmseM, scale, maeN / scale, maeM / scale);
    }

    private static double mean(List<Double> xs) { return xs.isEmpty() ? Double.NaN : xs.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN); }
    private static double sqrtMean(List<Double> xs) { return xs.isEmpty() ? Double.NaN : Math.sqrt(xs.stream().mapToDouble(x -> x * x).average().orElse(Double.NaN)); }

    /** Synthetische Referenzserie (deterministisch): Trend + Sinus/28, Werte auf 3 Dezimalstellen. */
    public static List<Observation> syntheticSeries(int days) {
        List<Observation> out = new ArrayList<>();
        for (int d = 1; d <= days; d++) {
            double raw = 10 + 0.05 * d + 2 * Math.sin(2 * Math.PI * d / 28);
            double v = Math.round(raw * 1000.0) / 1000.0;
            out.add(new Observation(d, v, d + 1)); // 1 Tag Veroeffentlichungslag
        }
        out.set(50, new Observation(51, out.get(50).value(), 9999)); // Tag 51: nie verfuegbar
        out.set(20, new Observation(21, out.get(20).value(), 9999)); // Tag 21: nie verfuegbar
        return out;
    }

    private static int expect(String name, double got, double expected, double eps) {
        boolean ok = Math.abs(got - expected) <= eps;
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": got=" + got + " expected=" + expected);
        return ok ? 1 : 0;
    }
    private static int expectEq(String name, long got, long expected) {
        boolean ok = got == expected;
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": got=" + got + " expected=" + expected);
        return ok ? 1 : 0;
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "DEMO";
        if ("TEST".equals(mode)) {
            List<Observation> s = syntheticSeries(90);
            RollingOriginBacktest bt = new RollingOriginBacktest(s);
            // Ledger-Vertrag T1/T2: nie-verfuegbare Tage sind auch bei Cutoff 90 unsichtbar
            int pass = 0, total = 0;
            total++; pass += expectEq("T1-hidden-day51", bt.knownAt(90, 51) == null ? 0 : 1, 0);
            total++; pass += expectEq("T2-hidden-day21", bt.knownAt(90, 21) == null ? 0 : 1, 0);
            // T3: Verfuegbarkeits-Lag: Tag d ist bei Cutoff d noch unsichtbar, bei d+1 sichtbar
            total++; pass += expectEq("T3-lag", (bt.knownAt(40, 40) == null && bt.knownAt(41, 40) != null) ? 1 : 0, 1);
            Metrics m = bt.run(7, 28, 29, 90);
            total++; pass += expectEq("T4-origins", m.origins(), 54);
            total++; pass += expectEq("T5-evaluated", m.evaluated(), 52);
            total++; pass += expect("T6-maeNaive", m.maeNaive(), 1.989615, 1e-5);
            total++; pass += expect("T7-maeMa", m.maeMa(), 1.384045, 1e-5);
            total++; pass += expect("T8-rmseNaive", m.rmseNaive(), 2.233340, 1e-5);
            total++; pass += expect("T9-rmseMa", m.rmseMa(), 1.678639, 1e-5);
            total++; pass += expect("T10-scale", m.scale(), 0.297274, 1e-5);
            total++; pass += expect("T11-maseNaive", m.maseNaive(), 6.692871, 1e-4);
            total++; pass += expect("T12-maseMa", m.maseMa(), 4.655791, 1e-4);
            total++; pass += expectEq("T13-winner", m.maeMa() < m.maeNaive() ? 1 : 0, 1);
            System.out.println("RollingOriginBacktest TEST: " + pass + "/" + total + " bestanden");
            System.out.println("Metriken: " + m);
            if (pass != total) { System.exit(1); }
            return;
        }
        Metrics m = new RollingOriginBacktest(syntheticSeries(90)).run(7, 28, 29, 90);
        System.out.println("RollingOriginBacktest DEMO: " + m);
        System.out.println("Evidence before Confidence. MASE > 1 = ehrliche Grenze der Niveau-Baselines.");
    }
}
