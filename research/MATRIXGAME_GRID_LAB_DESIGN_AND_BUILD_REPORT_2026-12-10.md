# Matrixgame Grid Lab — Build- und Entwicklungsbericht

**Datum:** 10. Dezember 2026  
**Status:** ausführbarer Prototyp, Java-11-kompatibel, Modelltests bestanden  
**Repository:** `andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit`

## 1. Ziel des Entwicklungsschritts

Der bestehende Boulder-Dash-Quest-Prototyp wird um eine eigenständige, didaktisch bedienbare 2D-Grid-Werkstatt erweitert. Ziel ist ein kleiner, direkt in Eclipse startbarer Baustein, auf dem Editor, Physik, Quests und Agenten schrittweise zusammengeführt werden können, ohne die bestehende Matrixgame-Architektur zu ersetzen.

## 2. Recherche im vorhandenen Repository

Die Quellcode-Sichtung ergab mehrere passende Vorarbeiten:

| Bestehender Baustein | Vorhandene Eigenschaften | Übertragbares Muster |
|---|---|---|
| `src/main/java/de/matrixgame/ui/MatrixGameUI.java` | Swing-Fenster, Canvas-Panel, Steuerleiste, Info-Panel, Zoom, Kamera, Auswahl | UI-Aufteilung, 2D-Kamera, Eingabemuster |
| `BasisUnitFightSim230920260242VollBasis` | Zoom/Pan, Auswahlrahmen, Einheiteninspektor, taktische Move-/Focus-Befehle | Interaktion im 2D-Raum |
| `src/main/java/de/matrixgame/collective/GameEnvironment.java` | diskrete 2D-Umgebung, Ressourcenkarte und Agenteninteraktionen | Grid- und Weltmodell |
| `src/main/java/de/matrixgame/collective/CollectiveAgent.java` | Energie, Aufmerksamkeit, Stress, Motivation sowie MOVE/EAT/SHARE/WARN/ATTACK/REST | künftiges Agentenprofil und HUD-Metriken |
| `src/main/java/de/matrixgame/collective/AgentGenome.java` | Strategieparameter, Mutation und Vererbung | spätere Evolutions-Experimente |
| `src/main/java/de/matrixgame/game/QuestSystem.java` | Quests, Achievements und Belohnungen | spätere Integration des Lernfortschritts |
| `src/main/java/de/matrixgame/game/DecisionTree.java` | regelbasierte Entscheidungszweige | spätere, erklärbare Agentenregeln |

**Architekturgrenze:** Diese Module sind in diesem Build noch nicht direkt verdrahtet. Die bestehende `MatrixGameUI` arbeitet mit der 3D-orientierten `Unit`-/Physik-Simulation und ist kein fertiger Tile-Editor. Das neue Grid Lab besitzt deshalb zunächst ein eigenes, kleines `GridModel`. Die Wiederverwendung ist konzeptionell und auf UI-/Didaktikmuster beschränkt; eine echte Adapterintegration folgt separat.

## 3. Implementierter Umfang

Neue Datei: `examples/java/MatrixgameGridLab.java` (eine Java-Datei, ausschließlich Java-Standardbibliothek).

- 24×16-Startlevel mit geschlossener Außenbegrenzung und mehreren Korridoren.
- 2D-Canvas mit Wand-, Erde-, Leer-, Fels-, Kristall-, Spieler- und Ausgangsfeldern.
- Editor- und Spielmodus; Werkzeuge zum Platzieren und Verschieben der Objekte.
- Zoom über Mausrad oder Buttons; Kamera-Panning mit gedrückter rechter Maustaste.
- Pfeiltasten/WASD, Warten, Neustart und Moduswechsel.
- Erde wird beim Betreten gegraben; Felsen sind horizontal schiebbar und fallen maximal eine Zelle pro Zug.
- Ein Fels direkt über dem Spieler löst Game Over aus, wenn der Spieler darunter tritt.
- Kristalle bringen 100 Punkte; das Erreichen des Ausgangs gibt 250 Bonuspunkte.
- Kristallziel ist über `Ziel −` und `Ziel +` einstellbar.
- `.mgrid`-Speichern und -Laden, inklusive variabler Grid-Größe (5×5 bis 80×60).
- Didaktischer Inspektor mit Questziel, Regeln, Status, Agentenprinzip und Zellinformation.
- Einzelschritt- und Auto-Agent.

