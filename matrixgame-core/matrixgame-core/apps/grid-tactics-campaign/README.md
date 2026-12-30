# Matrixgame Grid Tactics — Taktik-Kampagne v0.1

Ein eigenständiges, importierbares Eclipse-Projekt für taktische Rätsel auf Basis der Grid-Tactics-Regeln aus v0.5.

## Start in Eclipse

1. Lade und entpacke \`Matrixgame-Grid-Tactics-Campaign-v0.1-Eclipse.zip\`.
2. Öffne Eclipse und wähle **File → Import → General → Existing Projects into Workspace**.
3. Wähle den entpackten Ordner \`grid-tactics-campaign\` als Root Directory und bestätige.
4. Öffne \`src/matrixgame/gridtactics/GridTacticsCampaign.java\`.
5. Rechtsklick auf die Datei → **Run As → Java Application**.

Voraussetzung ist ein JDK **21 oder neuer**. Das Projekt verwendet nur Java und Swing, keine externen Bibliotheken. Java 22 funktioniert.

## Level der ersten Kampagne

- **GT-001 – Der direkte Schlag:** einen sofort möglichen Königstreffer erkennen.
- **GT-002 – Vorrücken und abschließen:** die Aktionsökonomie „Bewegen + Angreifen“ in einer Unit-Aktivierung nutzen.
- **GT-003 – Der freie Schusskorridor:** Blockfelder, Bewegung und diagonale Sichtlinien zusammen denken.

Alle drei Level sind feste, reproduzierbare Startstellungen. Die Referenzsuche wird vor dem Start berechnet. Rot antwortet anschließend mit der v0.5-Minimax-/Alpha-Beta-KI.

## Messung und XP

- Jede Spielerentscheidung erhält ein eigenes Zeitfenster (45–75 Sekunden, je nach Level).
- Die Uhr stoppt nicht das Spiel: Nach Ablauf kannst du weiterdenken und ziehen. Es entfällt lediglich der Zeitbonus.
- Pro gelöstem Level gibt es 100 XP, bis zu 20 XP für Übereinstimmung mit dem Referenzzug und bis zu 15 XP Zeitbonus.
- Hinweise und Fehlversuche ziehen keine XP ab.
- Die Anzeige enthält Session-XP und den lokal gespeicherten persönlichen Level-Bestwert.
- Der Button **Ergebnis als JSON speichern** oder **Bericht in Chat kopieren** erzeugt ein übertragbares Protokoll mit Zeiten, Zügen, KI-Spur und XP.

## Speicherung und Datenschutz

Highscores werden ausschließlich lokal gespeichert unter:

\`%USERPROFILE%\\.matrixgame\\grid-tactics-campaign\\scores.csv\`

Es gibt keine Telemetrie, keine Netzwerkverbindung und keinen automatischen Upload. Um die Ergebnisse in die Matrixgame-/Chat-Highscore einzubringen, exportiere den JSON-Bericht und füge ihn hier ein. Die Chat-Wertung und XP-Vergabe erfolgen anschließend nachvollziehbar im Gespräch.

## Regeln und technische Grenzen

Die Kampagne nutzt das vorhandene Zwei-Team-Regelwerk (Blau/Rot). Sie führt noch keine Abklingzeiten, Mehrteam-Runden oder zusätzlichen Bewegungsaktionen ein. Das ist Absicht: Die ersten Rätsel trainieren Angriffserkennung, Aktionsökonomie, Wegfindung und Sichtlinien unter vergleichbaren Bedingungen.

Die KI ist weiterhin die vorhandene Minimax-/Alpha-Beta-Suche mit handdefinierten Bewertungsprofilen. Der Referenzzug ist ein reproduzierbarer Engine-Vorschlag, kein mathematischer Beweis für den einzig richtigen Spielzug und keine allgemeine Messung von Intelligenz.

## Build und Tests

- \`build-campaign.bat\`: erstellt das ausführbare JAR.
- \`test-campaign.bat\`: kompiliert und prüft die drei Szenarien.
- \`test-campaign.sh\`: dieselben Checks für Linux/macOS.

Die Kampagne enthält eine versionierte Kopie der drei benötigten v0.5-Kernquellen, damit sie auch dann als Eclipse-Projekt geöffnet werden kann, wenn das große Matrixgame-Repository nicht importiert wurde.
