# Matrixgame Go — Minimax & Alpha-Beta Quest

**Datum:** 16.12.2026  
**Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Status:** Parametrische Engine; Mensch/KI-Modi; Minimax und Alpha-Beta; 27 Selbsttest-Assertions bestanden.

## Umgesetzt
- Rechteckige Bretter von 2×2 bis 19×19; Komi einstellbar.
- Mensch Schwarz gegen KI Weiß, KI Schwarz gegen Mensch Weiß, zwei Menschen, KI gegen KI.
- Minimax ohne Beschneidung als Referenz und Alpha-Beta-Pruning als beschleunigte Variante.
- Iterative Tiefensuche, maximale Suchtiefe 1–200 und Zeitlimit 50–60.000 ms.
- Suche und manuelle Positionsanalyse laufen im Hintergrund; die Oberfläche bleibt während der Berechnung ansprechbar.
- Analyseanzeige: bester Zug, Perspektive, Algorithmus, abgeschlossene Tiefe, kumulative Knoten, Zeit, terminale Blätter, heuristische Horizont-Blätter und bis zu 20 Zugbewertungen.
- Dieselbe Engine wird von menschlichen Spielern und Suchagenten benutzt; beim Kopieren werden auch die Superko-Historie und Passzustände kopiert.

## Transparente Baseline-Bewertung
Am nichtterminalen Suchhorizont:

`V = Flächenvorsprung × 100 + Freiheits-Signaldifferenz × 2,5 + Gefangenen-Differenz × 1,5`

Terminale Siege/Niederlagen erhalten einen dominierenden Wert. Diese Heuristik ist ein nachvollziehbarer Startpunkt, kein Beweis starken Go-Spiels.

## Validierung
27 Assertions lokal bestanden. Darin enthalten sind Suizidverbot, rechteckige Brettgrößen, Komi, Passende und die Übereinstimmung des Minimax-Wurzelwerts mit Alpha-Beta bei gleicher Suchtiefe auf einer 3×3-Startposition. Alpha-Beta expandierte in diesem Test nicht mehr Knoten als Minimax ohne Pruning.

## Komplexitätsmessung
Ein lokaler Testlauf mit 1,5 Sekunden Suchbudget und maximaler Tiefe 5 ergab:

| Brett | Abgeschlossene Tiefe | Kumulative Knoten, ungefähr |
|---|---:|---:|
| 2×2 | 5 | 341 |
| 2×3 | 5 | 2.118 |
| 3×3 | 5 | 7.954 |
| 4×4 | 5 | 56.870 |
| 9×9 | 2 | 14.970 |
| 19×19 | 1 | 6.613 |

Ein tieferer Lauf mit 15 Sekunden löste 2×2 bei Tiefe 58 vollständig bis zu terminalen Blättern auf (null heuristische Horizont-Blätter). 2×3 erreichte Tiefe 18, blieb aber unvollständig. Hardware- und laufzeitabhängig; keine allgemeingültigen Benchmarks.

## Grenzen
- Die vereinfachte Matrixgame-Flächenwertung bleibt erhalten; nicht sämtliche Turnierregeln sind implementiert.
- Kein Prozess zur Vereinbarung toter Steine, kein Undo/Zugprotokoll, keine vollständige Ko-Test-Suite, keine Transposition Table und noch kein MCTS/neuronales Netz.
- Alpha-Beta kann für schwächere Wurzelzüge Schrankenwerte statt exakter Werte ausgeben; die Oberfläche weist darauf hin.
- „Vollständig gelöst auf dieser Tiefe“ bedeutet: keine heuristischen Horizont-Blätter in der abgeschlossenen Iteration. Das behauptet nicht, größere Bretter gelöst zu haben.

## Nächste Meilensteine
1. Ko/Superko, Mehrfachfang, Rand-Gebiete und Undo gründlicher testen.
2. Zugordnung und Transposition Table mit Berücksichtigung der Superko-Historie.
3. Bewertung um Augen, Gruppenleben, Verbindung, Schnitt und Einfluss erweitern.
4. MCTS und Self-Play.
5. Policy-/Value-Lernen und AlphaZero-Didaktik.

**Lernbrücke:** Perfektes Tic-Tac-Toe-Minimax → Go-Regelkern → begrenztes Minimax → Alpha-Beta → Evaluierung → MCTS → Self-Play.

**Artefaktstatus:** Vollständiger Java-Quelltext und JAR sind im aktuellen Eclipse-ZIP enthalten. Die Java-Quelldatei ist noch nicht in diesen GitHub-Branch übertragen worden; die Dokumentation behauptet dies ausdrücklich nicht.
