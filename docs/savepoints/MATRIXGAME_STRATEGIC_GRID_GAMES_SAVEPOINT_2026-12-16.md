# Savepoint — Matrixgame Strategic Grid Games

**Datum:** 16.12.2026  
**Savepoint-Branch:** `savepoint/strategic-grid-games-2026-12-16`  
**Basis-Branch:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Repository:** `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`  
**Leitprinzip:** Preserve → Recover → Verify → Improve → Evolve

## 1. Zweck dieses Savepoints

Dieser Stand hält erstmals eine praktisch spielbare, eigenständig entwickelte Go-artige Engine samt mehreren Suchverfahren und experimentierbaren KI-Profilen fest. Er soll künftig der gemeinsame technische Ausgangspunkt für strategische Grid Games, weitere Topologien, Mehrspieler-Varianten, Lernverfahren und den geplanten Infinity-Layer-Editor sein.

**Dieser Savepoint ist eine Bestandsaufnahme und Architekturgrundlage, keine Behauptung, dass alle Visionen bereits implementiert sind.**

## 2. Nachgewiesene Basis

Das Modul `modules/matrixgame-go/` enthält:

- Java-Quelltext: `src/MatrixgameGo.java`
- Eclipse-Projektdateien: `.project`, `.classpath`
- Windows-Build-, Start- und Testskripte
- Dokumentation und versionierte Beispielprofile
- Die separat ausgelieferte Eclipse-ZIP und ausführbare JAR befinden sich in der zugehörigen ChatGPT-Übergabe; die GitHub-Quelle und Skripte sind im Branch versioniert.

### Spielmechanik
- Rechteckige Bretter von 2×2 bis 19×19 und einstellbares Komi.
- Mensch gegen Mensch, Mensch gegen KI mit wählbarer Farbe sowie KI gegen KI.
- Abwechselnde Züge, Gruppen/Freiheiten, Gefangennahme, Selbstmordverbot, Positions-Superko und Passen.
- Zwei aufeinanderfolgende Pässe beenden eine Partie.
- Vereinfachte Matrixgame-Flächenwertung: eigene Steine plus eindeutig kontrollierte leere Regionen; umkämpfte Bereiche bleiben neutral.

### Such- und Agentenarchitektur
- Skalares Minimax ohne Beschneidung.
- Minimax mit Alpha-Beta-Pruning.
- MaxN mit getrennten Nutzenwerten für Schwarz und Weiß.
- Iterative Tiefensuche, Zeit-/Tiefenbudget und Laufzeitanalyse.
- Unabhängige Gewichte und Eröffnungsrichtlinien für Schwarz und Weiß.
- 4×4-Eröffnungshypothese: zentraler erster Zug, diagonal gegenüberliegender zweiter Zug; mit Tiefen-3-Tests für Alpha-Beta und MaxN abgesichert.
- Hin-/Rückrunden-Turnier mit Farbtausch und CSV-Export.

Der letzte dokumentierte Stand weist **54 bestandene Selbsttest-Assertions** aus. Das ist ein guter Regressionstest, aber noch kein vollständiger Beweis für alle Go-Regeln oder für strategische Überlegenheit.

## 3. Bewusste Grenzen

Noch nicht umgesetzt oder vollständig validiert:

- Nicht-rechteckige, beliebige Graph-Topologien und ein wachsendes 2×2-Kachel-/Infinity-Grid.
- Mehr als zwei Spieler/Farben.
- Vollständige offizielle Turnier-Go-Regeln einschließlich Vereinbarung toter Steine.
- Undo und vollständiges Zugprotokoll in der Oberfläche.
- Umfassende Ko-/Superko- und Mehrfachfang-Testkorpora.
- Transposition Table und weitergehende Zugordnung.
- MCTS, neuronale Policy-/Value-Netze, Self-Play-Training und AlphaZero.
- Gepaarte Turniere aus festen Zwischenpositionen und mit vielen Seeds; der aktuelle Basis-Turniermodus startet aus der Anfangsstellung.

Die Evaluierungsgewichte und die Zentrumseröffnung sind **experimentelle Matrixgame-Hypothesen**, keine universellen Go-Gesetze. Eine zeit- oder tiefenbegrenzte Suche liefert den besten gefundenen Zug unter Modell, Heuristik und Budget – nicht automatisch den mathematisch optimalen Zug.

## 4. Nächste Architekturentscheidung

Der nächste Schritt ist kein weiterer Sonderfall in `MatrixgameGo.java`. Wir spezifizieren ein gemeinsames Spielmodell:

`GameSpec → Topology → State → LegalActions → Transition → Score/Reward → Agent → Search → EpisodeRecord`

Ein rechteckiges Go-Brett ist ein Graph mit regelmäßigen Nachbarschaften. Ein unregelmäßiges Spielfeld ist ein Graph mit frei definierter Punktmenge und Kanten. Die Geometrie kann Koordinaten für die Darstellung liefern, aber die Regeln verwenden die explizite Nachbarschaft.

