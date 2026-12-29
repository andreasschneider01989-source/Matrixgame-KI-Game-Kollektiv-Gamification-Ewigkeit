# Matrixgame Grid Tactics AI Lab v0.2

Ein lokaler, editierbarer 2D-Taktik-Prototyp mit Unit-Aktionsprofilen, Teamzug-Editor und mehreren Minimax-Bewertungsstrategien.

## Start

Voraussetzung ist ein JDK 21 oder neuer. Im Matrix-Core-Projekt:

```powershell
javac --release 21 -encoding UTF-8 -d out src/matrixgame/strategy/GameDefinition.java src/matrixgame/gridtactics/GridTacticsGame.java src/matrixgame/gridtactics/GridTacticsSearch.java src/matrixgame/gridtactics/GridTacticsTournament.java src/matrixgame/gridtactics/GridTacticsEditor.java
java -cp out matrixgame.gridtactics.GridTacticsEditor
```

Der Editor arbeitet lokal, ohne Netzwerkzugriff oder Telemetrie.

## Spielen

- Team Blau und Team Rot können unabhängig auf Mensch oder KI gestellt werden.
- Die Teams wechseln sich ab. Pro Teamzug wird genau eine Unit aktiviert.
- Jede Unit besitzt ein Aktionsprofil:
  - **Eine Aktion:** die aktivierte Unit bewegt sich ODER greift an; danach wechselt das Team automatisch.
  - **Bewegen + Angreifen:** die aktivierte Unit darf einmal bewegen UND einmal angreifen, in beliebiger Reihenfolge. Danach wechselt das Team automatisch.
  - Bei flexiblen Units kann die zweite Aktion auch ausdrücklich aufgegeben werden. Andere eigene Units dürfen in diesem Zug nicht zwischendurch handeln.
- Die Demo enthält flexible Fernkämpfer und Späher als Beispiele.
- Grüne Felder zeigen legale Bewegungsziele der ausgewählten Unit.
- Rot markierte gegnerische Units können von der ausgewählten Unit angegriffen werden.
- Beim Auswählen einer Unit zeigt der Editor HP, Schaden, Bewegung, Reichweite, Aktionsprofil und bereits verbrauchte Aktionen.
- Königverlust entscheidet die Partie.

## KI-Labor

Der Suchagent verwendet iterative Deepening mit Minimax und Alpha-Beta-Pruning. Eine vollständig abgeschlossene Tiefeniteration bleibt als sichere Entscheidung erhalten, wenn das Zeitbudget während der nächsten Iteration endet. Das Zeitlimit wird pro KI-Entscheidung gesetzt.

Vier transparente Bewertungsprofile sind verfügbar:

- **MATERIAL:** überlebender Unit-Wert, HP, Schaden, Bewegung und Reichweite.
- **KING_HUNT:** Material plus Angriffsgelegenheiten, Königbedrohungen und Verfolgungsnähe.
- **MOBILITY:** Material plus legaler Bewegungsraum.
- **BALANCED:** gewichtete Kombination aus Material, Bedrohungen, Mobilität und Königssicherheit.

Die Suchtiefe zählt Unit-Aktivierungen. Eine flexible Unit mit Bewegung plus Angriff ist damit eine Aktivierung und nicht zwei unabhängige Züge.

Die Suche läuft außerhalb des Swing-Event-Threads; das Fenster bleibt während der KI-Berechnung bedienbar. Ergebnisse veralteter Suchen werden nach Undo/Reset verworfen.

Die Anzeige „Heuristik-Tendenz 0–100“ ist eine monotone Skala aus dem Evaluierungswert. Sie ist **keine kalibrierte Gewinnwahrscheinlichkeit**. Eine echte Wahrscheinlichkeit müsste anhand vieler repräsentativer Partien, verschiedener Startstellungen und unabhängiger Testdaten kalibriert werden.

## KI gegen KI und Evaluierungsvergleich

Stelle beide Teams auf „KI“, wähle für Blau und Rot verschiedene Profile und starte das Spiel. Die automatische KI-Folge pausiert nach 120 Aktionen, um unbegrenzte Hintergrundpartien zu verhindern; „KI-Duell fortsetzen“ setzt sie fort.

„Evaluierungen vergleichen“ spielt zwei kurze Partien und tauscht dabei die Profile zwischen Blau und Rot. Das reduziert einen einfachen Startseiten-Effekt, ist aber noch keine belastbare Rangliste. Für stabile Vergleiche müssen später viele Seeds, mehrere Tiefen, identische Zeitbudgets und wiederholte Farben getestet werden.

## Regeln und Tests

- Rechteckiges 6×6- bis 20×20-Raster.
- Manhattan- oder Chebyshev-Distanz.
- Optionale Sichtlinienblockierung durch Terrain.
- Bewegungswege verwenden BFS und respektieren Hindernisse sowie besetzte Zellen.
- Unveränderliche Spielzustände; Teamwechsel setzt alle Unit-Aktionsbudgets zurück.
- Siege durch Königverlust; keine XP-Strafe und kein automatisches Hochladen von Partien.

Die CI führt den ursprünglichen Engine-Selbstcheck sowie zusätzliche Tests für kombinierte Unit-Aktionen, Turn-Reset, alle vier Suchprofile und den farbgetauschten Evaluierungsvergleich aus.
