# Matrixgame Grid Tactics & Minimax Editor v0.1

Ein lokaler, editierbarer 2D-Taktik-Prototyp für zwei Teams. Die Spiellogik ist von der Swing-Oberfläche getrennt und verwendet unveränderliche Zustände.

## Starten

**Windows:** run.bat doppelklicken.

**Linux/macOS:** chmod +x run.sh && ./run.sh

Voraussetzung ist ein JDK 21 oder neuer. Der Start kompiliert die Quellen im Matrix-Core-Verzeichnis und öffnet den Editor. Es wird keine Netzwerkverbindung benötigt.

## Erste Runde

1. Die Demo startet mit einem 8×8-Raster, vier Units je Team und je einem König.
2. Rechts Unit-Klasse und Team auswählen. Mit „Unit platzieren …“ anschließend ein freies Feld anklicken.
3. Vorhandene Units anklicken, ihre Werte ändern und „Unit-Werte übernehmen“ wählen. Im Editor lassen sich Units auch per Auswahl und Klick auf ein leeres Feld versetzen.
4. „Blockfeld setzen/entfernen“ aktiviert die Terrain-Bearbeitung. Blockfelder beeinflussen Laufwege und können optional auch die Sichtlinie für Angriffe sperren.
5. „Spiel starten“ beendet die Bearbeitung. Team Blau wird vom Menschen gespielt; Team Rot kann über „Minimax-Gegner“ gesteuert werden.
6. Zum Bewegen eigene Unit wählen und ein grün markiertes Feld anklicken. Zum Angreifen eigene Unit wählen und anschließend eine gegnerische Unit anklicken. Wenn keine legale Aktion möglich ist, wird die Schaltfläche „Passen“ freigeschaltet.

## Regeln v0.1

- Zwei Teams, abwechselnde Züge.
- Genau eine Aktion pro Zug: eine Unit bewegen oder angreifen.
- Bewegung erfolgt über einen kürzesten freien Pfad bis zur Unit-Bewegungsreichweite.
- Angriffsreichweite und Distanzmetrik sind konfigurierbar. Optional prüft die Engine Sichtlinien durch blockiertes Terrain.
- Schaden reduziert HP; bei 0 HP wird die Unit entfernt.
- Der Verlust des Königs beendet die Partie.
- Falls kein Zug möglich ist, wird automatisch gepasst.
- Kein Timer, kein XP-Verlust und keine Strafe für ungültige Klicks.

## Minimax

Team Rot nutzt die bereits vorhandene generische GameDefinition<S,A>- und SearchAlgorithms.minimaxAlphaBeta(...)-Schnittstelle aus dem Matrix Core Strategy Lab (PR #324). Die Suche wird über eine begrenzte Tiefe konfiguriert; der Standard ist Tiefe 2. Die DecisionTrace-Schnittstelle protokolliert Regelversion, Zustandsschlüssel, legale Aktionen sowie Suchstatistiken für die KI-Entscheidung.

Die Bewertung ist ein einfacher, transparenter Material-/Überlebensheuristikwert mit starkem Bonus für den König. Das ist ein erster Spielgegner, keine trainierte oder allgemein überlegene KI. Alpha-Beta-Suche ist nur so gut wie die Bewertungsfunktion und die gewählte Suchtiefe.

## Architektur

- GridTacticsGame: Regeln, Zustände, Units, legale Aktionen und Übergänge.
- GridTacticsEditor: lokale Swing-Oberfläche und Eingabe.
- GridTacticsSelfCheck: deterministische Engine- und Suchtests.
- GameDefinition: generischer Spielevertrag aus dem vorhandenen Strategy Lab.
- SearchAlgorithms: wiederverwendbares Minimax/Alpha-Beta statt einer zweiten Search-Implementierung.

Keine Online-Synchronisierung, kein Telemetrieversand und keine realen persönlichen Daten. Spielzustände bleiben lokal. Das Modul ist ein isolierter Referenzschnitt, kein vollständiger Mehrspieler- oder Turnierserver.
