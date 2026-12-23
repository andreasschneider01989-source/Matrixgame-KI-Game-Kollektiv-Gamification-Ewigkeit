# Matrixgame Infinity Canvas 0.4.9

## Research handoff

For future contributors and AI agents, start with [RESEARCH_CONTEXT.md](RESEARCH_CONTEXT.md); its structured counterpart is [RESEARCH_CONTEXT.json](RESEARCH_CONTEXT.json). The cross-project loop is documented in [PRODUCTION_LOOP.md](../../PRODUCTION_LOOP.md), and the source-linking method in [RESEARCH_LINKING.md](../../RESEARCH_LINKING.md).

## Start

- **Forschungsansicht direkt:** `RunResearchCanvas.bat`; sie kompiliert beide Klassen und öffnet direkt das Forschungsfenster.
- **Spiel starten:** `Run.bat`; es öffnet die Szenarioauswahl. Danach im Spielfenster **Forschungsansicht** wählen.
- **Eclipse:** Beide `.java`-Dateien in dasselbe Package `ordner1` unter `src` legen. Rechtsklick auf `ResearchWorkspace.java` → **Run As → Java Application** öffnet sofort das Forschungsfenster. `MatrixgameInfinityCanvas.java` startet die Szenarioauswahl.
- Die Konsolenausgabe nennt beim Start den gewählten Programmweg. Benötigt wird nur JDK 8 oder neuer; es gibt keine externen Bibliotheken.

## Verbindung zum Matrix Core und zur Produktionsloop

Die Startkarte enthält den vorhandenen Matrix-Core-Zyklus `Observation → decide → Action → Resource update → Feedback → learn`, N-Max-Max, Arena-Befunde, den Quellen-Linkgraphen, den Quest-Planner und die neue sanfte Routineansicht. Die Physikkarten trennen Flussgeometrie, Zählidentitäten und offene Hypothesen. Persönliche Arbeit-, Geld- und Habitat-Szenarien bleiben ein geplanter, noch nicht implementierter lokaler Ausbau.

## Sanfte Routinen

Die Routine-App unter `matrixgame-core/src/matrixgame/planning/GentleRoutineApp.java` ist separat startbar. Sie enthält freiwillige Beispiele, ein sichtbares Fertig-Kriterium, optionale Prognose und Zeitbox sowie stille Pause und Skip ohne Strafscore. Sie hat keine Streaks, Töne, Pop-ups, Push-Mitteilungen oder automatischen Nachrichten. Routine-Text bleibt lokal und wird nicht in die Canvas hochgeladen.

## Quest Planner und Prozessmodelle

Der Planner im Matrix Core zerlegt eine User Story in kausale Input/Operation/Output-Schritte. Jeder Schritt hat
einen Zeitaufwand und mindestens einen Akzeptanztest. Die Story trägt eine Zeitbox, eine explizite
Fertigstellungswahrscheinlichkeit, datierte Prognose-Updates und später das gemessene Ergebnis. V-Modell,
Wasserfall und iterative Arbeit sind als Prozessprofile vergleichbar. Die Rangfolge erwartet Wertpunkte je
geschätzter Aufwandstunde und zeigt ihre Rechnung offen.

Code, Testvertrag, JSON-Schema und synthetisches Beispiel stehen in
[`matrixgame-core/docs/PROJECT_PLANNER.md`](../../matrixgame-core/docs/PROJECT_PLANNER.md),
[`matrixgame-core/schemas/project-quest.schema.json`](../../matrixgame-core/schemas/project-quest.schema.json)
und [`matrixgame-core/examples/project-quest.synthetic.json`](../../matrixgame-core/examples/project-quest.synthetic.json).
Der Planner nutzt Java 21; die eigenständige Canvas-Ansicht bleibt frei von externen Bibliotheken.

Die Vorlesungsfolien werden als Engineering-Leitplanke abgebildet: messbare Anforderungen, Arbeitspakete, Risiken, Abhängigkeiten, Akzeptanztests, Monitoring und CI. Die Datei selbst wird aus Urheberrechtsgründen nicht ins Repository kopiert; die Forschungsnotiz nennt nur relevante Themen und Folienseiten.

## Research Canvas: Formeln, Hypothesen und prüfbare Prognosen

Im Spiel-Fenster öffnet **Forschungsansicht** einen separaten, frei zoombaren Forschungsgraphen. Die ursprüngliche Simulationsansicht und ihre Physik bleiben davon getrennt.