### 2×2 Infinity Grid
Das Infinity-Konzept wird als erweiterbare 2D-Gittertopologie modelliert, die aus 2×2-Kacheln besteht. Die aktive Spielfläche kann bei Bedarf wachsen. Eine einzelne Partie braucht trotzdem eine endliche Begrenzung – etwa Zugbudget, aktive Region, Zeitlimit oder terminale Zielbedingung –, damit Gebietswertung und Spielende wohldefiniert bleiben.

### Mehrspieler
Die spätere Verallgemeinerung erhält einen Nutzenvektor `(U₁, …, Uₙ)`. MaxN wählt an jedem Knoten die Aktion, die den Nutzen des gerade entscheidenden Spielers maximiert. Klassisches Alpha-Beta bleibt für das übliche Zwei-Spieler-Nullsummenmodell passend; es lässt sich nicht einfach unverändert auf beliebige Mehrspieler-Nutzenvektoren übertragen.

## 5. Wiederverwendung statt neuer Projektinseln

Die vorhandenen Projekte bleiben eigenständig. Sie werden über Adapter an gemeinsame Datenverträge angeschlossen:

- Matrixgame Go / Java: erster konkreter Engine-Adapter.
- Tic-Tac-Toe: Referenz für vollständige Minimax-Lösung in einem kleinen Spielbaum.
- Frühere Matrixgame-Ludii-Unterlagen: möglicher Adapter-Kandidat; aktuelle API und damaligen Code vor Verwendung erneut prüfen.
- Lumini, Physik-/Gravitationssimulationen und weitere Grid Games: eigene Domänenadapter, keine Vermischung mit Go-Regeln.
- Infinity-Layer-Editor: späterer Visualisierungs- und Orchestrierungsraum für Spieldefinitionen, Ebenen, Agenten, Ergebnisse und Quests.

Die historische Ludii-Bridge-Dokumentation zeigt bereits eine Paketidee mit `matrixgame.core`, `matrixgame.ludii`, `lumini`, `physics` und `gamification`. Das ist ein wiederauffindbarer Entwurf, aber kein Beleg für eine heute funktionsfähige Live-Ludii-Verbindung.

## 6. Wissenschaftliche Arbeitsweise

Jede Strategieänderung durchläuft denselben kleinen Kreislauf:

1. Hypothese und erwartete Wirkung dokumentieren.
2. Gewichtung/Policy mit Seed und Versionskennung speichern.
3. Gegen eine feste Baseline testen.
4. Farben/Sitzpositionen tauschen und mehrere Positionen/Seeds nutzen.
5. Ergebnis, Punktedifferenz, Rechenzeit, Knoten und Suchvollständigkeit erfassen.
6. Nur reproduzierbare Verbesserungen übernehmen; andernfalls zurückrollen.

Bei winzigen Brettern werden nach Möglichkeit exakte Referenzlösungen erzeugt. Größere Bretter erhalten begrenzte Suche und explizit als heuristisch gekennzeichnete Ergebnisse.

## 7. AlphaZero-Didaktik — noch offene Ausbaustufen

1. **Regel- und Zustandskern:** kleine, vollständig testbare Topologien.
2. **Exakte Suche:** Minimax/Alpha-Beta als Baselines und Referenzdaten.
3. **MCTS:** Simulationen, UCT/PUCT und Vergleich mit Minimax.
4. **Self-Play:** Zustände, Suchverteilungen und Endergebnisse reproduzierbar speichern.
5. **Policy/Value:** neuronales Netz für Zugverteilung und Zustandswert.
6. **Trainingsschleife:** Self-Play → Training → Checkpoint → Turnier gegen Baselines → Promotion oder Rollback.

Das aktuelle Programm ist noch kein AlphaZero-System. Es schafft eine passende Umgebung, in der diese Schritte nacheinander und messbar erforscht werden können.

## 8. Akzeptanzkriterien für künftige Erweiterungen

Eine Erweiterung gilt erst als integriert, wenn:
- das Regelwerk und das Ziel explizit spezifiziert sind;
- legale Aktionen und Zustandsübergänge automatisiert getestet sind;
- ein menschlich spielbarer/prüfbarer Modus oder ein Replay existiert;
- Agenten und Evaluierungen dieselbe Engine verwenden;
- Suchbudget und Ergebnis nachvollziehbar protokolliert werden;
- die bestehenden Tests und Module unverändert weiter funktionieren.

## 9. Projektstatus und Savepoint

- Der Java-Quelltext ist im Go-Feature-Zweig unter `modules/matrixgame-go/src/MatrixgameGo.java` eingecheckt.
- Build-/Testskripte, Eclipse-Metadaten, README und Beispielprofile liegen ebenfalls im Repository.
- Dieser Savepoint-Zweig basiert auf dem zuletzt geprüften Go-Feature-Zweig.
- `main` wird nicht verändert.
- Dokumentierter persönlicher Lern-XP-Stand: **361 XP**. Reine technische Implementierungsarbeit wird nicht als persönliche Spielleistung verbucht.

**Nächste aktive Quest:** Strategic Game Core v0.1 — Graph-Topologie und gemeinsame Zustands-/Aktionsschnittstellen definieren, danach einen kleinen nicht-rechteckigen Zwei-Spieler-Testfall aufsetzen.
