# Matrixgame Go — Separate AI Profiles, MaxN & Paired Strategy Tournament

**Datum:** 16.12.2026  
**Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Status:** getrennte Profile, konfigurierbare Eröffnungsfilter, MaxN, Hin-/Rückrunden-Turnier und CSV-Export; 54 Selbsttest-Assertions bestanden.

## 1. Eröffnungshypothese als Agentenpolitik
- Bei aktivem Zentrumsschalter betrachtet die KI beim ersten Platzieren nur das zentrale Band, sofern dort legale Züge vorhanden sind.
- Bei aktivem Diagonalschalter betrachtet die KI beim zweiten Stein nur diagonal benachbarte sichere Innenfelder mit mindestens zwei Gitterlinien Randabstand, sofern solche Züge vorhanden sind.
- Auf 4×4 ergibt das: erster Stein im zentralen 2×2, zweiter Stein diagonal gegenüber im zentralen 2×2.
- Auf 2×2 und 3×3 wird mangels eines sicheren diagonalen Innenfelds auf alle legalen Züge zurückgefallen.
- Die Filter sind keine Spielregeln; menschliche Spieler dürfen weiterhin alle legalen Züge setzen. Jeder KI-Spieler kann seine Filter unabhängig aktivieren oder deaktivieren.

Tiefen-3-Tests bestätigen die Eröffnung für Alpha-Beta und MaxN.

## 2. Zwei getrennte Profile
Schwarz und Weiß besitzen unabhängige neun numerische Gewichtungen sowie zwei boolesche Eröffnungs-Schalter. Die Beispielprofile:
- `center-and-spacing.properties`
- `connected-defensive.properties`
- `aggressive-capture.properties`

Zufallsvariation behält die beiden aktuellen Eröffnungsschalter und bleibt über Seeds reproduzierbar.

## 3. Warum MaxN ergänzt wurde
Klassisches Minimax verwendet im Suchbaum eine gemeinsame skalare Nutzenfunktion: Der Wurzelspieler maximiert sie, der Gegner minimiert sie. Bei tatsächlich verschiedenen KI-Profilen modelliert das das Verhalten des Gegners nur näherungsweise.

**MaxN** führt einen Nutzenvektor `(U_black, U_white)`. An jedem Knoten wählt der Spieler am Zug den Nachfolger, der seinen eigenen Profilwert maximiert. So kann die Suche zwei verschiedene Evaluierungsfunktionen und Eröffnungspolitiken direkt berücksichtigen.

MaxN verwendet iterative Tiefensuche und ein Zeitlimit, aber kein klassisches Alpha-Beta-Pruning. Die üblichen skalaren Alpha-Beta-Schranken sind für allgemeine Mehrnutzen-Suche nicht gültig. Alpha-Beta und Minimax ohne Pruning bleiben als Vergleichsverfahren bestehen. Beim Wechsel in KI-vs-KI wird MaxN standardmäßig gewählt.

## 4. Hin-/Rückrunden-Turnier
Jedes Paar:
1. A Schwarz gegen B Weiß.
2. B Schwarz gegen A Weiß.

Bei MaxN werden die kompletten Profile einschließlich Eröffnungsschaltern in der Rückrunde mit den Farben getauscht. Brettgröße, Komi, Suchverfahren, Suchtiefe und Zeitbudget bleiben gleich. Gemessen werden Siege, Niederlagen, Remis, Punktedifferenz, Zugzahl, Knoten und Zeit pro Profil.

Das Turnierergebnis ist ein empirischer Vergleich von Agenten-Policies, kein mathematischer Nash-Gleichgewichtsnachweis.

## 5. CSV und Rechenkosten
CSV-Export enthält Turnierkonfiguration, vollständige Profilgewichte und jede Partie. Die Evaluierung überspringt Merkmale mit Gewicht null; Gruppenmetriken für Freiheiten, Atari und Isolation werden in einem gemeinsamen Gruppenlauf berechnet.

## 6. Validierung
54 Selbsttest-Assertions bestanden:
- zentrale 4×4-Eröffnung und diagonaler Antwortzug bei Suchtiefe 3;
- unabhängige Eröffnungsfilter je KI-Profil, inklusive Abschalten;
- Speichern/Laden der booleschen Profil-Schalter;
- MaxN-Nutzenvektoren und korrektes Profiltauschen in der Rückrunde;
- gepaarte Turnierresultate und CSV-Export;
- Nullgewichtetes Evaluierungsprofil überspringt Heuristikberechnungen.

## 7. Nächste Schritte
1. 10–100 gepaarte Turniere mit festen Zwischenpositionen und mehreren Seeds.
2. CSV-Auswertung: Siegquote, Punktedifferenz, Streuung und Knoten pro Sekunde.
3. Individuelle Suchbudgets und Tiefen pro Profil.
4. Transposition Table und bessere Zugordnung.
5. MCTS, Self-Play und Policy-/Value-Lernen.
