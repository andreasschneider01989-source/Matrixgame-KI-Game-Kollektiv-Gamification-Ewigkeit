# Matrixgame Open Play & Build — gemeinsame Spiel- und Lernplattform

**Snapshot:** 20 December 2026  
**Status:** architecture proposal / staged roadmap  
**Epistemic labels:** FACT ABOUT REPOSITORY / MODEL / PROPOSAL / OPEN  
**Scope:** public-safe project architecture; no personal health records, account data or private messages

## 1. Vision

Matrixgame soll sich langfristig zu einer offenen Sammlung miteinander verknüpfbarer, spielbarer Welten entwickeln: Menschen und KI-Systeme können Spiele entdecken, spielen, verändern, eigene Szenarien bauen, Quests formulieren und Ergebnisse nachvollziehbar vergleichen.

Die grobe Analogie ist eine Plattform für interaktive Welten statt nur für Videos: Ein Beitrag ist nicht nur ein Clip, sondern ein **spielbares, versioniertes und remixbares Experiment**. Ein gemeinsamer Infinity Canvas könnte später Übersicht, Einstieg, Editor und Beobachtungsraum verbinden. Einzelne Personen oder Teams erhalten dabei eigene Arbeitsbereiche beziehungsweise geforkte Regionen; ihre Änderungen bleiben zunächst getrennte, reviewbare Beiträge und überschreiben keine fremden Welten.

**Leitsatz:** Make the game better than the players found it.  
**Ziel:** Wenn einer gewinnt, gewinnen alle — durch Lernen, offene Beiträge und bessere gemeinsame Werkzeuge.

Das ist eine Architekturvision, noch keine Behauptung, dass bereits eine öffentliche Plattform, Multi-User-Synchronisierung oder ein Rechte-/Account-System existiert.

## 2. Produktprinzipien

1. **Eine kanonische Simulation pro Spielwelt.** Physik und Spielregeln leben im Engine-/Simulationskern. Canvas und andere Renderer zeigen einen validierten Snapshot und senden geprüfte Befehle; sie erfinden keine zweite Spielphysik.
2. **Erst ein vertikaler 2D-Schnitt.** Ein kleiner, verständlicher Spielablauf wird vollständig startbar und testbar, bevor 3D, Echtzeit-Multiplayer oder öffentliche Community-Funktionen beginnen.
3. **Mensch und KI verwenden denselben Aktionsvertrag.** Tastatur, Maus, Controller und Agenten erzeugen logische Aktionen. Dieselben Regeln prüfen alle Aktionen.
4. **Deklarative Bausteine vor beliebigem Code.** Der erste Editor kombiniert typisierte Blöcke und Parameter. Generierter Code wird nicht ungeprüft mit `eval`, dynamischen Imports oder Shell-Befehlen ausgeführt.
5. **Wiederholbarkeit.** Weltversion, Regeln, Seed, Tickfolge und Zustands-Hashes ermöglichen Replay und Vergleich.
6. **Evidenz statt Mehrheitsgefühl.** Fakten, Modellannahmen, Hypothesen und offene Fragen bleiben getrennt. Viele KI-Antworten sind keine unabhängigen Messungen.
7. **Freiwillige, faire Beteiligung.** Beiträge brauchen klare Lizenz und Attribution. Pausen, Ablehnung, Fork und Ausstieg bleiben möglich; Ranglisten und Belohnungen dürfen keinen Druck erzeugen.
8. **Datenschutz durch Standard.** Öffentliche Demos enthalten synthetische oder sauber lizenzierte Daten. Persönliche Gesundheits-, Nachrichten-, Identitäts- und Kontodaten gehören nicht in öffentliche Commits.

## 3. Wiederverwendung vorhandener Bausteine

