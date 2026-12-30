# Grid Tactics AI Lab v0.3 — Architektur- und Implementierungsbericht

**Status:** Erweiterter Draft-Prototyp mit Round-Robin-Benchmark und ausführbarem Java-Paket auf Basis des v0.2-Regelkerns.  
**Spieltyp:** Zwei-Teams-Taktik auf editierbarem 2D-Raster.  
**Ziel:** generische, testbare Regeln und vergleichbare KI-Strategien für Königjagd.

## 1. Regelmodell und Zugökonomie

Die Teams wechseln sich ab; pro Teamzug wird genau eine Unit aktiviert. Eine Single-Action-Unit verbraucht eine Aktion und übergibt dann automatisch an das andere Team. Eine flexible Unit kann innerhalb derselben Aktivierung einmal bewegen und einmal angreifen. Die zweite Aktion kann optional mit `END_TURN` aufgegeben werden. Andere eigene Units dürfen innerhalb dieser Aktivierung nicht handeln.

Jede Unit besitzt ein `ActionEconomy`-Profil:

- `SINGLE_ACTION`: genau eine Bewegung oder ein Angriff je Unit-Aktivierung.
- `MOVE_AND_ATTACK`: höchstens eine Bewegung und höchstens ein Angriff je Unit-Aktivierung; beides ist in beliebiger Reihenfolge zulässig.

Der unveränderliche Zustand speichert die aktive Unit sowie ihre verbrauchten Rechte. Ein Teamwechsel setzt dieses Budget zurück. Solange eine flexible Unit ihre zweite Aktion noch ausführen kann, ist nur diese Unit am Zug. Der vollständige Zustandsschlüssel enthält Aktionsnutzung, aktive Unit, Team, Boardregeln, Units, Positionen, HP und Terrain.

## 2. Interaktive Oberfläche

Der Swing-Editor stellt nun dar:

- **Grün:** legale Bewegungsziele der ausgewählten Unit.
- **Rot:** gegnerische Units, die diese Unit aktuell legal angreifen kann.
- **Gelb:** ausgewählte Unit.
- **Unit-Inspektor:** aktuelle/maximale HP, Schaden, Bewegung, Angriffsreichweite, Aktionsprofil und verbrauchte Teilaktionen.
- **Controller je Team:** Mensch oder KI.
- **Suchparameter:** maximale Tiefe, Zeitbudget pro Entscheidung und getrennte Evaluierungsprofile für Blau und Rot.
- **KI-gegen-KI:** automatische wechselseitige Entscheidungen mit Sicherheits-Pause nach 120 Einzelaktionen.

## 3. Suche: iterative Vertiefung und Alpha-Beta

`GridTacticsSearch` führt iterative Deepening von Tiefe 1 bis zum konfigurierten Maximum aus. Jede Iteration nutzt Minimax mit Alpha-Beta-Pruning. Eine Suchtiefenstufe zählt eine vollständige Unit-Aktivierung; Bewegung und Angriff einer flexiblen Unit werden innerhalb derselben Aktivierung betrachtet. Bei Ablauf des Zeitlimits wird die zuletzt vollständig berechnete Tiefeniteration verwendet; falls noch keine Iteration fertig wurde, bleibt eine deterministische legale Fallback-Aktion erhalten.

Die Suche läuft asynchron außerhalb des Swing-Event-Threads. Bei Undo, Neustart oder einer anderen Zustandsänderung wird ein inzwischen veraltetes Suchergebnis verworfen.

Der Suchbericht enthält:
- tatsächlich abgeschlossene Tiefe,
- besuchte Knoten und Blattbewertungen,
- abgeschnittene Äste,
- verstrichene Millisekunden,
- ausgewähltes Evaluierungsprofil,
- den Heuristikwert und die daraus abgeleitete Tendenzskala.

Die Aktionsreihenfolge priorisiert Königangriffe, mögliche Captures und Annäherungszüge, um Alpha-Beta-Schnitte wahrscheinlicher zu machen. Das ist Suchheuristik, keine Regeländerung.

## 4. Evaluierungsprofile

