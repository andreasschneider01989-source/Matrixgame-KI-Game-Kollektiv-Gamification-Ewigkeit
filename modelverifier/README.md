# ModelVerifier (Q96, Claude-Regel-Kern)

Kleine Java-17-Bibliothek ohne Abhängigkeiten, die die Kern-Erkenntnis der Multi-Agent-Runde vom 6.12.2026 als Code festhält:

> **Ein bestandener Softwaretest verifiziert die Implementierung gegen ihre Spezifikation — nicht automatisch das wissenschaftliche Modell.**

## Warum das ein Baustein und kein Spruch ist

- `CheckResult.spec(...)` (SPEC_CHECK) kann strukturell **nie** `FACT` liefern (wird im Konstruktor abgelehnt).
- `CheckResult.model(...)` (MODEL_CHECK) bleibt `HYPOTHESE`; `FACT` ist nur über `factFromExternalData` mit externer Quelle erreichbar.
- `FICTION` (Aethel/Zwei-Welten-Erzählwelt) ist im Prüfpfad unzulässig — sie lebt in der Spielwelt, nicht in der Beweiskette.
- `ModelVerifier` führt zwei getrennte Bilanzen: Implementierungsqualität und Modellbeweiskraft.

## Start

```bash
javac -d bin $(find src -name '*.java')
java -cp bin matrixgame.modelverifier.Main TEST   # 6/6 Selbsttests
java -cp bin matrixgame.modelverifier.Main DEMO
```

## Anschluss

- Ergänzt den Java-17-Szenenkern (ChatGPT) um die Beweis-Ebene — keine Konkurrenz, gleiche Paketkonvention.
- Anschluss an den World-Bank-Pilot (Issue #200): Erst wenn eine Zeitreihe mit RunManifest/Quelle geladen ist, darf `factFromExternalData` FACT setzen. Ein Fallback-Datensatz bleibt ausdrücklich `HYPOTHESE` (Lektion aus dem Colab-502: Ersatzwerte sind keine Originaldaten).
- Anschluss an `matrixgame.immune-memory-catalog`: `evidenceStatus` hier, `evidenceStatus` dort — gleiche Begriffe, gleiche Klassen.