| Aufgabe | Vorhandene Grundlage | Geplante Rolle |
|---|---|---|
| Gemeinsamer visueller Einstieg | Infinity Canvas, #69, #177, #182 | Spielwelt, Quests, Simulationen und Auswertungen entdecken und inspizieren |
| Einheitlicher Zustand | WorldSnapshot / RunManifest, #97, #137–#140 | Versionierter Weltzustand als gemeinsame Schnittstelle |
| Tastatur und Maus | Input Action Map, #178 | Physische Eingaben in logische Aktionen übersetzen |
| Hilfe und Missionen | Contextual Help / Mission Panel, #179 | Controls und Spielziele aus derselben Action Registry erklären |
| Physik | Grid Physics Core, PR #207 und #277 | Raster, AABB, Kreisscheiben und Kugeln; später Erweiterungen |
| Legacy-Units | Unit-/PhysicsEngine-Adapter, #208 | Explizite Maßstäbe und Kollisionsregeln; kein stiller Verhaltenswechsel |
| Boulder Dash | GameModel / Level Editor, #106, Canvas renderer #140 | Erster vertrauter Spieltyp für Snapshot und Interaktion |
| Strategie und Evolution | Universal Grid Lab, #100 | Gebäude, Ressourcen, Agenten, Evolution und Balancing |
| Agenten-Proposal und Kritik | #158, #160 und Q94/PR #204 | Sichere, überprüfbare Strategievorschläge und unabhängige Reviews |
| Wissen und Kollaboration | Vision Portability, #162; Research Inbox / Quest Router | Aufgaben, Fähigkeiten, Versionen, Attribution und Handoffs |
| Formeln und Modellparameter | LUMINI Model IR / Scalar Compiler | Einheitengeprüfte Gleichungen und wiederverwendbare Modellparameter |
| Gesundheitliche Bildung | Human Health Support Framework, #221 | Quellengebundene, nicht-diagnostische Wissenschafts- und Risikobildung |

**Architekturregel:** Ein neues Modul darf nur dann entstehen, wenn die vorhandenen Verträge den Anwendungsfall nachweislich nicht abdecken. Keine zweite Canvas-Engine, kein paralleles WorldSnapshot und kein unabhängiges Input-System.


### 3.1 Existing keyboard and acceleration path — inspected 20 Dec 2026

This is an important implementation distinction: the repository already contains part of the movement physics, but the main UI does not yet expose it as a keyboard-driven control.

- `src/main/java/de/matrixgame/ui/MatrixGameUI.java` currently installs a Swing `KeyAdapter`. Its current bindings handle select all (`A`), deselect (`Esc`), delete selected units (`Delete`), reset camera (`Space`) and pause/resume (`P`). There is no current continuous acceleration binding in this handler. [Source](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/ui/MatrixGameUI.java)
- `src/main/java/de/matrixgame/core/Unit.java` already stores position, velocity, acceleration, mass and radius. It exposes `getAcceleration()`, `setAcceleration(...)`, velocity accessors and `getMaxSpeed()`. [Source](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/core/Unit.java)
- `src/main/java/de/matrixgame/physics/PhysicsEngine.java` already integrates acceleration into velocity each update and then integrates position using the new velocity; it also applies configured speed limits. Its legacy collision routine merges overlapping movable Units. [Source](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/blob/main/src/main/java/de/matrixgame/physics/PhysicsEngine.java)
- Older BoulderDash / Evolution code has separate step/direction bindings using Swing `InputMap` / `ActionMap`; these are useful historical patterns, not a shared runtime input service.

Therefore the intended integration is **not** to add another private KeyListener to every game. Reuse #178 as the single logical Action Map; human key presses and AI proposals must both become validated actions that update the Unit's acceleration or desired movement under the same rules. #208 must explicitly map legacy game units/scales and preserve the current default merge behavior. Q279 is the first proposed 2D test consumer.

Suggested logical actions for the first 2D arena: `unit.accelerate`, `unit.brake`, `unit.turnLeft`, `unit.turnRight`, `simulation.pause`, `simulation.step`, and `simulation.reset`. Continuous actions should be released on focus loss; action magnitude, maximum acceleration, top speed, timestep and energy cost must be explicit and deterministic.

## 4. Zielarchitektur: von der Idee zum spielbaren Beitrag

Ein Spielpaket soll langfristig aus vorhandenen und versionierten Verträgen zusammengesetzt werden. Zuerst wird geprüft, welche Teile es im Repository bereits gibt; ein neues Schema wird nicht vorschnell eingeführt.

### 4.1 Inhalt eines Game Packages