Sei (S) ein Zustand und (p) die Perspektive des Root-Spielers. Die Bewertung ist eine Differenz von Team-Potentialen:

[
E_p(S) = V_p(S) - V_{1-p}(S)
]

Das Unit-Material berücksichtigt Überleben (aktuelles/maximales HP), Grundwert, Schaden, Bewegung, Reichweite und flexibles Aktionsprofil.

Zusätzliche Merkmale:
- **Bedrohung:** mögliche Angriffe auf gegnerische Units; Königbedrohungen und sofortige Captures erhalten höhere Gewichte.
- **Mobilität:** erreichbare Felder der noch bewegungsfähigen Units.
- **Königjagd:** Annäherung eigener Nicht-Königs-Units an den gegnerischen König.
- **Königssicherheit:** unmittelbare gegnerische Angriffe auf den eigenen König werden stark negativ bewertet.

Profile sind bewusst getrennt, damit Vergleichspartien die Features isolieren können:
- `MATERIAL`
- `KING_HUNT`
- `MOBILITY`
- `BALANCED`

Die UI-Skala (50 + 50\tanh(E/160)) ordnet den aktuellen heuristischen Vorteil auf 0–100 ab. Sie ist **keine echte Gewinnwahrscheinlichkeit**. Dafür fehlen kalibrierte Datensätze mit vielen Seeds, Seitenwechseln, Tiefen und unabhängigen Holdout-Partien.

## 5. KI-gegen-KI und Benchmark

`GridTacticsTournament` bietet in v0.3 zwei Vergleichsstufen:

- **Side-Swap-Paarvergleich:** zwei Profile spielen zwei Partien mit getauschten Teamfarben.
- **Round-Robin:** alle vier Profile (`MATERIAL`, `KING_HUNT`, `MOBILITY`, `BALANCED`) treten auf mehreren deterministischen Start-Seeds paarweise gegeneinander an. Jedes Paar spielt beide Teamzuweisungen.

Pro Profil werden Siege, Niederlagen, Remis und Punkte (Sieg = 3, Remis = 1) ausgewiesen. Knoten werden als Gesamtaufwand des Turniers angegeben, nicht willkürlich einzelnen Profilen zugeordnet. Suchttiefe, Zeitbudget, Seed-Anzahl und maximales Aktionslimit sind konfigurierbar.

Der Round-Robin ist eine reproduzierbare Vergleichsbasis, aber noch keine kalibrierte Spielstärkerangliste. Für belastbare Aussagen braucht es mehr Seeds, Balance-Varianten, unabhängige Holdout-Stellungen und gegebenenfalls Konfidenzintervalle.

## 6. Tests und Qualitätsgrenzen

Zusätzliche Selbstchecks prüfen:
- flexible Unit: Bewegung und Angriff im selben Teamzug,
- Single-Action-Unit: nur eine Teilaktion,
- Aktionsbudget-Reset beim Teamwechsel,
- legale Aktionen und Metriken für alle vier Evaluierungsprofile,
- zwei farbgetauschte KI-Vergleichspartien,
- Seed-basierter Round-Robin mit allen Profilen und korrekter Zuordnung der Spielpunkte.

Der Java-21-Paketworkflow kompiliert die Anwendung, erstellt ein Manifest-JAR mit `Main-Class: matrixgame.gridtactics.GridTacticsEditor`, kompiliert die Regressionstests gegen das fertige JAR und lädt ein Windows-ZIP mit JAR, Launcher, README und SHA-256-Prüfsumme als CI-Artefakt hoch.

Die Heuristik ist handgewichtet und nicht trainiert. Bessere Ergebnisse in einem kleinen Duell beweisen weder allgemeine Stärke noch eine reale Gewinnquote. Die Engine verwendet weiterhin deterministische, unveränderliche Zustände; die lokale Partie-Historie wird nicht ins Repository übertragen.

## 7. Offene Ausbaustufen

