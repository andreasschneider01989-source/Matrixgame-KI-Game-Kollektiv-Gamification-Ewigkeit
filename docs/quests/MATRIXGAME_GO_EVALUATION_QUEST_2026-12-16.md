# Matrixgame Go — Evaluation Lab Quest

**Datum:** 16.12.2026  
**Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Status:** neun Evaluierungsmerkmale, getrennte Schwarz-/Weiß-Profile, Eröffnungsfilter, MaxN und Hin-/Rückrunden-Turnier mit CSV-Export; 54 Selbsttest-Assertions bestanden.

## Neue Hypothesen und Merkmale

1. **Zentrum / sichere Innenlagen:** Steine erhalten einen kleinen Positionsbonus, wenn sie sich ein oder zwei Linien von der Brettkante nach innen befinden. Das Signal ist dimensionsabhängig und auf zwei Innenlagen begrenzt.
2. **Verbundene Formationen:** `Steine − Anzahl Gruppen` misst, wie viel der eigenen Steine bereits zu zusammenhängenden Gruppen verbunden ist.
3. **Atari-/Fangrisiko:** Gruppen mit einer oder zwei Freiheiten erhalten eine Risikobelastung; zusätzliche gegnerische Kontaktkanten erhöhen sie.
4. **Isolationsrisiko:** Einzelstein-Gruppen werden zusätzlich belastet, wenn sie bereits direkten gegnerischen Kontakt haben; bei höchstens zwei Freiheiten steigt die Belastung.

Diese Regeln ändern **nicht** die Zuglegalität. Sie sind strategische Hypothesen für die Matrixgame-Variante. Besonders die Zentralitätspräferenz muss auf größeren Brettern experimentell geprüft werden; sie ist keine allgemeingültige Go-Regel.

## Evaluierungsformel

`V = A·wA + L·wL + C·wC + M·wM + G·wG + (Rgegner−Reigen)·wR + (Igegner−Ieigen)·wI`

- A: Flächenvorsprung
- L: Freiheits-Signal
- C: Gefangenen-Differenz
- M: Zentralitäts-/Innenlagen-Signal
- G: Verbindungs-Signal
- R: Ataririsiko der Gruppen
- I: Isolationsrisiko

Standardgewichte: Fläche 100.0; Freiheiten 2.5; Gefangene 1.5; Zentrum 1.25; Verbindung 0.45; Atari 2.8; Isolation 1.0.

Die sieben Beiträge werden separat angezeigt. Die Analyse listet für Kandidaten den Minimax-Suchwert und die unmittelbare Ein-Zug-Heuristik nebeneinander; dadurch bleibt sichtbar, dass ein tiefer Suchwert nicht dasselbe wie die lokale Heuristik ist.

## Gewichtungs- und Speicherfunktionen

- Werte manuell editieren.
- Standardprofil wiederherstellen.
- Zufallsprofil mit ganzzahligem Seed erzeugen; gleicher Seed führt zum gleichen Profil.
- `.properties`-Profile laden und speichern.
- Das Profil `matrixgame-go-evaluation.properties` im Programm-Arbeitsverzeichnis wird beim nächsten Programmstart automatisch geladen.
- Zufallsgewichte sind ungetestete Kandidaten und werden nicht als trainierte oder optimierte Parameter bezeichnet.

## Verifikation

35 Assertions bestanden. Neue Tests prüfen:
- Innenlage vor Ecke beim Zentralitätssignal.
- Verbindungs-Signal benachbarter eigener Steine.
- Ataririsiko bei gegnerischem Kontakt und wenigen Freiheiten.
- Isolationsrisiko einzelner bedrängter Steine.
- reproduzierbare Zufallsprofile.
- Speichern und Laden eines Profils.
- Übereinstimmung der Summe der Evaluierungsbeiträge mit dem gesamten Evaluierungswert.

## Nächste Schritte: reproduzierbares Gewichtungs-Tuning

1. Einen festen Korpus aus 2×2, 2×3, 3×3 und 4×4 Start-/Zwischenpositionen festlegen.
2. Kandidatenprofil gegen Basisprofil spielen lassen, Farben abwechseln und mehrere feste Seeds nutzen.
3. Siege, Remis, Punktedifferenz, Knoten und Zeit erfassen.
4. Nur reproduzierbare Verbesserungen übernehmen; Profile mit Seed und Testkorpus versionieren.
5. Danach Transposition Table und bessere Zugordnung ergänzen.
6. Erst anschließend MCTS, Self-Play und Policy-/Value-Lernen anschließen.

**Methodische Leitlinie:** Zufällige Variation erzeugt Hypothesen. Ein reproduzierbarer Vergleich liefert Evidenz. Erst wiederholte Verbesserung rechtfertigt eine neue Standardgewichtung.

**Artefaktstatus:** Das aktualisierte Java-Programm liegt im aktuellen Eclipse-ZIP; die Dokumentation wird in diesem Branch geführt. Die Java-Quelldatei ist noch nicht separat in GitHub übertragen.


## Aktualisierung: Eröffnung und unabhängige Agenten (16.12.2026)

- Zentrumseröffnung und Diagonalabstand ergänzen die sieben bisherigen Evaluierungsmerkmale.
- Schwarz und Weiß können eigene Gewichte laden, speichern und zur Laufzeit verwenden.
- Der Turniermodus spielt Hin- und Rückspiel mit vertauschten Farben und erfasst je Profil Siege, Remis, Punktedifferenz, Knoten und Zeit.
- 4×4-Tiefen-1-Test: erste KI wählt eine zentrale Position, zweite KI wählt die diagonal gegenüberliegende zentrale Position.
- 42 Selbsttest-Assertions bestanden.
- Methodischer Vorbehalt: unterschiedliche Spielerutility ist kein gemeinsames Nullsummenspiel. Aktuelle Turnierbasis ist die abwechselnde Interaktion zweier eigenständiger adversarialer Minimax-Policies; Maxⁿ wird als alternative Architektur vorgemerkt.


## Aktualisierung: agentenspezifische Eröffnung und MaxN (16.12.2026)

- Zwei unabhängige Eröffnungs-Policy-Schalter je Profil: zentrale Kandidaten im ersten Zug und sichere diagonale Gegenposition im zweiten Zug. Diese Filter ändern keine Spielregeln und können pro Farbe abgeschaltet werden.
- MaxN ergänzt die beiden skalaren Minimax-Verfahren. Es führt getrennte Nutzenwerte für Schwarz und Weiß und maximiert am jeweiligen Knoten den Nutzen des Spielers am Zug. Klassisches Alpha-Beta-Pruning ist für allgemeine Mehrnutzen-Suche nicht direkt gültig.
- KI-vs-KI startet standardmäßig mit MaxN; Alpha-Beta und Minimax ohne Pruning bleiben Vergleichsoptionen.
- Hin-/Rückrunden-Turnier vertauscht vollständige Profile mit den Farben; CSV speichert Profilgewichte, Brett, Komi, Suchparameter und Partien.
- Evaluierung überspringt Merkmale mit Gewicht null; Gruppenmetriken werden in einem gemeinsamen Lauf berechnet.
- 4×4-Eröffnung bei Tiefe 3 für Alpha-Beta und MaxN geprüft; insgesamt 54 Assertions bestanden.
