# MatrixGameDemo V2

Verbesserte Runde auf Basis von `../MatrixGameDemo.java` (Stand 21.12.2026).
Das Original bleibt unverändert. Einzeldatei-Prinzip wie gehabt: in Eclipse
kopieren und ausführen, oder direkt mit javac kompilieren.

## Behobene Fehler des Originals (16 Compiler-Fehler)

- Mehrdeutiger `Timer` (java.util vs. javax.swing) → `javax.swing.Timer`
- `levelUp()` war `private` → paket-sichtbar
- `moveTo(Unit, double)` mit falschem Typ → `moveTo(Vector3D, double, double)`
- `private`-Felder von `GamePanel`, auf die `ControlPanel`/`InfoPanel` zugreifen
  → paket-sichtbar

## Gameplay-Korrektur

Im Original verschmolzen Kollisionen Einheiten bereits bei `radius1+radius2`
(z. B. 12), während die Angriffsreichweite nur 1,5–3 betrug. Einheiten konnten
also praktisch nie angreifen. V2:

- Elastische Kollisionen mit Impuls und Masse (Restitution 0,8) statt Verschmelzen
- Reichweiten an Kontaktdistanzen angepasst: Warrior 13, King 17, Scout 25

## Neue Features

- 3D-Oblique-Projektion mit sichtbarer Z-Achse; Zoom zentriert am Mauszeiger
- Geschwindigkeitsvektoren (vx,vy,vz) per Taste `V` ein-/ausblenden
- Tempo-Steuerung (`+`/`-`, Buttons), Einzelschritt (`.`), Reset (`R`)
- Team-Kills, Ereignis-Log (Level-ups, Gefallene), Tote werden entfernt
- Position inkl. Masse und Bewusstsein in der Auswahl-Anzeige

## Start

```bat
start.bat               :: kompilieren und Fenster öffnen
```

oder manuell:

```bash
javac -encoding UTF-8 -d out MatrixGameDemo.java SimTest.java
java -cp out MatrixGameDemo
```

## Tests (headless, ohne Fenster)

```bash
java -Djava.awt.headless=true -cp out SimTest
```

Prüft: Tick-/Zeitlogik, endliche Physik-Werte (x,y,z,vx,vy,vz,Masse),
Projektions-Roundtrip, Kampf mit Todesfall, Kill-Zählung, Event-Log, Tote-Entfernung.

## Steuerung

| Eingabe | Wirkung |
|---|---|
| LMB / Drag | Auswählen / Mehrfachauswahl |
| RMB | Bewegen oder Angreifen |
| RMB-Drag | Kamera schieben |
| Mausrad | Zoom am Cursor |
| A / ESC / DEL | Alle / Aufheben / Löschen |
| LEER | Kamera zurück |
| P | Pause |
| S | Statistiken (Konsole) |
| V | Geschwindigkeitsvektoren |
| + / - | Tempo |
| . | Einzelschritt (im Pause) |
| R | Reset |
