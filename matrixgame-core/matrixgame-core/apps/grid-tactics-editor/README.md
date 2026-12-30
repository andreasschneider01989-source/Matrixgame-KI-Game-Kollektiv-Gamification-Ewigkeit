# Matrixgame Grid Tactics AI Lab v0.3

Ein lokales, editierbares 2D-Taktikspiel mit Units, Aktionsökonomie, zeitbegrenztem Minimax und mehreren KI-Evaluierungsprofilen.

## Einfachster Start

1. Lade das vollständige **Windows-ZIP-Paket** aus dem CI-Artefakt `matrixgame-grid-tactics-ai-lab-v0.3` herunter.
2. Entpacke die ZIP-Datei in einen eigenen Ordner.
3. Doppelklicke auf `start-game.bat` oder direkt auf `Matrixgame-Grid-Tactics-AI-Lab-v0.3.jar`.

Voraussetzung ist eine installierte Java-Laufzeit **21 oder neuer**. Das JAR ist ausführbar und enthält alle benötigten Grid-Tactics-Klassen. Der Launcher zeigt Fehlermeldungen an und schließt das Fenster bei Fehlern nicht sofort.

## Aus dem Quellcode starten

Für Entwickler mit JDK 21 oder neuer:
- `build-jar.bat` erstellt das ausführbare JAR in diesem App-Ordner.
- `run.bat` startet das vorhandene JAR; fehlt es, wird es zuerst gebaut.
- `test.sh` führt die Grid-Tactics-Selbstchecks aus (Bash/JDK erforderlich).

## Spielen

- Team Blau und Team Rot können unabhängig auf Mensch oder KI gestellt werden.
- Die Teams wechseln sich ab. Pro Teamzug wird genau eine Unit aktiviert.
- **Eine Aktion:** die aktivierte Unit bewegt sich ODER greift an; danach wechselt das Team automatisch.
- **Bewegen + Angreifen:** eine Unit darf einmal bewegen UND einmal angreifen, in beliebiger Reihenfolge. Andere eigene Units können nicht dazwischenziehen.
- Grüne Felder zeigen legale Bewegungsziele; rot markierte Gegner können angegriffen werden.
- Der Unit-Inspektor zeigt HP, Schaden, Bewegung, Reichweite, Aktionsprofil und eine Treffer-Vorschau mit verbleibenden HP beziehungsweise K.O.
- Königverlust entscheidet die Partie.

## KI-Labor

Der Suchagent verwendet iterative Deepening mit Minimax und Alpha-Beta-Pruning. Eine vollständig abgeschlossene Tiefeniteration bleibt als sichere Entscheidung erhalten, wenn das Zeitbudget während der nächsten Iteration endet. Die Suchtiefe zählt Unit-Aktivierungen. Die KI-Suche läuft außerhalb des Swing-Event-Threads.

Vier Evaluierungsprofile:
- **MATERIAL:** Unit-Wert, HP, Schaden, Bewegung und Reichweite.
- **KING_HUNT:** Material plus Angriffsgelegenheiten, Königbedrohungen und Verfolgungsnähe.
- **MOBILITY:** Material plus legaler Bewegungsraum.
- **BALANCED:** Kombination aus Material, Bedrohungen, Mobilität und Königssicherheit.

## Round-Robin-Turnier

Der Editor kann alle vier Profile auf mehreren reproduzierbaren Start-Seeds gegeneinander antreten lassen. Jedes Profilpaar spielt mit vertauschten Teamfarben. Einstellbar sind Seeds, maximale Teilaktionen je Partie, Suchttiefe und Zeitbudget. Der Benchmark ist eine experimentelle Vergleichsstichprobe, kein kalibriertes Stärke-Rating.

Die Anzeige „Heuristik-Tendenz 0–100“ ist **keine kalibrierte Gewinnwahrscheinlichkeit**. Die Gewichte sind handdefiniert und noch nicht trainiert.

## Lokalität und Datenschutz

Das Spiel läuft lokal, ohne Netzwerk, Telemetrie oder automatisches Hochladen von Partien. Fehler, Niederlagen und Pausen haben keine Strafpunkte.
