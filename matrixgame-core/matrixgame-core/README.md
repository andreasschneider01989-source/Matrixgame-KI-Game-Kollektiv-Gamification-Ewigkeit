# Matrix Core (Matrixgame 2.0 – Phase 1)

Ein kleiner, lauffähiger Kern für ein offenes Netzwerk aus Menschen, KIs, Simulationen und Wissensbausteinen,
das **Ideen in Modelle, Modelle in Experimente und Experimente in nachvollziehbare Erkenntnisse** verwandelt.

Dieses Repository setzt die Grundidee konkret um: Statt einer großen Vision gibt es hier
**Code, der läuft, Experimente, die widerlegt werden können, und Ergebnisse, die jeder nachrechnen kann.**

```
Hypothese -> Simulation -> Experiment -> Messung -> Ergebnis (mit PAL-Status) -> neue Hypothese
```

## Schnellstart

Voraussetzung: Java 21 (keine weiteren Abhängigkeiten).

```bash
bash test.sh     # baut und führt Core-, Planner-, Routine- und Physikchecks aus
bash run.sh 200  # Arena mit 200 Seeds, schreibt results/ARENA.md
java -cp out matrixgame.planning.ProjectPlannerDemo # zeigt Quest-Rangfolge mit synthetischen Daten
java -cp out matrixgame.planning.GentleRoutineApp # öffnet die lokale Routineansicht
java -cp out matrixgame.physics.GravityLawDemo # zeigt die bedingte D-Dimensionen-Baseline
```

Unter Windows PowerShell sind die entsprechenden Befehle `./test.ps1`, `./run.ps1 200`
und `./run-routine.ps1`. `./build.ps1` kompiliert alle Java-Dateien mit dem installierten JDK.

## Bausteine (`src/matrixgame/core`)

| Klasse | Rolle |
|---|---|
| `Node`, `Agent` | alles Adressierbare / aktive Nodes (`decide`, `learn`) |
| `Resource` | alles Begrenzte (hier: logistisch nachwachsender Bestand) |
| `Message` | Informationsfluss (Platzhalter für Lumini-Tokens) |
| `World`, `Simulation` | Zustand + Regeln + Zufall + Rückkopplung + Zeit |
| `Experiment`, `Result` | Hypothese → Test → Ergebnis |
| `Pal`, `Claim` | Probability Annotation Layer: FACT / MODEL / HYPOTHESIS / FICTION + Konfidenz |
| `planning.ProjectPlanner` | User Story → kausale IO-Schritte → Akzeptanztests → Zeitbox → Prognose → Ergebnis |
| `planning.GentleRoutineApp` | lokale, freiwillige nächste Schritte mit Pause, skip ohne Strafscore und manueller Prognose |
| `physics.GravityLawBaseline` | bedingte radiale Fluss-Baseline für verschiedene Raumdimensionen |

Das erste Szenario (`src/matrixgame/commons`) ist eine **Allmende** (Tragedy of the Commons) mit
vier Entscheidungsalgorithmen: `GreedyAgent`, `RandomAgent`, `ReciprocatorAgent` und `NMaxMaxAgent`
(jeder maximiert seinen eigenen Nutzen aus kurzfristigem Ertrag + kollektiver Regeneration + Resilienz − Risiko).

## Erste Befunde (200 Seeds, siehe `results/ARENA.md`)

| Experiment | Urteil |
|---|---|
| E1/E2 reine N-Max-Max- vs. reine Greedy-Population | gestützt: Greedy kollabiert (Lebensdauer 31 Ticks), N-Max-Max überlebt alle 200 |
| E3 gemischte Population 5/5 | **widerlegt**: N-Max-Max-Agents sterben früher (≈20 vs ≈53 Ticks) – reine Kooperation wird ausgebeutet |
| E4 N-Max-Max vs. Reziprozität (Wohlfahrt) | **widerlegt**: die einfache Quotenregel erntet mehr (≈12 500 vs ≈11 100) |
| E5 Negativkontrolle | kein Unterschied gefunden, wie erwartet |

Die widerlegten Hypothesen sind das Wertvollste daran: Sie sagen, wo das Modell als Nächstes verbessert werden muss
(Sanktionen, Lernen, Reputation). Alle Urteile gelten **nur für dieses Modell mit diesen Parametern**
und bleiben auf PAL-Stufe `MODEL` bzw. `HYPOTHESIS` – nie automatisch `FACT`.

## Mitmachen

Siehe [CONTRIBUTING.md](CONTRIBUTING.md) und [docs/ROADMAP.md](docs/ROADMAP.md) (dort stehen konkrete Einstiegsaufgaben).
Lizenz: MIT.

## Verbindung zum Infinity Canvas

Die gemeinsame Produktionsloop, die Abgrenzung zwischen Modellbefund und Realweltvalidierung und der geplante private Ressourcenplaner stehen in [`../PRODUCTION_LOOP.md`](../PRODUCTION_LOOP.md). Die Research-Canvas-Ansicht liegt in [`../infinity-canvas/0.4.7/`](../infinity-canvas/0.4.7/).

Der Repository-Root-Workflow [`.github/workflows/ci.yml`](../../.github/workflows/ci.yml) baut und testet dieses Modul und Infinity Canvas auf Java 21.

## Projektplanung als testbare Quests

Der dependency-freie `ProjectPlanner` speichert eine Story mit überprüfbarem Nutzen, IO-Kausalkette,
Zeitbudget, Tests, Prognoseverlauf und gewähltem Prozessmodell. Die Rangfolge ist eine offengelegte
Heuristik für erwartete Wertpunkte je geschätzter Stunde. Details, Schema und synthetisches Beispiel
stehen in [`docs/PROJECT_PLANNER.md`](docs/PROJECT_PLANNER.md), [`schemas/project-quest.schema.json`](schemas/project-quest.schema.json)
und [`examples/project-quest.synthetic.json`](examples/project-quest.synthetic.json).

