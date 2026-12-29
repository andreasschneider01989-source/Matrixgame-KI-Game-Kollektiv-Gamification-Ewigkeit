# Matrixgame Infinity Canvas 0.5.0

## Was ist neu?

0.5.0 baut auf dem RTS-/Evolutions-Canvas 0.4.9 auf. Die bisherige Version bleibt unverändert erhalten.

- **WASD:** direkte Steuerung der ersten ausgewählten eigenen Einheit.
- **Pfeiltasten:** Kamera nach links/rechts/oben/unten verschieben.
- **Mausrad:** Zoom um die aktuelle Mausposition.
- **Mittlere Maustaste ziehen** oder **Leertaste halten + linke Maustaste ziehen:** Kamera verschieben.
- **Linksklick:** Einheit/Gebäude auswählen.
- **Linke Maustaste ziehen:** Rechteckauswahl; mit Shift wird die bestehende Auswahl ergänzt.
- **Rechtsklick:** ausgewählte Einheiten bewegen oder ein feindliches Ziel angreifen; im Baumodus wird das Gebäude platziert.
- **F:** Kamera auf die erste ausgewählte Einheit zentrieren.
- **T:** Kamera-Follow ein/aus.
- **P:** Pause; **+/-:** Simulationsgeschwindigkeit.
- **1–4:** Farm, Kaserne, Labor, Turm als Bauauftrag wählen; **Esc:** Baumodus abbrechen.

Direkte Steuerung ist absichtlich auf die erste ausgewählte eigene Einheit begrenzt. Gruppen bleiben per Rechteckauswahl und Rechtsklick als RTS-Einheiten steuerbar.

## Start

Voraussetzung: JDK 21 (keine externen Bibliotheken).

Windows:

~~~bat
Run.bat
~~~

Das Programm öffnet die Szenarioauswahl. Wähle eine spielbare Fraktion und klicke anschließend ins Canvas, falls du den Tastaturfokus erneut aktivieren musst.

Konsolentest:

~~~bat
mkdir build
javac --release 21 -encoding UTF-8 -d build MatrixgameInfinityCanvas.java ResearchWorkspace.java
java -cp build ordner1.MatrixgameInfinityCanvas --selftest
~~~

Forschungsansicht direkt:

~~~bat
RunResearchCanvas.bat
~~~

## Bewegungsmodell

WASD setzt einen normierten Richtungsvektor für die ausgewählte Einheit. Dieser Vektor wird in die bereits vorhandene Bewegungskette eingespeist:

`Eingabe → gewünschte Geschwindigkeit → Beschleunigung → Dämpfung → Position → Energiekosten`

Es gibt keinen Teleport. Die Simulationsphysik, Geschwindigkeitsbegrenzung und Energiekosten bleiben aktiv. Bei diagonaler Eingabe wird der Richtungsvektor normalisiert, damit diagonale Bewegung nicht schneller ist als horizontale oder vertikale Bewegung.

## Abgrenzungen

- Das ist weiterhin eine zweidimensionale RTS-/Ressourcen-Simulation, keine vollständige Boulder-Dash- oder Go-Engine.
- Die neue Steuerung ist ein Prototyp; die GitHub-Actions-Prüfung und das visuelle Ausprobieren im lokalen Windows/Eclipse-Setup gehören zum Review.
- Es gibt keine automatische Online-Verbindung, keine Cloud-Speicherung und keine Erfassung persönlicher Eingaben.
- Die vorhandenen 0.4.9-Funktionen und Forschungsansichten bleiben als separate Version erhalten.

## Nächste Quests

1. **Tactical Action Layer:** MOVE, ATTACK, INTERACT, COLLECT, BUILD und WAIT als explizite, begrenzte Aktionen mit Legalitätsprüfung.
2. **Spatial Index:** räumlicher Hash/Uniform Grid für schnelle Auswahl, Nachbarschaftsabfragen und Objektinspektion.
3. **Grid/RTS Bridge:** Boulder-Dash-Raster und kontinuierliches RTS-Feld über gemeinsame Entity-IDs und getrennte Bewegungsregeln verbinden.
4. **Replay & Visualization:** reproduzierbare Eingabeereignisse, Replay, Diagramme und Simulationsergebnis-Overlays.
5. **Quest Feedback:** kleine optionale Lernziele, sichtbare Erfolgskriterien und nicht-bestrafende XP für Tests, Transfer und bestätigte Verbesserungen.

Siehe [RESEARCH_CONTEXT.md](RESEARCH_CONTEXT.md) und [CONTROL_SCHEME.md](CONTROL_SCHEME.md).
