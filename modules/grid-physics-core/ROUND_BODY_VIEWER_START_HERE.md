# Round-body Viewer — Startanleitung

**Status:** lokaler, schreibgeschützter Demo-Viewer  
**Gilt für:** Grid Physics Core v0.2 / Round-body Collision Demo  
**Benötigt:** Node.js 22 oder neuer

## Warum der Doppelklick auf das JAR kein Canvas geöffnet hat

Das JAR `RoundBodyCollisionDemo` ist ein **Kommandozeilenprogramm**. Es berechnet einen deterministischen Modelllauf und schreibt eine JSON-Datei. Es öffnet weder ein Fenster noch startet es einen Webserver oder den Browser.

Die separate HTML-Ansicht liest die JSON-Datei mit `fetch()`. Browser blockieren solche Lesezugriffe häufig, wenn eine HTML-Datei direkt über `file://` geöffnet wird. Deshalb muss die Seite über HTTP von einem lokalen Server geladen werden.

## Windows: Ein-Klick-Start

1. Den Repository-Ordner bzw. das Demo-Paket entpacken.
2. In `modules/grid-physics-core` die Datei **`START_ROUND_COLLISION_VIEWER_WINDOWS.bat`** doppelklicken.
3. Der lokale Server bindet ausschließlich an `127.0.0.1` und verwendet einen freien zufälligen Port.
4. Der Standardbrowser öffnet automatisch den Viewer. Dort lassen sich 2D-Kreisscheiben / 3D-Kugeln sowie Zustand vor / nach dem Stoß umschalten.
5. Das Konsolenfenster geöffnet lassen. Zum Beenden `Strg+C` drücken oder das Fenster schließen.

Falls sich kein Browser automatisch öffnet, zeigt das Konsolenfenster die lokale Adresse zum manuellen Öffnen.

## Was der Viewer tut — und was nicht

- Er zeigt den bereits berechneten, versionierten JSON-Snapshot.
- Der Viewer ist read-only: Er verändert weder die Physik noch das JSON.
- Die 3D-Kugeln werden isometrisch auf einer 2D-HTML-Canvas-Fläche dargestellt; es ist noch kein WebGL-Renderer.
- Der Viewer ist **noch nicht** in den bestehenden Infinity Canvas integriert.
- Tastatursteuerung, Live-Beschleunigung und KI-Agenten gehören zu den folgenden Integrationsquests; diese Startanleitung implementiert sie noch nicht.

## Technische Sicherheitsgrenzen

- Der Server lauscht nur auf `127.0.0.1`, nicht auf der LAN-Adresse oder dem öffentlichen Internet.
- Er liefert ausschließlich die fest definierten Dateien `/round-collision-viewer/` und `/round-collision-demo.json` aus.
- Es gibt keine Schreib-Endpunkte, keine Dateiauswahl über URL-Pfade und keine externen Netzwerkaufrufe.
- Node.js wird lokal ausgeführt; es werden keine Pakete installiert und keine Daten hochgeladen.

## Alternativer manueller Start

Im Verzeichnis `modules/grid-physics-core`:

```powershell
node scripts/start-round-collision-viewer.mjs
```

Der Java-Snapshot-Generator bleibt getrennt. Das hält Simulation, Datenexport und Darstellung sauber voneinander getrennt.
