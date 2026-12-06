# BioDefense-Kern (Q84 Redeliver)

Immunsystem als Tower-Defense-Simulation. Reines Java, keine externen Abhängigkeiten, deterministisch mit Seed 42 (Projekt-Konvention MiniRng-42).

## Eclipse-Import

1. In Eclipse: **File → Import → General → Existing Projects into Workspace**
2. Verzeichnis `biodefense/` auswählen (enthält `.project` und `.classpath`)
3. Import bestätigen, Projekt erscheint als Java-Projekt namens `biodefense`
4. `src/biodefense/Main.java` öffnen → Rechtsklick → **Run As → Java Application** (Argument `DEMO` oder `TEST`)

## Konsole

```
javac -d bin src/biodefense/*.java
java -cp bin biodefense.Main DEMO
java -cp bin biodefense.Main TEST
```

Erwartet bei TEST: **5/5 Selbsttests bestanden.**

## Visual Studio-Alternative (Compiler Level 2, Q87-Vorbereitung)

Projektordner in VS öffnen, Java-Erweiterung nutzen. Mistral/Claude sind dort bereits integriert:
Welt in Sprache beschreiben → Modell kompiliert → `Main TEST` bleibt das Gate → Commit als Evidenz.

## Architektur

| Baustein | Aufgabe |
| --- | --- |
| `Lcg` | deterministischer 32-Bit-Zufall (Seed 42) |
| `Grid` | 12×8-Gitter, Pathogene links, Ziel rechts |
| `Pathogen` | Modell-Erreger (fiktive Typen, hp/speed) |
| `ImmuneTurret` | Abwehr, nearest-target in Manhattan-Reichweite |
| `StrategyModule` | plant Türme pro Welle, Budget-Deckel = 8 (Wächter) |
| `WaveFactory` | wachsende, deterministische Wellen |
| `Simulation` | Hauptschleife, Welle für Welle, Bericht |
| `Main` | DEMO + 5 Selbsttests (T1–T5) |

## Wächter-Regeln (Q83/Q82 übernommen)

- **BUDGET_CAP = 8**: Türme wachsen nur mit der Wellenzahl, Deckel gegen Überoptimierung (analog Zustimmungs-Gate).
- **Keine Erregeroptimierung**: Die Simulation modelliert Abwehr und Resilienz, keine Schadensmaximierung (12-Krankheiten-Atlas-Prinzip).
- **Determinismus**: gleicher Seed = identischer Bericht (T2, T5).

## Nächste Schritte

- **Q85 Immun-Evolution-Fusion**: MatrixgameImmuneEvolutionV51 + Immun-Matrix-Simulation hier einbringen (Angriffsmuster aus dem 12-Krankheiten-Atlas als Pathogen-Typen).
- **Q86 Plague-Analogie-Layer**: Ausbreitungs-/Abwehrmechaniken auf eigener, sicherer Ebene.
- **Q87 Compiler Level 2 Pilot**: erste beschreibbare Welt in VS kompilieren, Tests als Gate.

Nach Compile in Eclipse: Evidenzklasse C → A („Der echte Compile"-Serie, Kandidat 17).