- Transposition Table mit vollständigem `stateKey` und gebundenem Speicher.
- Iterative Suchzeitverteilung und Aspiration Windows.
- Konfigurierbare Gewichtssätze als versionierte JSON-Profile.
- Seed-basierte Round-Robin-Turniere mit Elo-/Glicko-ähnlichen Auswertungen und Konfidenzangaben.
- Eröffnungs-/Taktik-Sets und Replay-Export.
- Selbstspiel zur Gewichtssuche (Evolution/ES oder Bayesian Optimization), zunächst ohne neuronale Modelle.
- Regelprofile mit Zonen, Gelände, Status-Effekten und zusätzlichen Siegbedingungen.

## 8. Desktop-Paket und Start

Das eigenständige JAR `Matrixgame-Grid-Tactics-AI-Lab-v0.3.jar` enthält die Grid-Tactics-Klassen und kann mit Java 21 oder neuer per Doppelklick gestartet werden, sofern die JAR-Dateizuordnung eingerichtet ist. Das Windows-ZIP enthält zusätzlich `start-game.bat`, eine Startanleitung und `SHA256SUMS.txt`. Der Launcher prüft den Java-Aufruf und hält die Konsole bei Fehlern offen. Der Quellcode bietet ergänzend `build-jar.bat` und `run.bat`.

Der Paketworkflow läuft unter `.github/workflows/grid-tactics-package.yml`; er testet den endgültigen JAR-Klassenpfad, bevor das Artefakt veröffentlicht wird. GitHub Actions-Artefakte haben eine begrenzte Aufbewahrungsdauer; dieser lokale Chat-Download ist davon unabhängig.

## 9. Sicherheits- und Datenschutzgrenzen

Der Prototyp bleibt lokal, hat keine Online-Synchronisierung und lädt keine Spiel- oder Profildaten hoch. Benchmark-Partien verwenden synthetische Standardstellungen. Das bleibt ein lokales Forschungs-/Spielmodul, kein Multiplayer- oder Turnierserver.


## 10. Version 0.4 — Zugübergabe, Wiederholung, freie Einheitendarstellung und Erhaltung

v0.4 setzt die Demo-Aufstellung standardmäßig auf eine Einzelaktion je Teamaktivierung. Damit erfolgt nach einem menschlichen Zug der erwartete Seitenwechsel; der Editor stößt anschließend die eingestellte KI an. Flexible Units bleiben als explizite Option erhalten: Bei einer Unit mit MOVE_AND_ATTACK kann dieselbe Unit innerhalb einer Aktivierung noch die zweite Teilaktion nutzen. Der Status weist diesen Zwischenzustand aus und die Aktivierung kann sichtbar übergeben werden. Auch nach Undo wird geprüft, ob die wiederhergestellte Seite von der KI gesteuert wird, und die Suche wird erneut gestartet.

Die Menüleiste bietet getrennte Einstellungen für Blau und Rot: Controller Mensch/KI, Evaluierungsprofil, maximale Suchtiefe und Zeitbudget pro Zug. Die bisherigen Benchmark-Parameter bleiben unabhängig davon experimentell konfigurierbar.

Eine Stellung wird nach der dritten Wiederkehr als Remis behandelt. Der Repetition-Key ignoriert die absolute Ply-Zahl, enthält aber Board-/Unit-Daten, aktive Farbe, aktive Unit, Teilaktionsverbrauch und Terrain. Damit zählen nur vollständige regelrelevante Zustände als Wiederholung; ein Zwischenzustand einer flexiblen Unit wird nicht mit einer normalen Zugstellung verwechselt.

Der Unit-Editor unterstützt freie Typnamen, einen eigenen Buchstaben/eine Ziffer und eine individuelle Darstellungsfarbe je Unit. Ein freier Buchstabe und eine Farbe sind noch keine neue Teamidentität: die Engine und die Minimax-Suche sind weiterhin ausdrücklich auf zwei Teams ausgelegt.

### Erhaltungs-Ledger (experimentell)

GridTacticsPhysics protokolliert ein dimensionsloses Modell: eine lebende Unit zählt als ein abstraktes Massenquantum; bei K.O. wird das Quantum in den Wrackbestand umgebucht. Aktuelle HP zählen als gespeicherte Gesundheitsenergie; durch Schaden verlorene HP werden als freigesetzte Energie verbucht. Damit werden die Bilanzreste für Masse und Energie prüfbar auf null gehalten.