- Startgraph: Arons vier Projekt-Layer, die im Projekt dokumentierte Core-Abhängigkeit, ein Newtonsches Zweikörper-Baseline-Modell und eine separat markierte offene Elektronenmassen-Hypothese.
- Neue Nodes erfassen Titel, Aussage-Status, Beleglage, Annahmen, Gleichung, Einheit, Quelle und optionalen Software-Implementierungsstand.
- Claim-Status (`FACT`, `MODEL`, `HYPOTHESIS`, `OPEN`), Evidenz (`E0` bis `E4`) und Implementierung (`PLANNED` bis `VERIFIED`) sind getrennt. `FACT` erfordert eine Quellenangabe; `E4` für Aron ist ausdrücklich auf Formalisierung innerhalb der definierten Aussagen begrenzt.
- Eine Prognose erfordert ein binäres, später prüfbares Ziel, Wahrscheinlichkeit zwischen 0 und 1, ISO-Prüfdatum, Prognosebasis, Modellreferenz und Methode/Annahmen. Ein Seed kann ergänzt werden.
- Der Newtonsche Punktmassen-Feldlauf sampelt Masse und Abstand unabhängig und uniform innerhalb eingegebener Prozentbereiche, mit festem Seed. Er zeigt Histogramm und 5–95-%-Band der berechneten Beschleunigung. Die Datenquelle der Basiseingaben wird mitprotokolliert. Das ist keine Bahnsimulation und kein empirischer Unsicherheitsbereich.
- Die feste Baseline-Gleichung hat einen Dimensionscheck auf `m/s²`. Freitext-Gleichungen neu angelegter Nodes werden in dieser Version noch nicht geparst oder automatisch physikalisch validiert.
- Prognosen werden manuell eingetragen und anfangs ausdrücklich **unkalibriert** geführt. Nach Eintragen eines Ergebnisses wird der Brier-Score berechnet. Ein Score aus wenigen Fällen wird nicht als Kalibrierungsnachweis dargestellt.
- JSONL-Export enthält Forschungsnodes, Beziehungen, Prognosen und Outcomes. Es findet kein automatischer Upload statt.
- Persönliche Quest-Daten gehören in `matrixgame-core/private-plans/`, das lokal ignoriert wird; öffentliche Beispieldaten müssen synthetisch bleiben.

Manueller Direktstart der Forschungsansicht (JDK 8 oder neuer):

```bash
mkdir -p build
javac -encoding UTF-8 -d build MatrixgameInfinityCanvas.java ResearchWorkspace.java
java -cp build ordner1.ResearchWorkspace
```

Die Eingabe einer Hypothese oder einer Wahrscheinlichkeit bestätigt keine Physik. Die sechstel Elektronenmasse bleibt ein unbewerteter Vorschlag, bis eine genaue Definition, unabhängige Quellen und quantitative Vorhersagen vorliegen.

Der Monte-Carlo-Lauf optimiert keine Parameter und leitet keine Wahrscheinlichkeit für die Wahrheit einer Hypothese ab. Er zeigt die Verteilung der Modelloutputs unter den eingetragenen uniformen Eingabebereichen.

## Ererbte Änderungen aus 0.4.4: Baustellen sind angreifbar

Der Fehler aus 0.4.3: Baustellen waren keine echten Gebaeude, sondern unsichtbare
interne Auftraege - unangreifbar, solange sie nicht fertiggestellt waren. Ein
Gebaeude in Bau wirkte daher unsterblich.

- **Baustellen sind jetzt echte Gebaeude:** Sie erscheinen sofort auf der Karte
  (halbdurchsichtig), besitzen Strukturmasse, HP (25 % des Endwerts) und
  Fortschritt - und sind damit angreifbar und zerstoerbar wie alles andere.
- **Zerstoerung einer Baustelle:** Die gebundene Masse geht als Ruinenmasse an
  die Umwelt zurueck (Massenerhaltung bleibt exakt).
- **Baufortschritt:** Bauarbeiter heben den Fortschritt (2 % pro Bauarbeiter pro
  Tick); bei 100 % wird das Gebaeude aktiv und erhaelt volle HP. Verwaiste
  Baustellen verfallen nach 3000 Ticks ohne Bautaetigkeit (90 % der Masse
  zurueck ins Lager, 10 % Verwesung in die Umwelt).
- **Physikalische Konsistenz:** Jede Zerstoerung, jeder Abbruch und jeder Bau
  bucht Masse exakt um; der Inspektor zeigt den Fortschritt unvollstaendiger
  Gebaeude an.

Alles weitere (Turm, Zielverteilung, Vernichtungs-Bewertung, Diplomatie,
messbare Kampfkraft und Einkommen) aus 0.4.2/0.4.3 bleibt unveraendert.

## Verifikation

- 39 von 39 Selbsttests (inklusive Forschungs-, Monte-Carlo-, Forecast- und Questkartenprüfungen), darunter: 23 (Baustelle angreifbar/zerstoerbar,
  Masse erhalten), 24 (Baufortschritt fuehrt zu aktivem Gebaeude), 25
  (Massenerhaltung mit laufender Bautaetigkeit, Drift 3.4e-9).
- Beispiellauf Seed 42042, 3000 Ticks: Gesamtmasse exakt (54454.230),
  Masse-Drift < 4.4e-8, Gebaeudezerstoerungen im Ereignisprotokoll.
- JSONL validiert (Python-Parser, 0 Fehler).

## Fuer Entwickler

Die komplette Single-File-Quelle liegt in SourcePatch-0.4.4.zip
(`ordner1/MatrixgameInfinityCanvas.java`, Java, keine externen Bibliotheken)
und wurde zusaetzlich im GitHub-Repository
`andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`
unter `matrixgame-core/infinity-canvas/0.4.4/` abgelegt.
