# Matrixgame Grid Tactics AI Lab v0.5

Ein lokales, editierbares Taktikspiel mit zwei Teams, frei definierbaren Einheiten, mehreren KI-Profilen, Wiederholungsremis und einem dimensionslosen Erhaltungs-Ledger. v0.5 macht die tatsächlichen KI-Einstellungen und den realen Suchaufwand sichtbar.

## Einfachster Start

1. Lade das vollständige **Windows-ZIP-Paket** aus dem CI-Artefakt matrixgame-grid-tactics-ai-lab-v0.5 herunter.
2. Entpacke die ZIP-Datei in einen eigenen Ordner.
3. Doppelklicke auf start-game.bat oder direkt auf Matrixgame-Grid-Tactics-AI-Lab-v0.5.jar.

Voraussetzung ist Java **21 oder neuer**.

## Bedienung

- Die Menüleiste enthält **Partie**, **Blau** und **Rot**.
- Die tatsächlich für Spielzüge verwendeten Einstellungen sind jetzt direkt im Seitenpanel sichtbar: Controller, Profil, Suchtiefe und Zeitbudget getrennt für Blau und Rot.
- Dieselben Einstellungen lassen sich auch über die Menüs **Blau** und **Rot** öffnen. Es gibt keine versteckten, konkurrierenden Live-Werte mehr.
- Die gesonderten Benchmark-Felder sind ausdrücklich als **Turnier / Benchmark — separat** beschriftet. Sie verändern nicht die Suche während einer normalen Partie.
- Die Demo startet mit genau einer Aktion pro Aktivierung. Nach der menschlichen Aktion wechselt die Farbe automatisch und die nächste KI wird angestoßen.
- Im Unit-Editor kann die Aktionsökonomie weiterhin auf **Bewegen + Angreifen** gestellt werden. Dann bleibt dieselbe Unit für die optionale zweite Teilaktion aktiv. Mit **Aktivierung beenden** wird zur nächsten Farbe übergeben.
- Bei der dritten Wiederkehr derselben vollständigen Stellung (inklusive Farbe am Zug und Teilaktionszustand) endet die Partie remis.
- Der Unit-Editor erlaubt freie Einheitentypnamen, einen frei gewählten Buchstaben/eine Ziffer sowie eine individuelle Darstellungsfarbe.
- Die individuelle Darstellungsfarbe verändert nur das Aussehen. Es gibt weiterhin zwei logische Teams (Blau/Rot); zusätzliche spielbare Teams und eine zyklische Mehrteam-Zugfolge sind noch nicht Bestandteil.

## KI-Labor und Suchprotokoll

Der Suchagent verwendet iterative Vertiefung mit Minimax und Alpha-Beta-Pruning. Die maximale Tiefe ist auf 32 Teamaktivierungen angehoben. Die Suche endet, sobald entweder die gewünschte maximale Tiefe vollständig erreicht oder das Zeitbudget aufgebraucht ist.

**Wichtig:** Das Zeitbudget ist eine Obergrenze, keine Mindestwartezeit. Wenn die KI die maximale Tiefe schon nach wenigen Millisekunden vollständig untersucht hat, zieht sie früher. Künstliches Warten würde die Spielstärke nicht erhöhen.

Nach jedem KI-Zug zeigt das Suchprotokoll:
- tatsächlich abgeschlossene Tiefe im Verhältnis zum eingestellten Tiefenlimit,
- Abbruchgrund (Tiefenlimit oder Zeitbudget),
- genaue Suchzeit und eingestelltes Zeitbudget,
- Zahl der legalen Wurzelzüge,
- besuchte Knoten, Blattbewertungen und Alpha-Beta-Prunes,
- Suchdurchsatz in Knoten pro Sekunde.

Damit lässt sich prüfen, ob eine Einstellung tatsächlich greift und was die KI gerechnet hat. Tiefe zählt Teamaktivierungen, nicht einzelne Teilaktionen einer flexiblen Unit.

Vier Evaluierungsprofile:
- **MATERIAL:** Unit-Wert, HP, Schaden, Bewegung und Reichweite.
- **KING_HUNT:** Material plus Angriffsgelegenheiten, Königbedrohungen und Verfolgungsnähe.
- **MOBILITY:** Material plus legaler Bewegungsraum.
- **BALANCED:** Kombination aus Material, Bedrohungen, Mobilität und Königssicherheit.

Die Profile verwenden weiterhin handdefinierte Bewertungsgewichte. Mehr Suchzeit allein garantiert keine stärkere Spielweise; für eine echte Qualitätssteigerung sind bessere Stellungsbewertungen, Transposition Tables, taktische Sucherweiterungen und reproduzierbare Positions-Benchmarks nötig. Der 0–100-Heuristikindex ist keine Gewinnwahrscheinlichkeit.

## Erhaltungs-Ledger

Das Ledger zählt pro lebende Einheit ein abstraktes Massenquantum. Bei einem K.O. wird dieses Quantum in einen Wrackbestand umgebucht. HP werden als dimensionslose Gesundheitsenergie behandelt; verlorene HP werden als freigesetzte Energie verbucht. Die Bilanzreste prüfen die Buchhaltung.

Das ist ausdrücklich **kein SI-Physikmodell** und simuliert noch keine Geschwindigkeit, Impulse, kinetische Energie, Wärmeleitung oder Gravitation.

## Aus dem Quellcode starten

Für Entwickler mit JDK 21 oder neuer:
- build-jar.bat erstellt das ausführbare JAR im App-Ordner.
- run.bat startet das vorhandene JAR; fehlt es, wird es zuerst gebaut.
- Die Regressionstests liegen unter test/matrixgame/gridtactics/.

## Lokalität und Datenschutz

Das Spiel läuft lokal, ohne Netzwerk, Telemetrie oder automatisches Hochladen von Partien. Fehler, Niederlagen und Pausen haben keine Strafpunkte.
