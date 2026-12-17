# Matrixgame Grid Lab — Eclipse- und Windows-Quickstart

## Voraussetzungen
- JDK 11 oder neuer
- Desktopumgebung mit Swing/AWT
- Keine externen Bibliotheken und keine Maven-Konfiguration erforderlich

## Schnellstart unter Windows
1. MatrixgameGridLab-Java11.jar und MatrixgameGridLab-Starten.bat in denselben Ordner legen.
2. MatrixgameGridLab-Starten.bat doppelklicken.
3. Alternativ: java -jar MatrixgameGridLab-Java11.jar.

## Start in Eclipse
1. File → New → Java Project wählen.
2. JDK 11 oder neuer als JRE auswählen.
3. MatrixgameGridLab.java in den Projektordner src kopieren.
4. Rechtsklick auf die Datei → Run As → Java Application.

## Editor
- Werkzeug oben auswählen; Zellen anklicken.
- Linksklick halten und ziehen: mehrere Zellen mit demselben Werkzeug bemalen.
- Strg+Z: Undo; Strg+Y: Redo.
- Undo/Redo-Buttons und Bearbeiten-Menü sind ebenfalls verfügbar.
- Rechtsklick halten und ziehen: Kamera verschieben.
- Mausrad: Zoom.

## Spiel und Agent
- Editor / Spielen wechseln.
- Pfeile oder WASD: bewegen.
- SPACE: warten; Felsen aktualisieren sich weiter.
- P: BFS-Agent starten/pausieren.
- Agent: Schritt führt einen Zug aus.
- R: Standardlevel zurücksetzen.
- Ziel − / Ziel +: Kristallziel einstellen.
- Level als .mgrid speichern/laden.

## Tests
Im Repository-Root:
```bash
javac --release 11 -encoding UTF-8 -Xlint:all -Werror examples/java/MatrixgameGridLab.java
java -Djava.awt.headless=true -cp examples/java MatrixgameGridLab --self-test
```
Erwartete Schlusszeile: MatrixgameGridLab self-test: 26/26 passed.

Der BFS-Agent ist eine transparente Pfadfindungs-Baseline, kein trainiertes neuronales Netz. Die Leveldatei speichert den Level-Startzustand, nicht den aktuellen Laufstand.
