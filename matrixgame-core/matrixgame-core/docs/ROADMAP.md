# Roadmap

## Phase 1 – Matrix Core (hier, Prototyp steht)
- [x] Kernklassen, Allmende-Welt, 4 Entscheidungsalgorithmen, Arena, Selbsttests
- [x] Erster grüner GitHub-Actions-Lauf des Repository-Root-Workflows [`.github/workflows/ci.yml`](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/51276844585) (Matrix Core + Infinity Canvas)
- [x] `ProjectPlanner`: testbare User Stories, IO-Kausalkette, Zeitbox, Prognoseverlauf, Brier-Auswertung und transparente Rangfolge
- [x] `GentleRoutineApp`: lokale Desktop-Interaktion mit manuell gewählter Zeitbox, optionaler Prognose, stiller Pause und neutralem Skip
- [x] `GravityLawBaseline`: ausführbarer D-Dimensionen-Vergleich unter ausdrücklich gesetzter Fluss- und Symmetrieannahme

## Phase 2 – Modell verbessern (Befunde aus E3/E4)
- [ ] `NMaxMax-T`: Zeitkomponente / Lernen über `Agent.learn` (z. B. Gewichte anpassen)
- [ ] Sanktionen oder Reputation, damit Kooperation in gemischten Populationen nicht ausgebeutet wird
- [ ] Evolutionäres Turnier (Replikatordynamik): Welche Strategien setzen sich langfristig durch?
- [ ] Parameter-Sweeps (Wachstumsrate, Rauschen, Populationsgröße) und Sensitivitätsanalyse
- [ ] Bessere Statistik als |t| > 2 (Konfidenzintervalle, Effektgrößen)
- [ ] Produktionsloop mit Basis-, Kandidaten- und Stressszenario über feste Seeds vergleichen

## Phase 3 – Wissensschicht
- [x] Minimaler KnowledgeForge-Prototyp mit stabilen IDs, PAL-/Tagindizes, deterministischer Reihenfolge und Selbsttests (noch ohne Persistenz)
- [ ] Matrixgraph: `KnowledgeObject` mit Relationen `CAUSES`, `SUPPORTS`, `CONTRADICTS` und PAL-Status
- [ ] Ergebnisse (`Result`) automatisch als KnowledgeObjects ablegen
- [ ] Lumini-Tokens als Vokabular für `Message`
- [ ] Szenario-Editor (JSON/YAML statt Code)
- [ ] Private, lokal gespeicherte Arbeit-/Geld-/Habitat-Szenarien mit Einheiten und Provenienz; keine stillschweigende Übertragung aus Spiel-Einheiten
- [ ] Story-Abhängigkeiten über mehrere Quests terminieren und kritischen Pfad aus den Zeitbudgets berechnen
- [ ] Forecast-Historie nach vergleichbaren Quest-Klassen auswerten, bevor Wahrscheinlichkeiten datenbasiert angepasst werden
- [ ] Ausgewählte aktuelle Routine-Quest optional als `UserStory` mit expliziter IO-Kausalkette in den Planner übernehmen
- [ ] Messwerte aus dem Java-Gravity-Simulator in 2D/3D/4D gegen den bedingten Fluss-Exponent prüfen; Diskretisierungsfehler getrennt ausweisen
- [ ] Eine konkrete, dimensionsrichtige Vorhersage des Sechstel-Elektronenmassen-Modells formulieren, bevor ein numerischer Test angelegt wird

## Phase 4 – Offenheit
- [ ] Bestehende Java-Prototypen (Unit Fight Simulator, Genesis Core, Infinity Canvas) auf `World`/`Agent` portieren
- [ ] Cross-Review: andere KIs und Menschen prüfen `results/ARENA.md` und versuchen, Befunde zu widerlegen
- [ ] Reale Szenarien (z. B. ökologische Quests) erst, wenn Modelle an echten Daten geprüft sind

## Gute Einstiegsaufgaben
1. Einen fünften Agent-Typ schreiben und in `Arena.make` registrieren.
2. Ein Experiment E6 mit einer neuen Hypothese ergänzen (Vorbild: `Arena.specs`).
3. Einen Test in `SelfCheck` ergänzen.
4. Ein Diagramm aus `results/ARENA.md` erzeugen.
