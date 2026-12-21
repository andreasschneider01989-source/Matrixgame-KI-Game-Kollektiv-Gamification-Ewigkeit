# Prozessprotokoll 0.4.5

## Integration: Turm-Stillstand und Belagerungsforschung

- Diagnose aus dem Feature-Branch `matrixgame-frontline-siege-research-2026-12-21`:
  Ein 36-ME-Turm hat 148 Reichweite und 1,26 Schaden pro Tick auf alle
  feindlichen Units; ein normaler Soldat erreicht die Nahdistanz zu spät.
- Runtime-Adapter in `MatrixgameInfinityCanvas.java`: ein Ziel pro Turm-Salve,
  Feuerpause, `SIEGE`-Rolle, endliche Projektilreichweite und Abstandshaltung.
- Laborforschung schaltet Belagerer frei und steigert Reichweite/Geschwindigkeit/
  Schaden. Labor verarbeitet zusätzlich Erz zu Munition ohne Massenverlust.
- KI: Labor priorisieren bei Turmbarrieren, Belagerer produzieren, Türme priorisieren.
- Verifikation: 30 von 30 Canvas-Selbsttests; separater Referenzkern mit 30
  Assertions; headless Läufe mit zwei und sechs Völkern ohne Laufzeitfehler.
- Noch offen: vollständiger Doctrine-Selektor, Vorposten-/Turmlinien und
  Runtime-Abfanglaser. Diese sind im Referenzmodell beschrieben, aber nicht
  als fertige Canvas-Funktionen ausgewiesen.

## Historischer Stand 0.4.4

## Nutzerrueckmeldung
"Da scheint irgendwo noch ein Gebaeude unsterblich zu sein ... Es sollten am
besten alle Objekte zerstoerbar sein und eine bestimmte Menge an Leben besitzen
oder eine geeignetere Physik."

## Diagnose
In 0.4.3 existierten Bauauftraege als unsichtbare interne BuildOrder-Objekte
(separates Verzeichnis, keine HP, nicht angreifbar). Sie wurden erst bei
Fertigstellung zu echten Gebaeuden. Eine angegriffene Partie sah daher ein
Gebaeude, das keine Schaden nimmt - das "unsterbliche" Gebaeude.

## Fix: Progress-Modell
- placeBuildOrder erzeugt SOFORT ein Building (progress=0, HP=25 % des Endwerts,
  halbdurchsichtig gezeichnet, angreifbar ueber denselben Pfad wie fertige
  Gebaeude).
- buildOrderPass arbeitet auf buildings: Bauarbeiter (buildOrderId, Distanz<30)
  heben progress um 2.0 je Bauarbeiter; bei 100 % volle HP + Logeintrag.
- Verfall: 3000 Ticks ohne Bautaetigkeit -> 90 % der Strukturmasse zurueck ins
  Lager, 10 % an die Umwelt.
- destroyBuilding: gebundene Masse -> Umwelt (Ruinen), Bauarbeiter werden frei
  und in idle versetzt.
- BuildOrder-Klasse, buildOrders-Liste, findOrder und finishOrder vollstaendig
  entfernt; Massenbilanz enthaelt nur noch echte Objekte.
- Zielverteilung (0.4.3) greift automatisch auch gegen Baustellen, da diese
  jetzt in buildings liegen.

## Tests
- 23 Baustelle angreifbar/zerstoerbar mit exakter Massebilanz
- 24 Fortschritt -> aktives Gebaeude mit vollen HP
- 25 Massenerhaltung mit laufender Bautaetigkeit (Drift 3.4e-9)
- 26/26 bestanden; Beispiellauf 3000 Ticks exakt.

## Persistenz / Open-Source-Anbindung (Nutzerwunsch)
- Quelle + README + Protokoll abgelegt im GitHub-Repo
  andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit
  unter matrixgame-core/infinity-canvas/0.4.4/
- Kopie der Quelle + Doku im OneDrive-Archiv unter
  "Basisfragmente des Matrixgames von Andreas Schneider 14.02.2026
  Darmstadt-Eberstadt/InfinityCanvasSource/"
- Auslieferung: Desktop-Ordner 0.4.4 + Verknuepfung + Eclipse-Kopie

## Offene Punkte fuer 0.5
Verhaltensgene, thermodynamische Energie, Handel zwischen Voelkern.
