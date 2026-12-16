# Quest — Strategic Game Core v0.1: First Irregular Topology

**Priorität:** nächste aktive technische Quest  
**Datum:** 16.12.2026  
**Savepoint:** `savepoint/strategic-grid-games-2026-12-16`  
**Spezifikation:** `docs/architecture/STRATEGIC_GAME_CORE_GRAPH_SPEC_V0_1.md`

## Ziel

Die aktuelle Go-Engine soll den ersten Schritt vom rechteckigen Feld zu einem allgemeinen Graph-Brett machen, ohne Suchalgorithmen oder Regeln doppelt zu implementieren.

## Umfang dieser Quest

- Genau zwei Spieler.
- Endliche, statische, nicht-rechteckige Topologie.
- Dieselben vereinfachten Matrixgame-Go-Regeln wie bisher.
- Erst Mensch gegen Mensch; anschließend ein Agent mit dem bestehenden Suchinterface.
- Noch keine dynamische Infinity-Erweiterung und noch keine drei oder mehr Farben.

## Minimale Testtopologie

Ein kleiner L-förmiger oder ringförmiger Graph mit mindestens einer fehlenden Rasterposition. Jeder aktive Punkt besitzt eine eindeutige Vertex-ID, optionale 2D-Koordinaten und eine explizite Nachbarschaftsliste.

## Akzeptanzkriterien

1. Rechteckige 3×3- und 4×4-Topologien lassen sich als reguläre Graphen erzeugen.
2. Dieselbe Engine kann eine unregelmäßige Topologie laden.
3. Gruppen, Freiheiten und Gefangennahmen verwenden ausschließlich die Graphkanten.
4. Eine nicht existierende Position ist nicht bespielbar.
5. Die Gebietszuordnung folgt den zusammenhängenden leeren Komponenten und deren Grenzspielern.
6. Ein menschliches Spiel kann vollständig gespielt und wiederholt werden.
7. Minimax/Alpha-Beta oder MaxN kann denselben Regelkern nutzen.
8. Alle bisherigen Go-Regressionstests bleiben bestanden.
9. Ein EpisodeRecord mit Topologie-Hash, Zugfolge und Ergebnis wird gespeichert.

## Arbeitsreihenfolge

A. `BoardTopology` als unveränderliche Struktur (Vertex IDs, Edges, optionale Koordinaten).  
B. Aktuelle Rechteck-Engine über einen RectangularTopology-Adapter anbinden.  
C. Unregelmäßige Fixture-Topologie und Regeltests hinzufügen.  
D. GUI rendert nur aktive Vertices und deren Kanten; keine Regelentscheidung im Renderer.  
E. Episode-/Replay-Datensatz hinzufügen.  
F. Erst danach mit der 2×2-Kachel-Expansion beginnen.

## Nicht-Ziele

- Keine komplette Neuimplementierung von Go.
- Keine MCTS-/Neural-Network-Arbeit in dieser Quest.
- Keine Behauptung, dass beliebige Mehrspielerregeln schon definiert sind.
- Keine Änderung am geschützten Hauptzweig.

## Erfolgskriterium

Ein unregelmäßiges Brett spielt regelkonform denselben Go-artigen Spielablauf wie das bestehende Rechteck, und beide nutzen dieselbe Regel-/Zustands-Engine.
