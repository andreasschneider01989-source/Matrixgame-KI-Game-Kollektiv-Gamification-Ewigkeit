# Matrixgame Run Manifest Adapter MVP

**Version:** 1.0.0  
**Stand:** 14. Dezember 2026  
**Status:** erster Adapter- und Protokoll-Slice; LUMINI 0.1.0 ist die erste unterstützte Quelle.

## Ziel

Der Run Manifest Adapter trennt die Beschreibung eines Simulationslaufs von der Engine, die ihn ausgeführt hat. Ein Python-, Java-, Klima- oder Biosphärenmodul soll später dasselbe übergreifende Protokoll ausgeben oder über einen eigenen Adapter darauf abgebildet werden können.

Der Adapter ist **keine Engine** und startet keine Simulation. Er validiert die für den unterstützten Quellvertrag erforderlichen Angaben und normalisiert ein bereits erzeugtes LUMINI-Run-Manifest.

## Architektur

```text
LUMINI source
    |
    v
LUMINI compiler -> Model IR -> formula.scalar runner
                                 |
                                 v
                       LUMINI Run Manifest 0.1.0
                                 |
                                 v
                    adapt_lumini_run_manifest(...)
                                 |
                                 v
                    Matrixgame Run Manifest 1.0.0
                                 |
                +----------------+----------------+
                |                |                |
             Python            Java           Infinity Canvas
             engines           engines         / reports
```

Der erste Adapter ist in `matrixgame_science.run_manifest` implementiert. Der Quellvertrag liegt in `matrixgame-protocol/lumini-run-manifest.schema.json`, der portable Zielvertrag in `matrixgame-protocol/run-manifest.schema.json`; der Modul-Steckbrief steht in `matrixgame_science/run-manifest-adapter.module.json`.

## Mapping LUMINI 0.1.0 -> Matrixgame 1.0.0

| LUMINI-Quelle | Matrixgame-Ziel |
|---|---|
| `run_id` | `run_id` (unverändert) |
| `model_id`, `model_version` | `model.id`, `model.version` |
| `engine_id` | `engine.id` |
| `compiler_version` | `compiler.version`; `compiler.id = LUMINI` |
| `determinism`, `random_seed` | `execution.determinism`, `execution.random_seed` |
| `model_ir_sha256`, `provenance.source_sha256` | `provenance` |
| `outputs` | `results.outputs` |
| `checks` | `validation.checks`; `empirical_validation` wird zu `scientific_validation` |
| `limitations` | `limitations` |
| Quellformat und -version | `adaptation` |

## Bewusste Grenzen

- Nur `run_manifest_version = 0.1.0` wird akzeptiert. Eine unbekannte Version wird abgelehnt, nicht geraten.
- Ausgegeben werden nur erfolgreich erzeugte Quellmanifeste; daher ist der normalisierte Ausführungsstatus `COMPLETED`.
- Nicht vorhandene Angaben wie Start-/Endzeit, Laufzeit, Git-Commit, Solver-Konfiguration, Datensatz-Hashes oder Parameter-Snapshot werden **nicht erfunden** und im ersten Adapter nicht ergänzt.
- `random_seed = null` bleibt `null`; das ist kein Ersatz für einen unbekannten Seed.
- SI-Dimensionsvektoren werden unverändert übernommen. Die numerische Ausgabe bleibt in kohärenten SI-Einheiten.
- `scientific_validation = NOT_PERFORMED` bleibt ausdrücklich sichtbar. Ein erfolgreicher Programmlauf ist kein empirischer Nachweis.
- Die Version 1.0.0 unterstützt zunächst skalare Ausgaben. Zeitreihen, Agentenpopulationen, Raster und räumliche Felder benötigen einen separat versionierten Ergebnistyp.

## Verwendung

Aus dem Repository-Hauptverzeichnis:

```bash
python -m pip install -e .
python examples/run_manifest_adapter_demo.py
python -m pytest
```

Python-API:

```python
from lumini_compiler import compile_file, run_ir
from matrixgame_science.run_manifest import adapt_lumini_run_manifest

model_ir = compile_file("examples/lumini/earth_surface_gravity.lumini")
lumini_manifest = run_ir(model_ir)
matrixgame_manifest = adapt_lumini_run_manifest(lumini_manifest)
```

Die Funktion verändert das Eingabeobjekt nicht und benötigt keine zusätzliche Laufzeit-Abhängigkeit.

## Nächste sinnvolle Ausbaustufen

1. Einen nativen Python-Simulationsadapter mit Zeitstempeln, Parameter-Snapshot und Seed ergänzen.
2. Dieselbe JSON-Schema-Vertragsprüfung in Java verfügbar machen.
3. Reproduzierbare Manifest-Dateien zusammen mit Run-Ergebnissen speichern.
4. Ergebnisreferenzen für Zeitreihen, Agentenpopulationen und räumliche Felder ergänzen.
5. Python- und Java-Läufe in einem gemeinsamen Earth-/Biosphären-Beispiel vergleichen.

Jede Stufe erhält eigene Tests und bleibt rückwärtskompatibel oder bekommt eine explizite Schema-Version.
