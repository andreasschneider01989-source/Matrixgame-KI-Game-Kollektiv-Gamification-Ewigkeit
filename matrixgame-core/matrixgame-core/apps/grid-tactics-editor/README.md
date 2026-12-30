# Matrixgame Grid Tactics AI Lab v0.4

Ein lokales, editierbares Taktikspiel mit zwei Teams, frei definierbaren Einheiten, mehreren KI-Profilen, Wiederholungsremis und einem kleinen Erhaltungs-Ledger.

## Einfachster Start

1. Lade das vollständige **Windows-ZIP-Paket** aus dem CI-Artefakt matrixgame-grid-tactics-ai-lab-v0.4 herunter.
2. Entpacke die ZIP-Datei in einen eigenen Ordner.
3. Doppelklicke auf start-game.bat oder direkt auf Matrixgame-Grid-Tactics-AI-Lab-v0.4.jar.

Voraussetzung ist Java **21 oder neuer**. Das JAR ist ausführbar und enthält alle benötigten Grid-Tactics-Klassen. Der Launcher hält die Konsole bei Startfehlern offen.

## Bedienung

- Die Menüleiste enthält **Partie**, **Blau** und **Rot**.
- Unter **Blau** und **Rot** sind Controller (Mensch/KI), Evaluierungsstrategie, maximale Suchtiefe und maximale Rechenzeit pro Zug unabhängig einstellbar.
- Die Demo startet mit genau einer Aktion pro Aktivierung. Nach der menschlichen Aktion wechselt die Farbe automatisch und die nächste KI wird angestoßen.
- Im Unit-Editor kann die Aktionsökonomie weiterhin auf **Bewegen + Angreifen** gestellt werden. Dann bleibt dieselbe Unit für die optionale zweite Teilaktion aktiv. Mit **Aktivierung beenden** wird zur nächsten Farbe übergeben.
- Bei der dritten Wiederkehr derselben vollständigen Stellung (inklusive Farbe am Zug und Teilaktionszustand) endet die Partie remis.
- Der Unit-Editor erlaubt freie Einheitentypnamen, einen frei gewählten Buchstaben/eine Ziffer sowie eine individuelle Darstellungsfarbe.
- Die individuelle Darstellungsfarbe verändert nur das Aussehen. Es gibt weiterhin zwei logische Teams (Blau/Rot); zusätzliche spielbare Teams und eine zyklische Mehrteam-Zugfolge sind noch nicht Bestandteil von v0.4.
- Grüne Felder zeigen Bewegungsziele; rot markierte Gegner können angegriffen werden. Der Inspektor zeigt HP, Schaden und Angriffsvorschau.

## KI-Labor

Der Suchagent verwendet iterative Vertiefung mit Minimax, Alpha-Beta-Pruning und Zeitlimit. Profil, Tiefe und Zeitbudget werden je Farbe separat verwendet.

Vier Evaluierungsprofile:
- **MATERIAL:** Unit-Wert, HP, Schaden, Bewegung und Reichweite.
- **KING_HUNT:** Material plus Angriffsgelegenheiten, Königbedrohungen und Verfolgungsnähe.
- **MOBILITY:** Material plus legaler Bewegungsraum.
- **BALANCED:** Kombination aus Material, Bedrohungen, Mobilität und Königssicherheit.

Der Round-Robin-Benchmark bleibt ein Experiment über kleine synthetische Startaufstellungen; er ist kein kalibriertes Stärke-Rating. Die Anzeige „Heuristik-Tendenz 0–100“ ist keine Gewinnwahrscheinlichkeit.

## Erhaltungs-Ledger

Das neue Ledger zählt pro lebende Einheit ein abstraktes Massenquantum. Bei einem K.O. wird dieses Quantum in einen Wrackbestand umgebucht. HP werden im Prototyp als dimensionslose Gesundheitsenergie behandelt; verlorene HP werden als freigesetzte Energie verbucht. Die angezeigten Bilanzreste prüfen die Buchhaltung.

Das ist ausdrücklich **kein SI-Physikmodell** und simuliert noch keine Geschwindigkeit, Impulse, kinetische Energie, Wärmeleitung oder Gravitation. Es ist eine testbare Buchungsbasis für die spätere Physik-Schicht.

## Aus dem Quellcode starten

Für Entwickler mit JDK 21 oder neuer:
- build-jar.bat erstellt das ausführbare JAR im App-Ordner.
- run.bat startet das vorhandene JAR; fehlt es, wird es zuerst gebaut.
- Die Regressionstests liegen unter test/matrixgame/gridtactics/.

## Lokalität und Datenschutz

Das Spiel läuft lokal, ohne Netzwerk, Telemetrie oder automatisches Hochladen von Partien. Fehler, Niederlagen und Pausen haben keine Strafpunkte.
