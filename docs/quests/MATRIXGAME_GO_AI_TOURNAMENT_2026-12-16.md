# Matrixgame Go — Independent AI Profiles & Paired Strategy Tournament

**Datum:** 16.12.2026  
**Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Status:** zwei getrennte KI-Profile, 4×4-Eröffnungspräferenz und Hin-/Rückrunden-Turnier; 42 Selbsttest-Assertions bestanden.

## 1. Eröffnungshypothese

Die ersten beiden Züge werden als besondere Eröffnungsphase betrachtet:
- Auf einem 4×4-Brett erhalten die vier Punkte des zentralen 2×2-Bereichs einen kräftigen Bonus.
- Der zweite Spieler erhält einen Bonus für den diagonal gegenüberliegenden zentralen Punkt.
- Orthogonaler Kontakt mit dem gegnerischen Eröffnungsstein erhält einen Malus.
- Die Merkmale sind weich gewichtet und verändern niemals die Zuglegalität.

Automatischer Tiefen-1-Test mit Standardprofil:
- Schwarz wählt ein Feld im zentralen 2×2.
- Weiß antwortet auf dem diagonal gegenüberliegenden zentralen Feld.

Dies ist eine Matrixgame-Eröffnungshypothese, keine allgemeingültige Go-Regel. Für 3×3 und größere Bretter müssen die Öffnungsvorteile gesondert geprüft werden.

## 2. Getrennte KI-Profile

Schwarz und Weiß besitzen unabhängige `EvaluationWeights`. Die Nutzeroberfläche kann jedes Profil getrennt editieren, randomisieren, laden und speichern.

Neun Merkmale:
1. Flächenwertung
2. Freiheiten
3. Gefangene Steine
4. allgemeine Zentralität
5. Verbindung
6. Atari-Risiko
7. Isolationsrisiko
8. Zentrumseröffnung
9. diagonaler Eröffnungsabstand

Beispielprofile:
- `center-and-spacing.properties`
- `connected-defensive.properties`
- `aggressive-capture.properties`

## 3. Hin-/Rückrunden-Turnier

Jedes Paar besteht aus zwei Partien:
- Profil A Schwarz gegen Profil B Weiß.
- Profil B Schwarz gegen Profil A Weiß.

Innerhalb eines Turniers sind Brett, Komi, Suchalgorithmus, Suchtiefe und Zeitbudget identisch. Ergebnisse und Ressourcen werden pro Profil ausgewertet:
- Siege, Niederlagen, Remis
- Sieger und Punktestand jeder Partie
- Anzahl Züge
- Minimax-Knoten
- kumulierte Suchzeit

Farbtausch gleicht den systematischen Vorteil aus, der durch die Startfarbe entstehen kann. Da Komi in beiden Partien gleich bleibt, erhält jedes Profil in einem Paar einmal Schwarz und einmal Weiß.

## 4. Wichtige algorithmische Einordnung

Bei unterschiedlichen Gewichtungen gibt es kein gemeinsames Nullsummen-Nutzenmodell. Deshalb verwendet dieses Prototyp-Design eine unabhängige Agenten-Policy:
- Wenn Schwarz am Zug ist, sucht Schwarz mit dem Schwarz-Profil adversarial nach seinem besten Zug.
- Wenn Weiß am Zug ist, sucht Weiß mit dem Weiß-Profil adversarial nach seinem besten Zug.

Alpha-Beta ist jeweils für die einzelne Suche gültig, in der ein Agent seinen eigenen Bewertungswert maximiert und annimmt, dass der Gegenspieler diesen Wert minimieren möchte. Die Partie ist danach die abwechselnde Interaktion zweier solcher Policies. Das ist ein empirischer Strategie-Wettbewerb, kein Nachweis eines Nash-Gleichgewichts.

Als weiterführendes Forschungsmodul bietet sich Maxⁿ beziehungsweise eine Nutzenvektor-Suche an, bei der beide Agentennutzen an jedem Knoten separat berücksichtigt werden. Klassisches Alpha-Beta ist dafür im Allgemeinen nicht direkt anwendbar.

## 5. Verifikation

42 Selbsttest-Assertions bestanden, einschließlich:
- zentraler 4×4-Eröffnungszug;
- diagonaler zweiter Zug im gegenüberliegenden Zentrum;
- reproduzierbare und speicherbare Gewichtungsprofile;
- Minimax-/Alpha-Beta-Wurzelwertvergleich;
- zwei Turnierpartien mit vertauschten Farben;
- vollständige Ergebniszuordnung und getrennte Rechenkosten.

Die Swing-Anwendung wurde zusätzlich unter einer virtuellen Anzeige gestartet; der Prozess blieb ohne Startfehler aktiv.

## 6. Nächste Schritte

1. 10–100 gepaarte Spiele auf 2×2, 2×3, 3×3 und 4×4.
2. Feste Zwischenpositionen und mehrere Seeds.
3. CSV-Export, Siegquote und mittlere Punktedifferenz.
4. Unterschiedliche Suchzeit und Suchtiefe pro Profil.
5. Maxⁿ als alternative asymmetrische Sucharchitektur.
6. Danach Transposition Table, MCTS, Self-Play und Policy-/Value-Lernen.

**Methodik:** Hypothese → Profil → gepaartes Experiment → Messung → reproduzierbare Verbesserung.
