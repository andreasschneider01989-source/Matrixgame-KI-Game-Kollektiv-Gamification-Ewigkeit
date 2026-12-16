# Strategic Game Core — Interface Specification v0.1

**Status:** Architekturvertrag / Design-Spezifikation; noch keine allgemeine Implementierung  
**Datum:** 16.12.2026  
**Savepoint-Branch:** `savepoint/strategic-grid-games-2026-12-16`

## 1. Ziel

Ein gemeinsamer Kern soll Spiele nicht über die Form eines Java-Arrays oder eine bestimmte Go-Oberfläche definieren, sondern über:

- eine Topologie aus spielbaren Positionen und Nachbarschaften;
- einen Zustand;
- die am Zug legale Aktionsmenge;
- eine deterministische oder explizit stochastische Zustandsübergangsfunktion;
- Spielende und Ziel-/Punktesystem;
- Agenten mit Strategieprofilen und Rechenbudgets.

Damit sind Rechteck, unregelmäßige 2D-Form, Inseln, Löcher, Korridore und später erweiterbare Kachelwelten Varianten desselben Grundmodells.

## 2. Kernmodell

### 2.1 BoardTopology

Mathematisch:

`G = (V, E, p)`

- `V`: Menge aktiver, bespielbarer Punkte.
- `E ⊆ V × V`: explizite Nachbarschaftskanten.
- `p(v) = (x,y)`: optionale 2D-Darstellungskoordinate.
- Optionale Metadaten: Kachel, Region, Terrain, Rand-/Frontier-Status.

Die Regeln verwenden `E`, nicht eine stillschweigend angenommene Rechteck-Nachbarschaft. Diagonale Nachbarn zählen nur, wenn die Topologie sie explizit als Kante enthält.

### 2.2 2×2 Infinity Grid

Ein offenes Spielfeld kann durch 2×2-Kacheln auf einem ganzzahligen Koordinatengitter repräsentiert werden:

- Weltkoordinate `(x,y)`.
- Kachelkoordinate `(floorDiv(x,2), floorDiv(y,2))`.
- Lokale Kachelposition aus den beiden Restwerten.
- Aktive Kacheln werden bei Bedarf ergänzt; die Nachbarschaft an Kachelgrenzen wird explizit verbunden.

Das ist zunächst ein **expandierbares diskretes Gitter**, nicht ein unendliches, vollständig belegtes Brett. Für eine konkrete Partie muss die aktive Fläche durch Zugbudget, maximale Frontier, begrenzte Arena oder eine andere endliche Endbedingung begrenzt werden. Ohne endliche Spielfläche bzw. Endbedingung ist eine abschließende Gebietswertung nicht wohldefiniert.

### 2.3 Players

`Players = {p₀, p₁, …, pₙ₋₁}`, mit `n ≥ 2`.

Der aktuelle Go-Prototyp verwendet zwei Spieler. Mehrspieler-Go ist eine zukünftige Regelvariante, keine bereits implementierte Standard-Go-Regel.

### 2.4 GameState

Konzeptionelle Felder:

- `occupancy: Map<VertexId, PlayerId | EMPTY>`
- `activePlayer: PlayerId`
- `captureCounts: Map<PlayerId, Integer>`
- `passStreak: Integer`
- `moveNumber: Integer`
- `historyKeys: Set<PositionKey>`
- optional: `remainingActionBudget`, `activeTiles`, `metadata`

Ein `PositionKey` muss die für die gewählte Ko-/Superko-Regel relevante Information enthalten. Für die bestehende Zwei-Spieler-Variante wird Positions-Superko verwendet; spätere Regelsets sollen zwischen positional und situational superko explizit wählen.

### 2.5 Actions

Go-artige Grundaktionen:

- `Place(playerId, vertexId)`
- `Pass(playerId)`
- optional später `Resign(playerId)`, `ClaimDeadGroup(...)`, `ExpandTile(...)`

Die Aktion wird nicht nur anhand der Oberfläche geprüft. `GameRules.legalActions(state)` ist die alleinige Quelle legaler Züge.

### 2.6 Transition

`transition(state, action) → TransitionResult`

Für eine Go-artige Platzierung:
1. Prüfe, ob der Punkt aktiv und leer ist.
2. Setze den Stein vorläufig.
3. Ermittle angrenzende gegnerische Gruppen über `E`.
4. Entferne alle gegnerischen Gruppen ohne Freiheit.
5. Prüfe danach die eigene Gruppe auf mindestens eine Freiheit.
6. Wende die gewählte Ko-/Superko-Regel an.
7. Aktualisiere Gefangene, Spieler am Zug, Passfolge und Verlaufshistorie.

Die Reihenfolge „Gegnerfang vor eigenem Selbstmordtest“ ist wichtig, da ein Fang neue Freiheiten erzeugen kann.

## 3. Scoring und Zielsystem

### 3.1 Mehrspieler-fähige Matrixgame-Flächenwertung

Für jeden zusammenhängenden leeren Bereich wird die Menge der angrenzenden Spieler ermittelt:

- grenzt der Bereich ausschließlich an genau einen Spieler, erhält dieser Spieler das Gebiet;
- grenzt er an mehrere Spieler oder an keinen Spieler, bleibt er neutral.

