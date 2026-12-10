# Matrixgame Grid Lab — Eclipse- und Windows-Quickstart

## Voraussetzungen
- JDK 11 oder neuer
- Desktopumgebung mit Swing/AWT
- Keine externen Bibliotheken und keine Maven-Konfiguration erforderlich

## Schnellstart unter Windows
1. `MatrixgameGridLab-Java11.jar` und `MatrixgameGridLab-Starten.bat` in denselben Ordner legen.
2. `MatrixgameGridLab-Starten.bat` doppelklicken.
3. Alternativ: `java -jar MatrixgameGridLab-Java11.jar`.

## Start in Eclipse
1. **File → New → Java Project** wählen.
2. JDK 11 oder neuer als JRE auswählen.
3. `MatrixgameGridLab.java` in den Projektordner `src` kopieren.
4. Rechtsklick auf die Datei → **Run As → Java Application**.

## Bedienung
- **Editor:** Werkzeug oben auswählen, anschließend eine Zelle anklicken: Wand, Erde, Leer, Fels, Kristall, Spieler oder Ausgang.
- **Spielen:** in den Spielmodus wechseln.
- **Pfeile/WASD:** bewegen.
- **SPACE:** einen Zug warten; die Physik läuft weiter.
- **E:** Editor/Spiel wechseln.
- **R:** Standardlevel zurücksetzen.
- **P:** Agent starten/pausieren.
- **ESC:** Agent stoppen.
- **Mausrad:** Zoom.
- **Rechte Maustaste halten und ziehen:** Kamera verschieben.
- **Ziel − / Ziel +:** benötigte Kristallzahl einstellen.
- **Speichern/Laden:** Textformat `.mgrid`.

## Agent
`Agent: Schritt` führt genau einen Agentenzug aus. `Agent: Auto` startet die automatische Folge. Der deterministische BFS-Agent sucht den nächstgelegenen erreichbaren Kristall und anschließend den Ausgang. Wände, Felsen und Zellen direkt unter Felsen werden als Hindernisse bzw. Gefahren behandelt. Das ist eine erklärbare Pfadfindungs-Baseline, kein trainiertes neuronales Netz.

## Tests
Im Repository-Root:

```bash
javac --release 11 -encoding UTF-8 -Xlint:all -Werror examples/java/MatrixgameGridLab.java
java -Djava.awt.headless=true -cp examples/java MatrixgameGridLab --self-test
```

Erwartete Schlusszeile: `MatrixgameGridLab self-test: 22/22 passed.`

Die Leveldatei speichert den Level-Startzustand, nicht den aktuellen Laufstand. Gültige Grid-Größen: 5×5 bis 80×60; es muss genau einen Spieler und einen Ausgang geben.