Persönliche Planwerte gehören in `private-plans/`; dieser Ordner wird ignoriert und nicht veröffentlicht.
Öffentliche Beispiele enthalten nur synthetische Daten.

## Sanfte Routinen und Physik-Quests

`./run-routine.ps1` öffnet die bedienbare Routineansicht. Sie hat keine Streaks, Töne, Pop-ups,
Push-Mitteilungen oder automatische Nachrichten. Aufgaben und Prognosen bleiben unter
`%USERPROFILE%/.matrixgame/` lokal; das Programm sendet keine Daten. Pause und Überspringen
bleiben ohne Strafscore. Die optionalen Prognosen sind Schätzungen und werden nicht automatisch
verändert. Details stehen in [`docs/GENTLE_ROUTINES.md`](docs/GENTLE_ROUTINES.md).

`java -cp out matrixgame.physics.GravityLawDemo` prüft eine bedingte mathematische Baseline:
bei erhaltener radialer Flussmenge und Kugelsymmetrie folgt in drei euklidischen Raumdimensionen
`I(r) ∝ 1/r²`. Die Zählungen `2³=8` und `3³=27` werden als Kombinatorik geführt und nicht als
physikalischer Beleg. Die offenen Physik-Quests und Annahmen stehen in
[`docs/PHYSICS_QUESTS.md`](docs/PHYSICS_QUESTS.md).


## Cognitive Training, Strategy Search und Mehrspieler-Go v0.1

Neue, engine-neutrale Experimente:
- `strategy.GameDefinition`: legal actions, immutable transitions, player utilities und stabile State-/Action-Keys.
- `strategy.SearchAlgorithms`: Minimax/Alpha-Beta, Max^n, Paranoid und seeded UCT Monte-Carlo Tree Search.
- `go.MultiplayerGo`: explizit gekennzeichnete 2–8-Spieler-Go-Variante mit Gruppen/Freiheiten, Mehrfarben-Schlägen, Suicide-Verbot, positional superko und Area Scoring.
- `cognition.MemoryTrainingGames`: synthetisches Face/Name/Context-Recall sowie visuelles N-back (lag=4 für four-back).

Lokale Start-/Testbefehle:
```bash
bash test.sh
```
```powershell
./test.ps1
```

Die beiden neuen Selbstchecks sind Bestandteil von `test.sh` / `test.ps1`. Das ausführliche Design, Regeln, Grenzen und nächste Quests stehen in [COGNITIVE_TRAINING_AND_GO_DECISION_LAB_V0_1.md](docs/COGNITIVE_TRAINING_AND_GO_DECISION_LAB_V0_1.md).

**Status:** erster getesteter Referenzschnitt, kein fertiges AlphaZero-System. UCT MCTS nutzt zufällige Rollouts, kein neuronales Policy-/Value-Netz und kein selbstüberwachtes Training. Die Mehrfarben-Go-Regeln sind eine eigene Variante, kein Turnier-Go. Die Gedächtnis-Minispiele liefern Messwerte für ihre konkrete Aufgabe; ein allgemeiner IQ-Anstieg oder Ferntransfer wird nicht behauptet. Visual UI, Editor, undo/redo und persistente Session-UI bleiben Folgequests.

`strategy.DecisionTrace` ist der kompakte auditierbare Entscheidungsdatensatz pro Zug; komplette Zustandsserialisierung bleibt Aufgabe eines Engine-spezifischen Snapshot-Adapters.


## Wortfracht — visuelles Arbeitsgedächtnis-Lab v0.1

Ein lokales Browser-Minispiel mit drei beweglichen Wortkästen. Es kombiniert Wortzuordnung, Ein-/Auslagerungsereignisse, Positionswechsel und Abruf der aktuellen Position. Start über apps/multiword-box-lab/index.html; Regeln, Seed und Node-Tests stehen im App-Ordner. Es werden keine persönlichen Antworten automatisch hochgeladen oder in Git committet.


## Grid Tactics AI Lab v0.2

Ein rundenbasiertes, editierbares 2D-Zwei-Team-Strategiespiel mit unveränderlichen Zuständen und genau einer aktivierten Unit je wechselndem Teamzug. Pro Unit ist eine Einzelaktion oder eine Kombination aus Bewegung plus Angriff konfigurierbar. Angriffsziele werden markiert, Unit-Werte inspiziert. Der KI-Kern bietet iterative Minimax-Vertiefung mit Alpha-Beta-Pruning, Zeitlimit und vier Evaluierungsprofilen; Mensch/KI und KI/KI sind getrennt konfigurierbar.

Die lokale Swing-Oberfläche und Startskripte liegen unter [apps/grid-tactics-editor](apps/grid-tactics-editor/README.md). Die neue Suchimplementierung verwendet den generischen GameDefinition-Vertrag und bietet eine auf Grid Tactics zugeschnittene zeitbegrenzte Alpha-Beta-Suche mit austauschbarer Evaluierung. Der side-swapped Tournament-Harness ist eine kleine Vergleichsstichprobe, keine kalibrierte Rangliste. Architektur und Grenzen: [Grid Tactics AI Lab v0.2](../../../docs/GRID_TACTICS_AND_MINIMAX_V0_1.md).

Status: Erweiterungs-Draft auf dem Grid-Tactics-v0.1-PR; noch nicht gemergt. Die Regressionstests prüfen Aktionsökonomie, Turn-Reset, Suchprofile und den farbgetauschten KI-Vergleich. Die Swing-Oberfläche benötigt weiterhin einen manuellen Windows-/Eclipse-UX-Test.
