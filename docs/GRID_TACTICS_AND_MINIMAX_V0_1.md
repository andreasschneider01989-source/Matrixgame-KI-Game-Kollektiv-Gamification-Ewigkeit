# Grid Tactics & Minimax Editor v0.1 — Entwurf und Implementierungsbericht

**Status:** erster spielbarer Referenzschnitt, lokal kompilierbar; offene Draft-Implementierung.  
**Spieltyp:** Zwei-Teams-Taktik auf einem editierbaren rechteckigen Raster.  
**Engine-Vertrag:** matrixgame.strategy.GameDefinition<S,A> aus dem bestehenden Strategy Lab.

## Zielbild

Ein gemeinsamer Regelkern soll Spiele als konfigurierbare Zustandsmaschinen beschreiben: Spielfeld, Teams, Unit-Profile, Aktionsraum, Bewegungsregeln, Angriff, Sichtlinie, Schaden, Siegbedingungen und Zugfolge. Die erste Instanz bleibt bewusst klein: zwei Teams, ein Zug pro Team, pro Zug genau eine Unit-Aktion (Bewegung oder Angriff), Sieg durch Königverlust.

## Datenmodell

| Typ | Verantwortung |
|---|---|
| BoardRules | Breite/Höhe, Distanzmetrik (Manhattan/Chebyshev), optionale Sichtlinienprüfung |
| Position | ganzzahlige Rasterkoordinate |
| UnitSpec | Archetyp, maximale HP, Schaden, Bewegungsreichweite, Angriffsreichweite, König-Flag |
| Unit | stabile ID, Team, Position, Profil, aktuelle HP |
| State | Regelprofil, unveränderliche Unit-Liste, blockierte Felder, aktives Team, Ply-Zähler |
| Action | MOVE, ATTACK oder PASS |

Die Zustände sind unveränderlich. apply(state, action) erzeugt einen neuen Zustand; die Suche kann dadurch dieselben Zustände gefahrlos in mehreren Varianten untersuchen. Stable keys unterstützen reproduzierbare Sortierung, Entscheidungstraces und spätere Replays.

## Zugregeln v0.1

1. Team Blau beginnt.
2. Das aktive Team wählt eine eigene Unit.
3. Die Unit darf entweder auf ein erreichbares freies Feld ziehen oder einen innerhalb ihrer Reichweite liegenden Gegner angreifen.
4. Bewegung verwendet eine BFS-Wegsuche. Blockfelder und andere Units sind Hindernisse; das Bewegungsbudget zählt tatsächlich durchlaufene Felder.
5. Angriff nutzt die im Board konfigurierte Distanzmetrik. Wenn Sichtlinienprüfung aktiv ist, muss der Angriff entlang einer geraden orthogonalen oder diagonalen Linie liegen; blockiertes Terrain dazwischen verhindert den Angriff.
6. Ein Angriff zieht den Schaden vom HP-Wert ab. Bei 0 HP wird die Zieleinheit entfernt.
7. Fällt ein König, ist die Partie beendet. Hat ein Team keine legale Bewegung oder Attacke, wird die einzige legale Aktion PASS angeboten; die Oberfläche schaltet dafür die Pass-Schaltfläche frei.

## KI und Minimax

Der Engine-Typ implementiert den bestehenden GameDefinition<State, Action>-Vertrag. Die Rot-KI ruft SearchAlgorithms.minimaxAlphaBeta(game, state, depth) auf. Der aktuelle Material-Score bewertet überlebende Einheiten nach HP, Schaden, Beweglichkeit und Reichweite; der König erhält einen hohen Sonderwert. Ein Königverlust ist ein terminaler Wert.

Die Suche ist deterministisch und stabil tie-breakt über actionKey. DecisionTrace.capture(...) speichert für jeden KI-Zug die Regelversion, den Zustandsschlüssel, alle legalen Aktionen, die gewählte Aktion, vorhergesagte Utilities und Suchstatistiken.

**Grenze:** Tiefe 2 ist ein Baseline-Gegner, keine trainierte KI. Es gibt keine Lerngewichte, kein neuronales Policy-/Value-Netz und keinen Anspruch auf strategische Überlegenheit. Als nächste Forschung eignen sich verbesserte Evaluationsfunktionen, Mobilitäts-/Bedrohungsfeatures, iterative Deepening, Transposition Tables und kontrollierte Turnier-Benchmarks.

## Editorfunktionen

- Spielfeldbreite und -höhe ändern (6–20 Felder).
- Manhattan-/Chebyshev-Distanz umschalten.
- Sichtlinienprüfung aktivieren/deaktivieren.
- Units teamweise platzieren, verschieben, löschen und ihre Werte verändern.
- Blockfelder hinzufügen und entfernen.
- Minimax-Gegner ein-/ausschalten und Suchtiefe einstellen.
- Undo für Spielzüge und Editoroperationen.

## Tests / Abnahmekriterien

GridTacticsSelfCheck prüft Demo-Aufstellung, Teamwechsel, Zustandsimmutabilität, Schadensauflösung, König-Capture, Terminal-Utilities, blockierte Bewegungswege, Chebyshev-Reichweite, Unit-Profil-Änderung, Minimax-Legalität, Suchstatistiken und Sichtlinien.

Die lokale Referenzprüfung enthält 15 deterministische Selbsttests. Der PR-Workflow kompiliert gegen die echte Strategy-Lab-Implementierung aus dem Parent-Branch und führt dieselben Tests aus.

## Anschlüsse und Abgrenzung

- **Strategy Lab / PR #324:** direkte Wiederverwendung des bestehenden generischen Spielvertrags, Minimax/Alpha-Beta und DecisionTrace.
- **Cross-game Grid↔Canvas / PR #326:** zukünftiger Adapter für QuestSpec/GraphView/RunRecord kann ergänzt werden; diese PR wird aktuell nicht vorausgesetzt, weil ihr bestehender Test noch korrigiert werden muss.
- **Infinity Canvas 0.5.0 / PR #325 → #331:** bleibt Echtzeit-/Physikspiel. Grid Tactics ist ein rundenbasiertes separates Spielmodell und übernimmt keine Swing-Eingabesteuerung oder RTS-Physik.
- **Matrixgame Learning Bridge / PR #333:** späterer Anschluss für aggregierte, private RunRecord-Exporte; Einzelantworten und private Spielhistorien gehören nicht in Public Git.

## Bewusst offen

- Regelprofile importieren/exportieren (JSON Schema und Versionmigration).
- Undo/Redo mit persistierbaren Snapshot-IDs statt UI-Stack allein.
- Zonen-/Teamziele, mehrere Siegbedingungen und N-Spieler-/Koalitionsmodus.
- Hindernistypen, Gelände-Boni, Höhenmodell, Sichtfeld und Status-Effekte.
- Zug-Trace-Replay und deterministische Turnier-Suites.
- Gemeinsame Editoroberfläche für Grid, Canvas und weitere Simulatoren.

## Datenschutz und Human-in-the-loop

Der Prototyp arbeitet lokal ohne Netzwerk, Telemetrie oder automatische Veröffentlichung. Öffentliche Git-Strukturen enthalten Regeln, Code und synthetische Fixtures. Persönliche Spielverläufe und soziale Daten bleiben lokal; ein späterer Multiplayer-/Sync-Adapter benötigt explizite Zustimmung, Rechteprüfung, Export-/Löschpfad, Backups und Auditierbarkeit.
