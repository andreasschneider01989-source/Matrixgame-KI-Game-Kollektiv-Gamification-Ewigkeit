# Matrixgame Grid Tactics — Taktik-Kampagne v0.2

Eine eigenständige Eclipse-Kampagne mit sechs zunehmend anspruchsvollen Rätseln. v0.2 baut auf den Regeln und der KI-Suche aus Grid Tactics v0.5 auf und ergänzt explizite, maschinell geprüfte Taktikziele.

## Start in Eclipse

1. Lade und entpacke **Matrixgame-Grid-Tactics-Campaign-v0.2-Eclipse.zip**.
2. Öffne Eclipse: **File → Import → General → Existing Projects into Workspace**.
3. Wähle den entpackten Ordner **grid-tactics-campaign** als Root Directory.
4. Öffne **src/matrixgame/gridtactics/GridTacticsCampaign.java**.
5. Rechtsklick → **Run As → Java Application**.

Voraussetzung ist JDK **21 oder neuer**. Es werden nur Java und Swing verwendet, keine externen Bibliotheken. Java 22 ist geeignet.

## Die sechs Level

| Level | Rätsel | Grundprinzip |
|---|---|---|
| GT-001 | Der direkte Schlag | Sofortigen Gewinnzug erkennen |
| GT-002 | Vorrücken und abschließen | Bewegung + Angriff in derselben Unit-Aktivierung |
| GT-003 | Der freie Schusskorridor | Wegfindung, Hindernisse und Sichtlinie |
| GT-004 | Die Gabel über den Umweg | Mit einer Bewegung zwei Gegner bedrohen |
| GT-005 | Der sichere Rückzug | König aus allen aktuellen Angriffsbereichen bewegen |
| GT-006 | Zwei Treffer, ein Ziel | Zwei verschiedene Units auf dasselbe Ziel koordinieren |

Die Szenarien sind feste, reproduzierbare Startstellungen. Die rote KI reagiert mit der v0.5-Minimax-/Alpha-Beta-Suche. Für GT-004 und GT-005 wird das taktische Ziel direkt nach dem Spielerzug überprüft; bei GT-001 bis GT-003 und GT-006 ist der Königssieg weiterhin das Abschlusskriterium. GT-002/003 erhalten zusätzlich einen objektiven Bonus für eine echte Move-then-Attack-Aktivierung.

## Zeitmessung und Bewertung

- Jede Entscheidung hat ein weiches Zeitfenster von 45 bis 80 Sekunden.
- Nach Ablauf bleibt Weiterspielen möglich. Es gibt keinen Zeitdruck-Abbruch und keine Strafpunkte.
- Eine gelöste Aufgabe gibt 100 XP Basis.
- Ein erfülltes Level-spezifisches Taktikziel gibt zusätzlich 20 XP.
- Bis zu 15 XP Zeitbonus sind möglich.
- Hinweise und Fehlversuche kosten keine XP.
- Die Anzeige trennt Session-XP und Best-of-Level-XP.
- Der Exportbericht enthält Aktionszeiten, Zugfolge, Referenz-Erstzug-Match, Blue-Aktionszahl und die gemessenen Taktikziele.

referenceOpeningActionMatch ist nur ein Vergleich des ersten Spielerzugs mit einem KI-Vorschlag. Er ist weder ein Beweis für einen einzig richtigen Zug noch eine Messung von allgemeiner Intelligenz. Die v0.2-Boni hängen stattdessen an überprüfbaren taktischen Bedingungen.

## Speicherung und Datenschutz

Persönliche Bestwerte werden lokal gespeichert unter:

%USERPROFILE%\.matrixgame\grid-tactics-campaign-v0.2\scores.csv

Es gibt keine Telemetrie, keine Netzwerkverbindung und keinen automatischen Upload. Über **Ergebnis als JSON speichern** oder **Bericht in Chat kopieren** kannst du Resultate hierher übertragen. Die kollektive Chat-Wertung erfolgt erst nach dem Import des Berichts.

## Regeln und technische Grenzen

Die Kampagne nutzt weiterhin zwei Teams (Blau/Rot), die vorhandene Aktionsökonomie und die bestehende Bewegungs-/Angriffslogik. Mehrteam-Runden, Cooldowns und mehrere frei wählbare Aktionen pro Zeitschritt sind nicht Teil von v0.2. Sie bleiben getrennte spätere Regelvarianten.

Die KI ist weiterhin iterative Minimax-Suche mit Alpha-Beta-Pruning und handdefinierten Bewertungsprofilen. Diese Kampagne testet taktische Grundprinzipien, nicht die Stärke der KI gegen moderne Schach- oder Strategiespielsysteme.

## Build und Tests

- build-campaign.bat: baut das ausführbare JAR.
- test-campaign.bat: prüft alle sechs taktischen Ziele.
- test-campaign.sh: dieselben Engine-Checks für Linux/macOS.

Die App enthält gepinnte v0.5-Kernquellen als lokale Kopie. Daher kann das Eclipse-Projekt eigenständig importiert werden, ohne das große Matrixgame-Repository als Ganzes zu importieren.
