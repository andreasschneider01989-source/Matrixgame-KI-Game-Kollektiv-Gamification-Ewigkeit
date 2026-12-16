# Matrixgame Go — Phase 1: Rules & Human Play

**Datum:** 16.12.2026  
**Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Status:** erster lokaler Prototyp kompiliert; 11 Selbsttest-Assertions bestanden.

## Ziel
Eine sichtbare, interaktiv prüfbare Go-Variante auf 3×3 und 4×4, zunächst Mensch gegen Mensch. Noch keine KI: Die Spielregeln müssen zuerst als überprüfbarer Zustandsübergang funktionieren.

## Implementierte Regeln
- alternierende Züge, Schwarz beginnt
- Setzen auf leere Schnittpunkte
- gegnerische Gruppen ohne Freiheiten werden entfernt
- Selbstmordzüge werden abgelehnt
- Positions-Superko über bereits erreichte Brettpositionen
- Pass-Zug; zwei aufeinanderfolgende Pässe beenden die Partie
- Gebietswertung: Steine plus leere Regionen mit Kontakt ausschließlich zu einer Farbe; neutrale Regionen bleiben neutral
- 0,5 Komi für Weiß

## Architektur
- `Engine`: Brettzustand, Spieler am Zug, Zuggültigkeit, Gruppen/Freiheiten, Gefangennahme, Pass und Wertung
- `MatrixgameGo`: Swing-Oberfläche; beide Farben menschlich steuerbar; legale Felder werden visuell hervorgehoben
- Engine und UI sind getrennt, damit Suchagenten später dieselbe Engine nutzen können.

## Verifikation
11 Assertions bestanden: Startspieler, legaler erster Zug, besetztes Feld, Zugwechsel, einzelner Pass, doppelter Pass, neutrale Startposition, Gruppenfreiheiten, einfacher Ein-Steine-Fang, neutrale Gebietsinitialisierung und 4×4-Unterstützung.

## Bewusste Grenzen
Noch keine Markierung toter Steine nach Spielende, keine Rücknahme/Zugliste, kein Bot und keine Alpha-Beta-Suche. Die vereinfachte Flächenwertung ist keine vollständige Implementierung sämtlicher Go-Turnierregeln.

## Nächste Schritte
1. Tests für Selbstmord, Mehrfachfang, Superko und Gebietszuordnung.
2. Zugprotokoll und Undo.
3. Vollständiger legaler Zuggenerator als stabile Agenten-Schnittstelle.
4. 3×3 Minimax (vollständige Suche, sofern Suchraum und Regeln dies zulassen).
5. 4×4 Alpha-Beta mit Tiefenlimit und transparenter Evaluierungsfunktion.
6. MCTS und AlphaZero-Lernschleife erst nach stabiler Regelbasis.

**Lernbrücke:** Tic-Tac-Toe Minimax → Go-Regelkern → legal moves → Zustandsbaum → Evaluation → Alpha-Beta → MCTS / Self-Play.
