# Grid Tactics AI Lab v0.2 — Architektur- und Implementierungsbericht

**Status:** Erweiterter Draft-Prototyp auf Basis des v0.1-Regelkerns.  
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

`GridTacticsTournament` führt Einzelpartien mit einem Ply-Limit aus und vergleicht zwei Profile mit vertauschten Teamfarben. So wird ein einfacher Seitenvorteil reduziert. Ergebnisse umfassen Sieger/Remis, Suchknoten und Partienzahl.

Ein belastbarer Benchmark braucht als nächste Stufe:
1. viele vorab festgelegte Start-Seeds,
2. Profile paarweise auf beiden Seiten,
3. identische Suchtiefen und Zeitlimits,
4. separate Vergleichsläufe für Tiefe und Bewertungsprofil,
5. Konfidenzintervalle statt einzelner Sieger,
6. Verifikation auf ungenutzten Seeds und alternativen Unit-Balancen.

## 6. Tests und Qualitätsgrenzen

Zusätzliche Selbstchecks prüfen:
- flexible Unit: Bewegung und Angriff im selben Teamzug,
- Single-Action-Unit: nur eine Teilaktion,
- Aktionsbudget-Reset beim Teamwechsel,
- legale Aktionen und Metriken für alle vier Evaluierungsprofile,
- zwei farbgetauschte KI-Vergleichspartien.

Die Heuristik ist handgewichtet und nicht trainiert. Bessere Ergebnisse in einem kleinen Duell beweisen weder allgemeine Stärke noch eine reale Gewinnquote. Die Engine verwendet weiterhin deterministische, unveränderliche Zustände; die lokale Partie-Historie wird nicht ins Repository übertragen.

## 7. Offene Ausbaustufen

- Transposition Table mit vollständigem `stateKey` und gebundenem Speicher.
- Iterative Suchzeitverteilung und Aspiration Windows.
- Konfigurierbare Gewichtssätze als versionierte JSON-Profile.
- Seed-basierte Round-Robin-Turniere mit Elo-/Glicko-ähnlichen Auswertungen und Konfidenzangaben.
- Eröffnungs-/Taktik-Sets und Replay-Export.
- Selbstspiel zur Gewichtssuche (Evolution/ES oder Bayesian Optimization), zunächst ohne neuronale Modelle.
- Regelprofile mit Zonen, Gelände, Status-Effekten und zusätzlichen Siegbedingungen.

## 8. Sicherheits- und Datenschutzgrenzen

Der Prototyp bleibt lokal, hat keine Online-Synchronisierung und lädt keine Spiel- oder Profildaten hoch. Benchmark-Partien verwenden synthetische Standardstellungen. Das bleibt ein lokales Forschungs-/Spielmodul, kein Multiplayer- oder Turnierserver.
