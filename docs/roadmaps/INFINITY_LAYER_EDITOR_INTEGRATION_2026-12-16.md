# Infinity Layer Editor — Integration Roadmap

**Datum:** 16.12.2026  
**Status:** Architektur- und Integrationsroadmap; noch kein fertiger Infinity Layer Editor.

## 1. Leitidee

Der Editor soll nicht ein weiteres isoliertes Spiel werden. Er soll bestehende Projekte als versionierte, kombinierbare Module sichtbar machen und verbinden: Spielregeln, 2D-Topologien, Agenten, Suchverfahren, Lernquests, Simulationen, Daten und Community-Beiträge.

Die zentrale Einheit ist ein **Game/Simulation Module** mit Spezifikation, Adapter, Tests, Datenvertrag und nachvollziehbarem Ergebnis.

## 2. Vorgeschlagene Ebenen

1. **Quest & Objective Layer** — Ziel, Randbedingungen, Budget, Messgrößen und Akzeptanztests.
2. **World / Topology Layer** — 2D-Punkte, Kanten, Regionen, 2×2-Kacheln, Formen, Grenzen und optional 3D-Projektion.
3. **State & Action Layer** — sichtbarer Zustand, aktive Spieler, legale Aktionen, Übergänge, History und Replay.
4. **Rule & Scoring Layer** — Go-Gruppen/Freiheiten, Gebiet, Capture, alternative Spielregeln und ScoreVector.
5. **Agent Layer** — menschliche Spieler, Minimax, Alpha-Beta, MaxN, MCTS, Zufall und gelernte Policies; jeder Agent hat ein eigenes versioniertes Profil.
6. **Evaluation & Tournament Layer** — Hin-/Rückspiel, Seeds, Benchmarks, Knoten, Latenz, Punktedifferenz und CSV/JSON-Reports.
7. **Learning Layer** — Self-Play-Episoden, Policy-/Value-Daten, Checkpoints, Modellbewertung und Rollback.
8. **Connector Layer** — Java-Module, Python/Colab, GitHub, Ludii und weitere bestehende Projektadapter.
9. **Knowledge & Community Layer** — Dokumentation, Quests, nachvollziehbare Beiträge, Quellen, Lizenz und Reproduzierbarkeit.

## 3. Anschluss bestehender Projekte

### Matrixgame Go
Erster Referenzadapter. Seine Engine liefert Topologie, Zustände, legale Züge, Übergänge und Scoring. Die aktuelle Oberfläche ist bereits vom Kern getrennt.

### Tic-Tac-Toe
Referenz für kleine, vollständig lösbare Zustandsräume und exakte Minimax-Tests. Dient als Regressionstest für Suchschnittstellen.

### Frühere Matrixgame-Ludii-Unterlagen
In der historischen Sammlung existieren ein `Matrixgame-Ludii Bridge`-Entwurf und Paketideen für `core`, `ludii`, `lumini`, `physics` und `gamification`. Vor einer Wiederverwendung sind tatsächlicher Quellcode, Lizenz, aktuelle Ludii-API, Laufzeit und Offline-/Online-Verhalten erneut zu prüfen. Der Entwurf allein beweist keine lauffähige aktuelle Integration.

### Lumini / Sprache / Encoding
Kann als eigener Quest-Adapter mit Eingabe-/Ausgabeformaten, Übungszuständen, Progression und Replay angeschlossen werden. Er soll nicht von der Go-Engine abhängen.

### Physik / Gaia / Simulationen
Kann denselben State/Action/Reward-/Episode-Verträgen folgen, ohne künstliche Go-Regeln aufzuzwingen. Kontinuierliche Simulationen benötigen dafür einen eigenen Stepper-/Action-Adapter und eine passende Zeitdiskretisierung.

## 4. Technische Schnittstellen

Der Editor sollte zunächst nur diese versionierten Dateien verstehen:

- `game-spec.json`
- `agent-profile.json`
- `episode.jsonl`
- `evaluation-report.json`
- `quest.yaml`

Die erste Umsetzung braucht keinen großen visuellen Graph-Editor: Ein JSON-Importer, ein 2D-Renderer, eine Zustandsinspektion und ein Replay reichen als MVP. Der Renderer liest die Topologiekoordinaten, die Engine kennt nur IDs und Kanten.

## 5. Roadmap mit kleinen Releases

### Release 0 — Savepoint (heute)
Go-Engine, Quellcode, Suchmodi, Profile, Tests, Turnier und diese Architektur-Spezifikation sind gesichert.

### Release 1 — Strategic Game Core v0.1
Graph-Topologie, State/Action/Transition, Spieler-ID, ScoreVector, GameSpec und Replay-Datenvertrag. Erstes nicht-rechteckiges Zwei-Spieler-Spiel.

### Release 2 — Experiment Registry
AgentProfile, Seed, Zeitbudget, Suchparameter und EpisodeRecord versionieren. Feste Vergleichssuites und JSON/CSV-Export.

### Release 3 — Infinity Grid
2×2-Kacheln on-demand erweitern; Frontier-/Move-Budget, Nachbarschaft an Chunk-Grenzen, begrenztes Spielfeld pro Partie und neue unregelmäßige Shapes testen.

### Release 4 — Mehrspieler
Drei oder mehr Farben, Rotation der Spieler, Gruppengefangennahme und mehrdimensionale Scores spezifizieren. MaxN als erste Suchbaseline; MCTS mit Vektor-Backup als zweiter Ansatz.

### Release 5 — MCTS / Self-Play
MCTS mit UCT/PUCT, reproduzierbare Self-Play-Datensätze, Evaluierungsgegner und Checkpoints.

### Release 6 — Policy / Value
Neurales Netz für Aktionsprior und Zustandswert. Trainingsdaten, Modellversion und Turnierresultate werden gespeichert. Bessere Modelle werden nur nach gemessener Verbesserung übernommen.

### Release 7 — Infinity Layer Editor MVP
2D-Canvas, Ebenenumschaltung, JSON-Import, Klick-/Drag-Inspektion, Agentenprofile und Replay. Erst danach komplexere Kollaboration, Plugins und 3D.

## 6. Guardrails gegen Projektzersplitterung

- Ein Haupt-Backlog im bestehenden Matrixgame-Repository; keine neuen Repositories ohne klaren Grund.
- Pro Zyklus genau ein aktives technisches Quest-Ziel; weitere Ideen werden als Backlog-Einträge gesammelt.
- Jede Quest enthält Zweck, Eingänge, Ausgangsartefakte, Tests, Akzeptanzkriterien und Ressourcenbudget.
- Vor Integration: Original sichern, Quelltext und Lizenz lesen, Tests ausführen, Adapter statt Überschreiben.
- Jede externe Community-/Open-Source-Komponente erhält Herkunft, Lizenz, Version und Verantwortlichkeit.
- Keine Erfolgsbehauptung aus Demo- oder Einzelpartie. Ergebnis muss reproduzierbar sein.
- Fortschritt wird in technischen Meilensteinen und separaten persönlichen Lernpunkten dokumentiert.

## 7. Langfristiges Ziel

Ein gemeinsamer Entscheidungs- und Lernbaukasten, in dem Spiele und Simulationen dieselben nachvollziehbaren Grundfragen stellen:

`State → Available Actions → Choice → Transition → Outcome → Evaluation → Learning`

Auf dieser Ebene können Go, andere Grid Games, Lernspiele, Prozesssimulationen und später komplexere Zukunftsszenarien verbunden werden, ohne ihre jeweilige Fachlogik zu vermischen.
