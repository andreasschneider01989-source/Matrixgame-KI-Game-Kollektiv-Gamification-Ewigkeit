# Matrixgame Infinity Canvas 0.4.4

## Start

- Doppelklick auf die Desktop-Verknuepfung "Matrixgame Infinity Canvas", oder
- `Run.bat` in diesem Ordner, oder
- `java -jar MatrixgameInfinityCanvas.jar`

## Neu in 0.4.4 (gegenueber 0.4.3): nichts ist unsterblich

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

- 26 von 26 Selbsttests bestanden, neu: 23 (Baustelle angreifbar/zerstoerbar,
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