## 4. Agentenlogik

Der Baseline-Agent verwendet **Breadth-First Search (BFS / Breitensuche)**. Er wählt den nächstgelegenen erreichbaren Kristall, danach den Ausgang. Wände, Felsen und Zellen direkt unter einem Felsen gelten als blockiert bzw. gefährlich. Die Bewegungsreihenfolge ist fest definiert; dadurch ist das Verhalten reproduzierbar.

Das ist ein nachvollziehbarer Pfadfinder, kein trainiertes Modell. Er plant nicht, Felsen zu schieben, keine rollenden Steine oder komplexe Mehrzielstrategien. Die Gefahrenzellen verhindern einen konkreten Fehler: Ein rein geometrisch kürzester Pfad könnte direkt unter einen Felsen führen.

## 5. Verifikation

Kompilierbefehl:

```bash
javac --release 11 -encoding UTF-8 -Xlint:all -Werror MatrixgameGridLab.java
```

Ergebnis: erfolgreich, ohne Warnungen. Die erzeugten Klassen verwenden Java-11-Bytecode (Class-File-Version 55).

Selbsttest:

```bash
java -Djava.awt.headless=true MatrixgameGridLab --self-test
```

**22/22 Tests bestanden.** Abgedeckt sind Standardlevel, Startpositionen, Randbegrenzung, Editorplatzierung, eindeutige Spielerposition, Graben, Kristallwertung, Felsenschieben, blockiertes Schieben, Ausgangssperre, Siegbedingung, Speicher-/Laderoundtrip, Speichern nach dem Sieg, variable Grid-Größe, fehlerhafte Leveldateien, BFS-Pfad, Agentenschritt, Fels-Gefahrenzonen, Schwerkraft und ein vollständiger Agentenlauf des Standardlevels bis zum Sieg.

Die Swing-Oberfläche selbst wurde nicht in einer interaktiven Desktop-Sitzung manuell durchgeklickt. Der GUI-Quellcode wurde kompiliert; die Modelllogik wurde headless ausgeführt.

## 6. Start in Eclipse und Windows

- Einfachster Weg: `MatrixgameGridLab.java` in `src` eines Java-Projekts kopieren und **Run As → Java Application** wählen.
- Alternativ das beiliegende `MatrixgameGridLab-Java11.jar` mit `java -jar MatrixgameGridLab-Java11.jar` starten.
- Unter Windows kann `MatrixgameGridLab-Starten.bat` neben dem JAR doppelt angeklickt werden.
- Keine Maven-Konfiguration und keine Drittanbieterbibliothek erforderlich.

## 7. Bekannte Grenzen / ehrliche Statusangabe

- Noch keine Drag-Paint-Funktion, Multi-Select, Undo/Redo oder Level-Katalog.
- Felsen rollen nicht seitlich; Physik ist bewusst nur eine kleine didaktische Baseline.
- Agent kann Felsen nicht verschieben und verwendet kein Lernen/Training.
- `CollectiveAgent`, `AgentGenome`, `QuestSystem`, `DecisionTree`, `MatrixGameCore` und `PhysicsEngine` sind noch nicht angeschlossen.
- Keine Behauptung, dass Modellgewichte geändert wurden. Dauerhafte Projektkontinuität liegt in GitHub-Quellcode, Tests und Dokumentation.

## 8. Empfohlene nächste Schritte

1. Editor-Qualität: Drag-Paint, Radierer, Undo/Redo und Validierung des Levelziels.
2. Physik-Quest: seitliches Abrollen und gezielte Tests für Fall-/Kollisionsregeln.
3. Agenten-Adapter: gemeinsame `GridAgent`-Schnittstelle; zunächst regelbasierter Baseline-Agent und vorhandener `CollectiveAgent` als getrennte Strategien.
4. Didaktik: Anzeige von Energie, Aufmerksamkeit, Stress, Motivation sowie einer kurzen Erklärung jeder Agentenentscheidung.
5. Quest-Integration: Grid-Ziele in das vorhandene Quest-/Belohnungssystem überführen, ohne das aktuelle Mini-Spiel unübersichtlich zu machen.

**Leitprinzip:** Kleine lauffähige Schritte, klare Testbelege, keine Vermischung von implementiert und geplant.