Dies ist ein **Buchhaltungs-/Erhaltungsmodell für den Prototyp**, keine physikalisch vollständige Dynamik und keine SI-kalibrierte Simulation. Impuls, Geschwindigkeit, Arbeit, kinetische/potentielle Energie, Wärmeübertragung und wechselwirkende Körper fehlen weiterhin. Die nächste Physik-Iteration sollte Zustandsvariablen und Übergangsgesetze explizit definieren, statt lediglich Erhaltungssummen in der Oberfläche anzuzeigen.

### v0.4 Regressionen

GridTacticsV04SelfCheck prüft den unmittelbaren Mensch-zu-KI-Wechsel im Demo-Modus, legales KI-Reply, Dreifachwiederholung, freie Symbole/Farben und Massen-/Energiebuchung bei K.O. Die Desktop-Pipeline kompiliert diese Tests gegen das fertige JAR und führt sie headless aus.

### Architekturgrenzen / nächste große Erweiterung

Mehr als zwei Teams erfordert eine verallgemeinerte Spielerzahl, eine konfigurierbare Zugreihenfolge, Team-spezifische Sieg- und Remisbedingungen, Team-Utilities für Minimax/Max-n oder Paranoid Search sowie Mehrteam-Benchmarks. Die v0.4-Einzelfarbe bleibt daher rein visuell. Ein nächster Evolution-/Physik-Prototyp kann auf dem unveränderlichen Zustandsmodell und dem Erhaltungs-Ledger aufbauen, sollte aber zuerst Einheitenmasse, Energiequellen/-speicher, Bewegungszustände und Systemgrenzen explizit modellieren.


## 11. Version 0.5 — KI-Einstellungen eindeutig und Suche messbar

Die v0.4-Oberfläche enthielt eine irreführende Dopplung: Die älteren Seitenpanel-Felder für Suchtiefe und Zeitbudget wurden nur vom Paar-/Round-Robin-Benchmark gelesen. Die normale Partie verwendete separat gespeicherte Einstellungen aus den Team-Menüs Blau und Rot. Wer lediglich die Benchmark-Felder veränderte, änderte damit nicht die laufende Partie. v0.5 zeigt deshalb die tatsächlich verwendeten Tiefen- und Zeitbudgets direkt für beide Farben im Seitenpanel; Benchmark-Parameter sind getrennt beschriftet.

Das Suchprotokoll zeigt pro KI-Zug die tatsächlich abgeschlossene Tiefe, das konfigurierte Tiefenlimit, den Stoppgrund, genaue Zeit in Millisekunden, maximales Zeitbudget, Wurzel-Verzweigung, besuchte Knoten, Blattbewertungen, Alpha-Beta-Prunes und Knoten pro Sekunde. Die maximale Suchbegrenzung steigt auf 32 Teamaktivierungen.

**Zeitbudget-Semantik:** Das Zeitbudget ist eine Obergrenze, keine Mindestdenkzeit. Iterative Vertiefung liefert eine Entscheidung, sobald die konfigurierte maximale Tiefe vollständig untersucht wurde oder das Zeitbudget endet. Ein schneller Zug ist daher kein Qualitätsbeweis. Umgekehrt bedeutet eine lange Suche nicht automatisch eine bessere Bewertung.

### Nächste algorithmische Qualitätsstufe

GRID-TACTICS-005 erfasst als Forschungsarbeit:
- Transposition Table mit vollständigen Positions-/Repetition-Keys und Exact/Lower/Upper-Bounds.
- Principal Variation zur Anzeige der besten untersuchten Folge.
- Begrenzte taktische Quiescence-/Capture-Extensions.
- Bessere Evaluation und feste Holdout-Stellungen.
- Farbgetauschte, reproduzierbare Vergleichspartien; Knoten, Zeit und Spielqualität getrennt messen.

Diese Funktionen sind Forschungsaufgaben, keine behaupteten Bestandteile von v0.5. Die vier Profile verwenden weiterhin handdefinierte Bewertungsgewichte. Die aktuelle Minimax-Suche ist damit eine brauchbare Experimentierbasis, noch kein leistungsstarker Schach-/Taktik-Solver.