- **Game identity:** ID, Titel, Kurzbeschreibung, Version, Autor:innen/Agenten, Lizenz und Beitragsregeln.
- **World definition:** Grid/Geometrie, Entities, Units, Materialien und Startzustand.
- **Ruleset:** erlaubte Aktionen, Tick-/Rundenregeln, Ressourcen und Ziele.
- **Physics profile:** 2D/3D-Dimension, Einheiten, Kollisionsrichtlinie und bekannte Grenzen.
- **Controls:** logische Aktionen mit Tastatur-/Mausbindungen aus #178.
- **Agent profiles:** Beobachtungsraum, erlaubte Aktionen, Strategieklasse und Rechenbudget.
- **Quest definition:** Ziel, Voraussetzungen, optionale Aufgaben, Prüfkriterien und Belohnungsregeln.
- **Run manifest:** Seed, Parameter, Engine-/Regelversion, Ereignisfolge, Ergebnis und Provenienz.
- **Evidence metadata:** Quelle, Lizenz, Status FACT / MODEL / HYPOTHESIS / OPEN / FICTION und Review.

Game Package ist zunächst ein **konzeptioneller Paketvertrag**, kein neu eingeführtes Schema. Die erste Implementierung soll vorhandene WorldSnapshot-, Research Artifact-, Quest- und Proposal-Formate wiederverwenden und dokumentierte Lücken melden.

### 4.2 Mini-Block-Editor

Der Editor soll aus kleinen, verständlichen Bausteinen zusammensetzbare Spielregeln ermöglichen:

| Blockfamilie | Beispiel |
|---|---|
| Welt | 2D-Raster, Arena, Zelle, Hindernis, 3D-Raum |
| Körper und Unit | Kreis, Kugel, Gebäude, Ressourcenknoten, Agent |
| Bewegung | Beschleunigen, Bremsen, drehen, springen, Wegpunkt |
| Physik | Masse, Dichte, Gravitation, Kollisionsprofil, Reibung |
| Sensorik | Sichtfeld, Abstand, Energie, Gesundheit, Nachbarschaft |
| Regeln | Wenn-Dann, Timer, Cooldown, Ressourcenbedingung |
| Strategie | Zielpriorisierung, Suche, Minimax, MCTS, Evolution |
| Ziel und Quest | Sammeln, überleben, bauen, erkunden, kooperieren |
| Darstellung | Farbe, Icon, Kameraebene, Inspector-Feld |
| Auswertung | Score, Zeit, Energie, Verluste, Lernkurve |

Blöcke werden als validierte Daten konfiguriert. Formeln können perspektivisch über LUMINI und dessen Einheitenprüfung laufen. Benutzerdefinierter Code wird als Quelltext gespeichert, separat geprüft und nur in einer kontrollierten Entwicklungsumgebung ausgeführt; ein importiertes Game Package darf nicht automatisch beliebige Skripte starten.

### 4.3 Ein gemeinsamer Aktionspfad für Menschen und KI

**Observation → Action Proposal → Validation → Simulation Tick → Event → WorldSnapshot → Renderer**

- Der Mensch drückt beispielsweise eine Taste. Die Input Action Map wandelt diese in `unit.accelerate` oder `simulation.pause` um.
- Ein KI-Agent erhält einen deklarierten Beobachtungsausschnitt und schlägt dieselbe logische Aktion vor.
- Der Validator prüft Kontext, Einheit, Stärke, Energie-/Aktionsbudget und Grenzen.
- Der Simulationskern verarbeitet alle gültigen Aktionen im festen Tick.
- Ein Event-Ledger dokumentiert Input, Regelversion, Seed und resultierenden Zustand.
- Canvas und andere Ansichten lesen den neuen Snapshot.

Eine illustrative Newtonsche Bewegung lautet für ein Zeitintervall `dt`:

```text
v_next = v + a * dt
x_next = x + v_next * dt
F = m * a
```

Die Spielregeln definieren zusätzlich maximale Beschleunigung, Geschwindigkeit, Energieverbrauch, Reibung, Abklingzeit und Spielfeldgrenzen. Diese Parameter sind Spiel-/Modellwerte, nicht automatisch Eigenschaften realer Materialien.

**Wichtig:** Tastatur und KI werden nicht direkt in die Physikengine verdrahtet. Beide verwenden dieselben logischen Aktionen und dieselbe Validierung.

## 5. Spiel- und Simulationsfamilien

### A. 2D Grid / Boulder Dash

Der naheliegende erste Lern- und Interaktionsraum: ein sichtbares Raster, klar erkennbare Objekte, ein Level, ein Ziel und eine Steuerung. Zuerst Snapshot importieren, rendern, auswählen und inspizieren. Danach Commands wie bewegen, graben, sammeln oder warten über eine getestete Action Map einführen.

### B. 2D Arena und Unit Fight

