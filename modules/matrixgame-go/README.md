# Matrixgame Go — Regel- und Visualisierungsprototyp

Java 17+, keine externen Bibliotheken. Swing-Oberfläche, zwei menschliche Spieler, Brettgrößen 3×3 und 4×4.

## Regeln
- Schwarz beginnt; danach wechseln Schwarz und Weiß nach jedem legalen Zug.
- Nach dem Setzen werden benachbarte gegnerische Gruppen ohne Freiheiten entfernt.
- Selbstmordzüge sind illegal.
- Positions-Superko verhindert das erneute Erreichen einer bereits gesehenen Brettposition.
- Passen ist jederzeit möglich; zwei aufeinanderfolgende Pässe beenden die Partie.
- Wertung: Steine plus leere Gebiete, die ausschließlich an eine Farbe grenzen. Neutrale Gebiete zählen nicht. Weiß erhält 0,5 Komi.

## Grenzen dieser ersten Version
Noch keine Markierung/Entfernung vereinbarter toter Steine nach zwei Pässen, keine vollständige Turnierregel-Implementierung, kein Bot. Die Wertung ist eine vereinfachte Area-Scoring-Variante. Komi ist zentral konfiguriert.

## Start und Tests
Windows: `run-matrixgame-go.bat`
Tests: `java -jar MatrixgameGo.jar --self-test`

Die Engine ist unabhängig von Swing und als Grundlage für Suchagenten angelegt. Aktuell bestehen 11 Selbsttest-Assertions einschließlich eines realen Ein-Steine-Fangs. Die Tests sind ein erster Regeltest, kein Beweis vollständiger Go-Korrektheit.

## Roadmap
1. Regeltests: Suizid, Mehrstein-Gruppen, Mehrfachfang, Superko und Gebietswertung.
2. Zugliste und Rücknahme.
3. Vollständiger Legal-Move-Generator und Zustandskopie.
4. 3×3 Minimax mit vollständiger Suche und Knotenanzeige.
5. 4×4 Alpha-Beta mit Tiefenlimit, Zugordnung und Transposition Table.
6. MCTS / AlphaZero-Didaktik: Policy, Value, Self-Play und Trainingsdaten.

Prinzip: Preserve → Recover → Verify → Improve → Evolve.
