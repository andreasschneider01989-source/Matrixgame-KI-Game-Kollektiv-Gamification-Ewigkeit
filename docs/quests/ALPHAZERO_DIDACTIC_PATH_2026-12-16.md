# AlphaZero Didactic Path — from Strategic Go to Self-Play Learning

**Datum:** 16.12.2026  
**Status:** Lern- und Forschungsroadmap; AlphaZero selbst ist noch nicht implementiert.

## 1. Grundverständnis

AlphaZero ist nicht einfach Minimax mit einer anderen Evaluierungsfunktion. Die veröffentlichte Architektur kombiniert:
- ein Policy-Netz, das Zugprioritäten liefert;
- ein Value-Netz, das den erwarteten Spielausgang bewertet;
- Monte-Carlo-Tree-Search, die diese Netze zur gezielten Suche nutzt;
- Self-Play, aus dem verbesserte Trainingsziele entstehen;
- einen Lernzyklus mit neuen Modellständen und Vergleichen gegen Baselines.

Das Paper von Silver et al. beschreibt die Generalisierung auf Schach, Shogi und Go aus den Spielregeln und Self-Play. Unser Go-Prototyp stellt dafür zunächst eine kontrollierbare Spielumgebung bereit, ist aber selbst noch keine AlphaZero-Implementierung.

## 2. Lernstufen direkt am bestehenden Projekt

### Quest A — Search Literacy
Minimax, Alpha-Beta, MaxN, Zustandsbaum, Branching Factor, Tiefe, terminale vs. heuristische Blätter und Zeitbudget messen. Auf 2×2 und kleinen Graphen nach Möglichkeit exakte Referenzwerte berechnen.

### Quest B — Evaluation Science
Feste Positionssuite und Seeds. Zentralität, Verbindung, Freiheiten, Atari, Isolation und Gebiet als getrennte Features. Profile gegeneinander spielen; Farben tauschen; Punktedifferenz, Streuung, Knoten und Laufzeit protokollieren.

### Quest C — General Topology
Ein Go-Spiel auf einem nicht-rechteckigen Graphen. Danach expandierbares 2×2-Kachelgrid mit endlichem Zugbudget. Erst wenn Zustandsübergänge und ScoreVector testsicher sind, Mehrspielerregeln hinzufügen.

### Quest D — MCTS
UCB/UCT-Auswahl, Simulation, Backup und Root-Policy. Alpha-Beta und MCTS auf gleichen Regeln und identischen Testpositionen vergleichen. MCTS ist ein Suchverfahren, noch kein trainiertes AlphaZero.

### Quest E — Self-Play Data
Jede Partie als Episode speichern: Zustand, legal actions, Besuchszahlen/Policy-Verteilung, Endergebnis, Seed und Agentenversion.

### Quest F — Policy / Value Network
Ein Netz lernt:
- Policy: welche legalen Züge im aktuellen Zustand wahrscheinlich gut sind;
- Value: erwartetes Ergebnis/Score aus der Stellung.

In der klassischen zwei Spieler Nullsummenvariante ist das Value-Ziel ein skalares Ergebnis aus Sicht eines Spielers. Für Mehrspieler braucht es eine Vektor- bzw. spielerspezifische Wertmodellierung und entsprechende MCTS-Backups; das ist eine eigene Generalisierung.

### Quest G — Training Gate
Neues Modell nur übernehmen, wenn es gegen ältere Versionen und einfache Baselines in gepaarten Turnieren reproduzierbar besser spielt und keine Regression in Regel-/Sicherheitstests erzeugt.

## 3. Didaktische Ressourcen

### Start: Google Machine Learning Crash Course
`https://developers.google.com/machine-learning/crash-course`

Geeignet für Grundlagen und praktische, interaktive Übungen zu Daten, Generalisierung, Overfitting, neuronalen Netzen, Embeddings und LLM-Grundlagen. Die Programmierübungen verwenden Python/Colab; das ist eine Ergänzung zur Java-Engine, kein Grund, den bestehenden Java-Prototyp zu ersetzen.

### Vertiefung: Reinforcement Learning Specialization — University of Alberta
`https://www.coursera.org/specializations/reinforcement-learning`

Die vier Kurse behandeln unter anderem Temporal-Difference Learning, Monte Carlo, SARSA, Q-Learning, Policy Gradients und Dyna. Der Capstone baut ein vollständiges RL-System mit einer neuronalen Funktionsapproximation und empirischer Bewertung. Als mittelfristiger Kurs passend, sobald die Grundbegriffe und Python/NumPy sicherer sitzen.

### Primärquelle: AlphaZero
`https://deepmind.google/blog/alphazero-shedding-new-light-on-chess-shogi-and-go/`

Paper: David Silver et al., *A general reinforcement learning algorithm that masters chess, shogi, and Go through self-play*, Science (2018), DOI: `10.1126/science.aar6404`.

### Offene Referenzimplementierung / Didaktik
`https://github.com/google-deepmind/open_spiel/blob/master/docs/alpha_zero.md`

OpenSpiel beschreibt die zentralen Komponenten: Self-Play-Actors mit MCTS/Netzwerk-Evaluator, Learner, Evaluation gegen Standardgegner, Checkpoints und Logs. Das ist ein besonders guter späterer Vergleichsmaßstab für unser Episode-/Tournament-System.

## 4. Kleine Lernschleife statt Kurs- oder Projektüberlastung

Ein Zyklus:
1. Ein Thema auswählen.
2. Ein kurzes Modul oder eine Vorlesung durcharbeiten.
3. Eine konkrete Go-Quest damit umsetzen.
4. Einen automatisierten Test und einen Messwert ergänzen.
5. Erkenntnis und nächste Frage im Journal sichern.

Empfehlung: Google MLCC zunächst nur mit **einem Modul pro Sitzung** starten. Danach die RL-Spezialisierung sequenziell angehen, nicht parallel zu mehreren neuen Frameworks.

## 5. Erfolgsmaß

Nicht die Anzahl angefangener Projekte entscheidet, sondern:
- wiederverwendbare Schnittstellen;
- grüne Tests;
- reproduzierbare Experimente;
- dokumentierte Ergebnisse;
- tatsächlich verbesserte Policies;
- weniger Aufwand für den nächsten ähnlichen Entwicklungsschritt.