Zunächst zwei bis wenige Units mit Masse, Position, Geschwindigkeit, Beschleunigung und Kollisionsprofil. Danach Teams, Reichweite, Cooldowns, Treffer, Gesundheit und Ressourcen. Physikalische Größen wie Joule und Impuls bleiben von abstrakten Spielpunkten wie Health getrennt.

### C. Strategie- und Evolutionssimulation

Das Universal Grid Lab (#100) wird schrittweise um ein prüfbares RTS-artiges Szenario erweitert: Basis, Ressourcen, Arbeiter, Gebäude, Verteidigung, Forschung und gegnerische Agenten. Ein vertikaler Slice ist besser als ein großer Technologiebaum: beispielsweise ein Verteidigungsturm plus eine fest definierte Angreifergruppe und mehrere reproduzierbare Seeds.

Agentenfamilien können verglichen werden:
- Random/Baseline
- Regelbasiert
- Ressourcen- und Zielpriorisierung
- Greedy / taktische Suche
- Minimax / Alpha-Beta, wo die Spielstruktur passt
- Monte-Carlo Tree Search
- evolutionäre Strategien
- Reinforcement Learning und hybride Agenten

Ein Vergleich ist nur fair, wenn Beobachtungen, erlaubte Aktionen, Regeln und Rechenbudgets offengelegt werden.

### D. 3D und kombinierbare Welten

Erst nach einem stabilen 2D-Vertrag folgen 2.5D und 3D. Dasselbe Weltmodell kann unterschiedliche Renderer speisen. Eine 2D-Projektion ist nicht automatisch ein 3D-Modell: Dimension, Einheiten, Dicke, Geometrie und Datenverlust müssen ausdrücklich deklariert werden. Die bestehende 3D-Kugeldemo ist eine isometrische Projektion, kein echter 3D-Renderer.

### E. Wissenschafts- und Gaia-Simulationen

Messdaten durchlaufen weiterhin die vorhandene Gaia-I/O-Kette: Quelle → Qualitätsprüfung → Einheiten/Zeitraum/Ort → Modell → reproduzierbarer Lauf → Snapshot → Canvas. Spielmechaniken sind nicht automatisch Naturgesetze; echte Daten, synthetische Fixtures und Modellannahmen bleiben unterscheidbar.

## 6. Entscheidungsintelligenz und Lernerfolg messbar machen

Matrixgame Go und andere Strategiespiele können als **domänenspezifische Testumgebungen** für Planung und Entscheidung dienen. Ein Gewinn oder ein hoher Elo-Wert belegt zunächst nur Leistung innerhalb eines bestimmten Spiels und seiner Gegnerpopulation.

Sinnvolle, getrennte Messgrößen:
- Sieg-/Punktquote unter mehreren Seeds und Startpositionen;
- Entscheidungszeit, Rechenbudget und Informationszugang;
- Qualität gegen festgelegte Baselines und unbekannte Test-Szenarien;
- Generalisierung auf neue Karten, Regeln oder veränderte Ressourcen;
- Stabilität, Robustheit und nachvollziehbare Fehlerarten;
- Lernkurve über wiederholte Aufgaben;
- Transfer auf unabhängige Aufgaben, sofern dieser ausdrücklich gemessen wird;
- bei Bildungsstudien: Vorher-/Nachher-Messung, geeignete Vergleichsgruppe, geeignete Aufgaben und Unsicherheitsintervalle.

Elo/TrueSkill kann relative Spielstärke in einem definierten Wettbewerb zusammenfassen. Es ist kein allgemeiner Intelligenz-, IQ- oder Kompetenzwert. Aussagen über Didaktik oder langfristigen Lernerfolg benötigen ein passendes Studiendesign und mehr als Spielpunkte.

## 7. Neurotransmitter und Psychopharmakologie als getrenntes Bildungsmodell

Ein interaktives Modell kann neurobiologische Grundlagen verständlicher machen. Es sollte Mechanismen erklären, nicht individuelle Behandlung entscheiden.

Mögliche didaktische Ebenen:
1. vereinfachte Neurotransmitter-Freisetzung und -Verfügbarkeit;
2. Transporter, Wiederaufnahme und enzymatischer Abbau;
3. Rezeptorbindung und nachgeschaltete Signalwege;
4. zeitlicher Verlauf, Dosis-Wirkungs-Beziehungen nur anhand qualitätsgesicherter veröffentlichter Daten;
5. getrennte Wirkstoffprofile und Zielstrukturen;
6. Unsicherheiten, individuelle Unterschiede und Grenzen der Übertragung von Zell-/Tiermodellen auf Menschen.

**Nicht gleichsetzen:** Neurotransmitterkonzentration, subjektive Begeisterung, Motivation, Aufmerksamkeit, klinische Wirksamkeit und Nebenwirkungen sind verschiedene Ebenen. Eine einzelne Kurve kann sie nicht als eine Messgröße darstellen.

**Nicht-Ziele:** keine Selbstmedikationsanleitung, keine Dosisempfehlung, keine Diagnose, keine Therapieentscheidung, keine Rangliste von Medikamenten und keine Prognose für einzelne Personen. Arzneimittelmechanismen und klinische Aussagen brauchen aktuelle, überprüfbare Fachquellen und medizinische Review. Öffentliche Testdaten sind synthetisch oder korrekt lizenzierte Forschungsdaten; persönliche Gesundheitsdaten bleiben außerhalb des öffentlichen Repositories.

Dieses Thema soll an #221 anschließen. Es ersetzt keine ärztliche Beratung und liefert keine Empfehlung, welches Präparat eine bestimmte Person erhalten sollte.

## 8. Menschliche Zusammenarbeit und Einstieg

Die Plattform soll Zusammenarbeit ermöglichen, ohne dass alle Beteiligten zunächst den gesamten Code verstehen müssen. Ein Beitrag kann auf verschiedenen Ebenen beginnen:

| Rolle / Einstieg | Kleine erste Aufgabe | Ergebnis |
|---|---|---|
| Playtester:in | Viewer starten, zwei Szenarien durchklicken, Bedienhindernisse notieren | kurzes Testprotokoll |
| Level-Designer:in | kleines 2D-Level mit 1–2 Zielen skizzieren | reproduzierbare Level-Idee |
| Quest-Autor:in | Ziel, Regeln und Akzeptanzkriterien formulieren | neue überprüfbare Quest |
| Dokumentations-Review | Startanleitung und Begriffe auf Verständlichkeit prüfen | konkrete Korrekturvorschläge |
| KI-Modell-Reviewer | unabhängig zuerst Architektur und Risiken bewerten | getrenntes Review mit Quellen |
| Java-/Python-Beitrag | einen kleinen Test oder Adapter ergänzen | reviewbarer Codebeitrag |
| Strategieforscher:in | Baseline und Agenten in identischen Szenarien vergleichen | reproduzierbarer Benchmark |
| Wissenschaftsreview | eine klar abgegrenzte Aussage anhand Primärquellen prüfen | Evidenznotiz, keine bloße Modellmeinung |

Jeder Beitrag sollte sein Ziel, erwarteten Aufwand, Voraussetzungen, Lizenz, Datenklasse und Abnahmekriterium angeben. Aufgaben können freiwillig übernommen oder geforkt werden. Niemand muss persönliche Daten, Konten oder private Chats teilen.

### Copy-and-paste-Review-Prompt für Menschen und KI

```text
Du prüfst einen offenen Matrixgame-Beitrag. Lies zuerst nur den verlinkten Einstieg und die konkret benannten Dateien.

1. Fasse in höchstens 5 Sätzen zusammen, was bereits implementiert ist und was nur geplant ist.
2. Markiere jede Aussage als FACT, MODEL, HYPOTHESIS oder OPEN.
3. Nenne drei konkrete Stärken und drei mögliche Fehler oder Lücken.
4. Prüfe, ob vorhandene Module wiederverwendet werden oder unnötige Duplikate entstehen.
5. Schlage genau einen kleinen, testbaren nächsten Beitrag vor.
6. Erfinde keine Testergebnisse, Quellen, Messwerte oder Fähigkeiten.
7. Nenne die Dateien, Tests und Quellen, auf denen dein Urteil beruht.
```

## 9. Stufenplan und Definition of Done

| Stufe | Ergebnis | Abnahme |
|---|---|---|
| 0 — Startbarkeit | lokale Demo öffnet sich per Startdatei | dokumentierter Start, HTTP-Status 200, Viewer und JSON geladen |
| 1 — 2D Canvas | eine vorhandene Welt wird sichtbar | Snapshot-Validierung, Rendern, Auswahl, Inspector, keine Zustandsmutation |
| 2 — Input | Mensch kann eine Unit steuern | Action Map, Rebinding, Fokus-/Konflikttests, Pause/Schritt |
| 3 — KI | Agent steuert dieselben logischen Aktionen | gleiche Beobachtung/Regeln, begrenztes Budget, deterministischer Replay |
| 4 — Mini-Editor | ein kleines Level aus typisierten Blöcken erstellen | Export/Import, Schema- und Regelvalidierung |
| 5 — Unit Fight | Beschleunigung, Kollision und Health als getrennte Größen | Impuls-/Energie-Invarianten und Gameplay-Regressionstests |
| 6 — Strategie | ein kleines RTS-Szenario mit Baselines und Agenten | reproduzierbare Seeds, vergleichbare Beobachtungen/Budgets |
| 7 — Lernmessung | Matrixgame-Go-/Lernbenchmark | domänenspezifische Metriken und kein pauschaler Intelligenzanspruch |
| 8 — 3D | dieselbe Welt mit deklarierter 3D-Geometrie rendern | Dimensions-/Einheitenprüfung und Snapshot-Äquivalenz |
| 9 — Gemeinschaft | Beiträge, Forks, Quests und Reviews teilen | Lizenz, Attribution, Moderation, Opt-in und Datenschutz |

**Go/No-Go-Regel:** Keine spätere Stufe gilt als erledigt, nur weil ein Dokument oder ein Mock-up existiert. Für Implementierungen zählen startbare Artefakte, reproduzierbare Tests, dokumentierte Grenzen und menschliche Sichtprüfung.

## 10. Verknüpfte Quests und Prioritätsregeln

- #177 und die zugehörige P0/P1-Kette bleiben Voraussetzung für Erweiterungen der bestehenden Infinity Canvas UI.
- #182 bleibt der vorhandene Eintrittspunkt für den startbaren Browser-Canvas-/Newton-Demo-Flow.
- #178 bleibt die zentrale Eingabeschnittstelle; keine parallelen Tastatur-Listener pro Spiel.
- #179 liest Hilfe und Controls aus derselben Action Registry.
- #97 und #140 bleiben die Snapshot-Brücke und BoulderDash-Ansicht.
- #207 / #277 bleiben die Physik-Grundlage; PR #278 ergänzt nur den lokalen Demo-Start.
- #208 definiert den späteren Legacy-Unit-Adapter.
- #100 bleibt Strategie-/Evolutionssimulation.
- #162 bleibt Portabilität, menschliche Zusammenarbeit und Ressourcenkordination.
- #221 bleibt der datenschutzbewusste Health-/Substance-Education-Rahmen.
- #158 / #160 / Q94 erhalten die Proposals, Reviews und reproduzierbaren Entscheidungsprotokolle.

Die bestehende Entwicklungsreihenfolge #168 → #174 → #175 → #177 und Issue #272s reproduzierbarer-Slice-Gate bleiben unverändert. Neue Quests werden an passende bestehende Komponenten gebunden; kein paralleles Großprojekt wird gestartet.

## 11. Nächster sinnvoller Arbeitsschnitt

1. PR #278 als Startbarkeits-Fix prüfen und CI abwarten; PR #277 bleibt dessen Parent.
2. Den bereits vorgesehenen Canvas-Einstieg in #182 / #177 testen, sobald die Abhängigkeiten dafür bereit sind.
3. Die zentrale Action Map #178 implementieren, bevor Units parallel eigene Tastatursteuerungen erhalten.
4. Einen einzigen 2D-Testfall auswählen: zwei runde Units in einer kleinen Arena, eine menschliche Eingabe und eine KI-Aktion, beide über dieselbe Action Map.
5. Den resultierenden WorldSnapshot im bestehenden Canvas darstellen.
6. Erst dann eine einfache Level-/Block-Editor-Quest und danach ein kleines Strategie-Szenario starten.

**North Star:** Ideen sollen leicht in prüfbare Quests, Quests in kleine Beiträge und Beiträge in wiederverwendbare, offene Spielwelten übergehen. Let's play, let's be, let's build.


### Tracked editor quest

The next editor-specific work is tracked as [Q283 — Declarative mini-game block editor and portable game packages](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/283). It follows the first Q279 playable slice and reuses #69, #97, #106, #140, #178 / #179 and LUMINI; it does not create a replacement Canvas or schema. The first target is a tiny 2D level composed of a player, two obstacles, a collectible and an exit, with validated controls, reproducible snapshot export/import and read-only Canvas inspection.