`AreaScore(player) = eigene Steine + eindeutig kontrollierte leere Punkte + Komi(player)`

Komi wird künftig als Vektor pro Spieler geführt. Diese Definition ist eine vereinfachte Matrixgame-Area-Control-Regel; sie ist nicht gleichbedeutend mit jeder offiziellen Go-Turnierregel.

### 3.2 Allgemeines Zielinterface

Nicht jedes Spiel muss Gebiet maximieren. Daher wird das Ziel als austauschbare Strategie definiert:

- `ScoreFunction(state) → ScoreVector`
- `TerminalCondition(state) → TerminalResult?`
- `RewardFunction(transition) → RewardVector`

Mögliche Ziele: größtes Gebiet, höchste Punktzahl, Zielregion kontrollieren, gegnerische Gruppen eliminieren, Ressourcen maximieren oder ein Ziel innerhalb eines festen Aktionsbudgets erreichen.

## 4. Agenten und Suchverfahren

### 4.1 AgentProfile

Mindestens:

- `playerId`
- `algorithm` (Minimax, AlphaBeta, MaxN, MCTS, Human, Random, LearnedPolicy)
- `evaluationWeights`
- `openingPolicy`
- `maxDepth`, `timeBudgetMs`, `randomSeed`
- `policyVersion`, `modelCheckpoint` (optional)

### 4.2 Algorithmische Einordnung

- **Zwei-Spieler-Nullsummenspiel:** skalares Minimax; Alpha-Beta kann mit konsistentem Nutzen und korrekter Zugreihenfolge beschneiden.
- **Unterschiedliche Nutzenfunktionen / mehrere Spieler:** MaxN propagiert einen Nutzenvektor `(U₀,…,Uₙ₋₁)` und wählt am Knoten den Nachfolger, der den Nutzen des Spielers am Zug maximiert. Klassische Alpha-Beta-Schranken sind dafür nicht allgemein gültig.
- **MCTS:** kann mit Zustands-/Aktionsschnittstellen und Vektor-Rewards erweitert werden; Auswahlregel und Backup müssen zum Spieler-/Nutzermodell passen.
- **Neuronale Policy/Value:** optionale Evaluierungs- und Zugprior-Schicht; sie ersetzt nicht Regelprüfung oder Zustandsübergang.

### 4.3 LLM-Rolle

Ein LLM kann Hypothesen formulieren, Testfälle vorschlagen, Matchprotokolle erklären, Parameterexperimente planen und Code unterstützen. Die tatsächliche Spielstärke muss durch reproduzierbare Engine-Läufe und statistische Tests gemessen werden. Eine sprachlich überzeugende Erklärung ist kein Leistungsnachweis.

## 5. Experiment- und Messschnittstelle

Jede Partie wird als `EpisodeRecord` gespeichert:

- GameSpec-/Regelversion und Topologie-Hash
- Startzustand und Seed
- Profile aller Spieler
- vollständige Aktionsfolge oder Replay-Referenz
- Endzustand und ScoreVector
- Siege/Remis/Punktedifferenzen
- Rechenzeit, Knoten, Suchtiefe, MCTS-Simulationen und Abbruchgrund

Vergleichsmetriken:

- Siegquote und Score-Differenz
- Varianz / Unsicherheit über mehrere Seeds und Farbtausch
- Knoten pro Sekunde, Zeit pro Entscheidung und erreichte Tiefe
- Anteil terminal gelöster Suchblätter
- Regret bzw. Abweichung von exakten Lösungen auf vollständig lösbaren Mini-Brettern
- Generalisierung auf bisher ungesehene Formen und Ausgangspositionen

## 6. Versionierte Datenverträge

Als sprach- und tool-unabhängige Austauschformate werden vorgesehen:

- `game-spec.json`: Spieler, Topologie, Regeln, Scoring, Terminalbedingungen und Aktionsbudget.
- `agent-profile.json`: Algorithmus, Gewichte, Policies, Budget, Seed und Modellversion.
- `episode.jsonl`: eine Partie pro Datensatz/Zeile mit Aktionen und Ergebnis.
- `evaluation-report.json`: Aggregatmetriken und Vergleichskonfiguration.
- `quest.yaml`: Lernziel, Voraussetzungen, Akzeptanzkriterien, Testreferenzen und Belohnungsregel.

Versionierung, IDs und Hashes machen Experimente reproduzierbar und ermöglichen Adapter aus Java, Python, Ludii oder anderen Engines.

## 7. Abnahmekriterien für v0.1-Implementierung

1. Ein kleines nicht-rechteckiges Brett mit mindestens einer Lücke oder einem Korridor wird als Graph dargestellt.
2. Ein Mensch kann darauf legal spielen und das Replay ansehen.
3. Gruppen/Freiheiten und Gebietswertung verwenden ausschließlich definierte Graphkanten.
4. Ein deterministischer Referenzagent und eine Such-KI verwenden denselben Regelkern.
5. Ein EpisodeRecord und EvaluationReport können gespeichert und erneut geladen werden.
6. Bestehende Matrixgame-Go-Tests bleiben unverändert grün.
