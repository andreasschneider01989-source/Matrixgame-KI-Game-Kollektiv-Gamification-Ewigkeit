# Infinity Canvas 0.5.0 — Eingabe- und Interaktionsvertrag

## Koordinatenräume

- **World:** kontinuierliche 2D-Spielwelt mit Positionen und Geschwindigkeiten der RTS-Units.
- **Screen:** Pixelkoordinaten der Canvas-Komponente.
- **Camera:** Mittelpunkt (camX, camY) und Skalierung (scale).
- Transformationen bleiben zentral in `sx/sy/wx/wy`; Maus-Zoom hält den Weltpunkt unter dem Cursor fest.

## Eingaben

| Input | Verhalten | Scope |
|---|---|---|
| WASD halten | direkte Richtungssteuerung | erste ausgewählte eigene Unit |
| Pfeiltasten | Kamera schrittweise verschieben | Viewport |
| Mausrad | cursorzentrierter Zoom | Viewport |
| Mittlere Maustaste ziehen | freies Panning | Viewport |
| Space + Linksklick ziehen | freies Panning | Viewport |
| Linksklick | Objekt auswählen | Unit/Gebäude |
| Linksklick ziehen | Rechteckauswahl | Units |
| Shift + Klick/ziehen | bestehende Auswahl ergänzen | Units |
| Rechtsklick | Zielbewegung oder Angriff | ausgewählte eigene Units |
| Rechtsklick im Baumodus | Gebäude platzieren | Spielwelt |
| F / T | zentrieren / Follow umschalten | Viewport |
| 1–4 / Esc | Gebäude-Baumodus / Abbruch | Spieleraktionen |

## Steuerungspriorität

1. Wird WASD gedrückt, erhält die erste ausgewählte eigene Unit einen normalisierten manuellen Richtungsvektor.
2. Der manuelle Richtungsvektor ersetzt für die Dauer der Eingabe das AI-/Waypoint-Ziel als gewünschte Geschwindigkeit.
3. Die bestehende Beschleunigung, Dämpfung, Begrenzung, Energiekosten und Weltgrenzen bleiben aktiv.
4. Wird keine Richtungstaste mehr gehalten oder verliert das Canvas den Fokus, wird die manuelle Eingabe sofort freigegeben.
5. Ohne manuelle Eingabe laufen die bisherigen AI-, Ernte-, Bau- und Kampfregeln weiter.

## Prüfkriterien

- Gerade Bewegung erhöht die passende Weltkoordinate.
- Diagonale Eingabe wird auf Einheitslänge normalisiert.
- Nullinput gibt die manuelle Steuerung frei.
- Nicht-endliche Eingabewerte werden abgewiesen.
- Kamera-Panning und cursorzentrierter Zoom verändern nicht die Weltkoordinaten der Objekte.
- Rechteckauswahl und additive Auswahl ändern nur den Auswahlzustand, nicht den Simulationszustand.

## Ausbaufähige, noch nicht implementierte Punkte

- Multi-Unit-Formation als kontrollierte Gruppe statt mehrere Units identisch per WASD zu bewegen.
- Action Space mit erlaubten Aktionen je Unit-Typ und Umgebungszustand.
- Spatial Hash für Objektabfragen.
- Achsenprojektion/Plot-Overlay für Simulationsergebnisse.
- Replay-Datei mit Seed, Eingaben, Engine-Version und Messwerten.
