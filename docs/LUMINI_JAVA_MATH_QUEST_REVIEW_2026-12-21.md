# Java-LUMINI-Math-Quest — Code Review und Didaktik-Plan

**Snapshot geprüft:** 21. Dezember 2026  
**Quelle:** vom Projektautor bereitgestelltes Eclipse-Archiv „Lernen und Training Java für Kollektives KI-Game“  
**Status:** Code-Audit und Verbesserungsvorschlag; noch keine Integration des Java-Projekts in den Matrixgame-Hauptcode  
**Epistemische Kennzeichnung:** CODE OBSERVATION / TEST RESULT / DESIGN PROPOSAL / OPEN

## 1. Kurzbefund

Der ZIP-Snapshot enthält 14 Java-Quelldateien im Paket `ordner1`, dazu kompilierte Klassen, ältere Archivstände und ein eingebettetes Git-Verzeichnis. Die Projekte decken mehrere Lernformen ab: Zahlensysteme und New-LUMINI, algebraische und physikalische Gleichungen, Boolesche Logik, Black-Box-Reverse-Engineering, Go, Tic-Tac-Toe, Karten-Merken und Morsecode.

Die vorhandenen Klassen sind kein einheitlicher, bereits integrierter Lern- oder Multiplayer-Dienst. Sie sind eigenständige Lernspiele und Prototypen. Genau das ist eine gute Grundlage für einen Adapter-Ansatz: bestehende Spiele erhalten portable Lernziele, Eingaben, Ergebnisse und Nachweise, ohne ihre jeweilige Spiellogik zu ersetzen.

## 2. Verifizierte Tests des bereitgestellten Snapshots

Die folgenden Tests wurden lokal mit OpenJDK 21 ausgeführt:

| Komponente | Ergebnis | Geprüfter Umfang |
|---|---:|---|
| `LuminiTranslatorSelfTest` | 3/3 | eindeutiges Alphabet, Text-Roundtrip, New-LUMINI-Zahlen-Roundtrip für Basen 2–10 und Werte 0–500 |
| `EquationTruthBridge` | 24/24 | algebraische Umformungen, Zahlenbeispiele, SI-Dimensionen und benannte Gültigkeitsbedingungen |
| `MatrixgameGo --self-test` | 54 Assertions | interne Engine- und Suchtests |

Die Ergebnisse sind Softwaretests dieses Snapshots. Sie belegen weder eine vollständige wissenschaftliche Validierung noch die Fehlerfreiheit aller Klassen.

Die Klassen `MatheFürLumini`, `MatheFuerInformatiker` und `Morse3` hängen von der ACM-Bibliothek ab. Die Eclipse-Konfiguration verweist auf einen lokalen absoluten Pfad `C:/Users/Andreas/OneDrive/Dokumente/acm.jar` und auf JavaSE-22. Diese lokale Abhängigkeit ist in einer sauberen Umgebung nicht vorhanden. Daher konnte ich diese ACM-Programme hier nicht vollständig bauen oder interaktiv ausführen. Ihr Quellcode wurde statisch geprüft.

## 3. Wichtigster Befund: MatheFürLumini braucht einen verlässlichen Aufgaben-Dispatcher

In `MatheFürLumini.java` sind im aktiven Frageschleifenbereich derzeit drei Aufgabentypen eingeschaltet:

1. Ganzzahl aus Basis 10 in eine konventionelle Basis 2–20 umwandeln.
2. Ganzzahl in eine New-LUMINI-Zahl mit Basis 2–10 umwandeln.
3. Ganzzahl in eine New-LUMINI-Zahl mit Basis 2 umwandeln.

Die Spielschleife wartet auf zehn richtige Aufgaben. Jeder der drei Aufgabentypen wird nach einer richtigen Antwort über sein `q[]`-Flag gesperrt. Die Flags werden nur durch ein seltenes Zufallsereignis zurückgesetzt: Die gezogene Frage muss 0 sein und ein weiterer Zufallswert muss größer als 0,9 sein. Bei gleichverteilten Zufallswerten entspricht das ungefähr einem Reset-Ereignis je 2.000 Schleifendurchläufen.

**Folge:** Nach dem Lösen der drei aktiven Typen läuft die Schleife weiter, ohne eine normale neue Aufgabe anbieten zu können, bis ein zufälliger Reset eintritt. Das ist unvorhersehbarer Programmfluss und kann CPU-Zeit verbrauchen. Es ist kein Indikator für die mathematische Leistungsfähigkeit des Lernenden.

Zusätzlich sind die Zählziele nicht zentral definiert: Die Schleife verwendet `counter < 10`, während die spätere Level-Entscheidung `richtig + startLeben` mit `level * 10` vergleicht. Die Zeitüberschreitung wird in der Schleife wiederholt geprüft und kann mehrmals ausgegeben werden, bevor die Bonusleben aufgebraucht sind.

### Empfohlene Korrektur

- Aktive Aufgabentypen in einer expliziten Aufgabenliste registrieren.
- Eine Aufgabe direkt aus den aktuell verfügbaren Typen auswählen – nicht über 200 mögliche Zufalls-IDs, von denen die meisten deaktiviert sind.
- Wenn ein Durchlauf abgeschlossen ist, diesen explizit beenden oder eine klar definierte Wiederholungsrunde starten.
- `counter`, `richtig`, Leben, Zeit und Level-Fortschritt als getrennte Größen führen.
- Einen Seed und eine Aufgaben-ID ausgeben, damit jeder Lauf reproduzierbar ist.
- Zeit zunächst als optionale Information behandeln. Verständnis, korrekte Herleitung und Transfer sind die Kernziele.
- Falsche Antworten sollen eine Erklärung und eine passende nächste Übung auslösen; nicht alle Lernenden sollten bei einem Fehler sofort aus der Runde fallen.

## 4. New-LUMINI: die didaktische Kernregel explizit zeigen

Die bereitgestellten Implementierungen verwenden eine längenbasierte Zählweise. Für eine Basis (b) werden zunächst alle Codes der Länge 1 vergeben. Danach folgen alle Codes der Länge 2, dann Länge 3 usw.

Für einen Code der Länge (L) ist der Offset:

`offset(L,b) = b + b² + ... + b^(L-1)`

Die Zahl wird nach Abzug dieses Offsets als normale Basis-(b)-Zahl mit genau (L) Ziffern dargestellt (bei Bedarf links mit Nullen aufgefüllt). Für negative Werte und Randwerte wie `Integer.MIN_VALUE` sind gesonderte, getestete Regeln erforderlich; die älteren `int`-Hilfsmethoden haben hier noch keine robuste Überlaufbehandlung.

**Beispiel, Basis 3:**

- Ein-Ziffern-Codes: `0, 1, 2` repräsentieren die Dezimalwerte 0, 1, 2.
- Zwei-Ziffern-Codes beginnen bei Dezimalwert 3: `00, 01, 02, 10, 11, 12, 20, 21, 22`.
- Dezimal 8: Offset 3; Rest (8-3=5); (5_{10}=12_3). Daher lautet die New-LUMINI-Darstellung `12`.

Die moderne `LuminiTranslatorGame`-Klasse enthält bereits Hin- und Rückumwandlung sowie Basenvalidierung 2–10. Diese Klasse sollte als testbare Referenz dienen. Die ältere ACM-Spieloberfläche sollte nicht eine zweite, abweichende Umrechnungslogik pflegen.

## 5. Weitere Code-Review-Funde

- `EquationTruthBridge` ist ein guter didaktischer Baustein: Sie trennt algebraische Umformung, numerischen Test, Dimensionsprüfung und physikalische Gültigkeitsbedingungen. Die Ausgabe sagt ausdrücklich, dass einige Zahlenbeispiele keinen allgemeinen Beweis darstellen.
- `MatrixgameLogicLab` verbindet Aufgaben, schrittweise Ausgabe und XP. Diese Form des sichtbaren Denkwegs kann in das Mathematiktraining übertragen werden.
- `MatrixgameGo` besitzt eine nichttriviale Spiel- und Suchlogik mit 54 bestandenen Selbsttest-Assertions.
- `MatrixgameEngine` und `MatrixgameLevelGenerator` bieten ein Black-Box-Reverse-Engineering-Spiel. Beide liefern bei Division durch null derzeit stillschweigend den linken Operanden zurück; solche Fälle sollten aus der Generierung ausgeschlossen oder als ungültige Messung ausgewiesen werden.
- In `MatrixgameEngine` wird `NOT` als möglicher Eintrag einer binären Operationsliste geführt, obwohl die Implementierung unär ist und den rechten Operanden ignoriert. Operationstypen sollten ihre Stelligkeit deklarieren.
- `MatrixgameLevelGenerator` verwendet standardmäßig einen zeitabhängigen Seed, gibt in der Kopfzeile und im CSV-Protokoll aber den Wert 0 aus. Damit ist der angezeigte Seed nicht reproduzierbar. Tatsächlich verwendeter Seed sollte einmal erzeugt, ausgegeben und gespeichert werden.
- `MatrixgameTicTacToe`, `KartenMerkerGame` und `Morse3` sind mögliche spätere Lernmodule. Eine Integration sollte erst nach Prüfung ihrer Startbarkeit, Bedienbarkeit und Tests erfolgen.

## 6. Didaktik: ein kurzer, adaptiver Lernloop

Bestehende Lernquest-Dokumentation und Forschung legen nahe, Lernfortschritt nicht nur als Punktzahl oder Antworttempo zu behandeln. Eine Metaanalyse zum Mathematiklernen fand einen kleinen bis mittleren Vorteil verteilter Übung gegenüber geballter Übung; die Befunde zum reinen Abruftraining in Mathematik waren dort weniger eindeutig. Eine neuere Metaanalyse für authentische Schulklassen fand positive mittlere Effekte für Abruf-, verteilte und verschachtelte Übung, jedoch abhängig von Aufgabentyp, Feedback und Lernkontext.

Daraus folgt ein prüfbarer Entwurf – keine Garantie für jede Person:

1. **Orientieren:** eine knappe Regel, ein Symbol oder ein Mini-Beispiel.
2. **Versuchen:** genau eine überschaubare Aufgabe.
3. **Rückmeldung:** richtig/falsch plus der konkrete Rechenschritt, an dem die Antwort hängt.
4. **Verstehen:** Lernende erklären kurz die Regel oder wählen den entscheidenden Zwischenschritt.
5. **Transfer:** eine ähnliche Aufgabe mit anderer Basis, Zahl oder Darstellung.
6. **Wiederholen:** denselben Kompetenzpunkt nach einer Pause erneut prüfen.
7. **Verbessern:** die verständlichste Erklärung oder den besten Hinweis als versionierten Lernartefakt sichern.

Fehlerkategorien für New-LUMINI sollten mindestens unterscheiden: falsche Basisumwandlung, Offset vergessen, Ziffern vertauscht, führende Null vergessen, Länge falsch bestimmt, Vorzeichenfehler und ungültige Ziffer. Der nächste Hinweis richtet sich nach dem Fehlertyp.

### Messgrößen ohne Leistungsdruck

Für einen freiwilligen lokalen Lernlauf können getrennt protokolliert werden:

- Aufgaben-ID und Kompetenzziel
- Schwierigkeit, Basis, Seed und generierte Eingabe
- Antwort korrekt/inkorrekt
- Fehlertyp und verwendete Hilfestufe
- Zeit nur als optionale Kontextgröße
- kurze Selbsteinschätzung: Verständlichkeit und Anstrengung
- Ergebnis einer späteren Wiederholungsaufgabe

Diese Daten sind Lernprozessdaten, keine Diagnose, kein Intelligenzmaß und kein medizinischer Wirksamkeitsnachweis. Persönliche Verläufe bleiben standardmäßig lokal und privat. Ein öffentlicher Highscore darf nur freiwillige, ausdrücklich freigegebene Spieldaten enthalten.

## 7. Anschluss an die vorhandene Matrixgame-Architektur

Keine zweite Formel-Engine, kein zweites Quest-Schema und keine zweite Canvas-Engine erstellen.

Vorhandene Bausteine wiederverwenden:

- LUMINI Formula Compiler und `lumini-model-ir.schema.json` für formalisierte mathematische Modelle und Einheitenprüfungen.
- Vorhandene `game-state.schema.json`, `game-state.example.json` und `engine.js` für den bestehenden Prototyp-Spielzustand.
- WorldSnapshot / RunManifest für reproduzierbare Spiel- und Simulationsläufe.
- Learning Quests and Responsible Gamification als bestehende Designgrundlage.
- Q279 für die erste gemeinsame, reproduzierbare Spielwelt.
- Q283 für deklarative Mini-Game-Blöcke und portable Spielpakete.
- Q162 für freiwillige Zusammenarbeit, portable Projektpakete und menschlich freigegebene Kommunikation.

Ein späterer Java-Adapter sollte zunächst nur eine kleine Grenze definieren: `generateTask(seed, skill)`, `evaluateAnswer(task, answer)`, `explainResult(task, answer)` und `exportRun()`. Vor dem Festlegen eines neuen Datenvertrags ist zu prüfen, ob die existierenden Snapshot-, Quest- und Evidence-Schemata diese Informationen bereits abdecken.

## 8. Plattform-Brücke: zuerst Links und offene Formate, dann APIs

| Plattform | Geeigneter Anschluss | Einschränkung / nächster Prüfschritt |
|---|---|---|
| CheckiO | Python-/TypeScript-Coding-Missionen; zunächst kuratierte Quest-Links und manuelle Reflexion | API-/Kontodatenzugriff nicht voraussetzen; Authentifizierung und Nutzungsbedingungen prüfen |
| CodeCombat | offenes Spiel-Repository und möglicher Vergleich von Missions-/Feedbackdesign | Spiel-Level sind laut Repository nicht Open Source; Partner-API benötigt Zugangsdaten |
| Lichess | offene Puzzle-Daten, dokumentierte API, Schachpuzzles und Studien | API-Regeln, Lizenz und Rate Limits respektieren; zunächst Puzzle-Metadaten/Links verwenden |
| Online-Go / OGS | Go-Partien, Tsumego, REST- und Realtime-API; öffentliches Frontend und Goban-Projekte | API und Lizenz der konkreten Komponenten prüfen; keine ungeprüfte Übernahme des Frontends |
| Bernhard Gaul | Gedächtnis-, Logik- und Reaktionsspiele als externe Übungslinks | In der ersten Recherche keine dokumentierte öffentliche API gefunden; daher Linkkatalog statt Scraping |
| NeuroNation | Vergleich von kognitivem Trainingsdesign; offizielle Gruppenangebote nennen Berichte/Export von Trainingsdaten | Keine allgemein zugängliche Entwickler-API bestätigt; persönliche Trainingsdaten nicht ohne ausdrückliche Einwilligung übertragen |

Die erste Integrationsstufe sollte ein kuratierter Katalog aus Plattform, Lernziel, Link, Lizenz-/API-Status, Datenminimierung und Prüfdatum sein. Ein externer Dienst wird erst dann technisch verbunden, wenn der konkrete API-Vertrag und die erforderliche Nutzerzustimmung geklärt sind.

## 9. Rollen für freiwillige Mitwirkende

Eine Person kann ohne Zugang zu privaten Daten oder Schreibrechten beitragen:

- **Playtester:** eine kurze Quest spielen, unklare Instruktionen markieren.
- **Didaktik-Reviewer:** einen Hinweis oder eine Musterlösung auf Verständlichkeit prüfen.
- **Game-Connector:** ein öffentliches Lernspiel mit Lizenz- und Schnittstellenstatus in den Linkkatalog aufnehmen.
- **Accessibility-Reviewer:** Tastaturbedienung, Lesbarkeit und Pausenfähigkeit testen.
- **Independent Verifier:** eine Umwandlung oder ein Ergebnis unabhängig nachrechnen.

Mitwirkung ist freiwillig und auf eine klar begrenzte Aufgabe beschränkt. Keine Person wird ohne Einwilligung als Mitwirkende geführt, kontaktiert, zu einer Teilnahme gedrängt oder in einem öffentlichen Repository mit privaten Umständen beschrieben.

## 10. Umsetzung in kleinen Schritten

**M0 — Reproduzierbarer Ausgangspunkt**
- ACM-Abhängigkeit deklarieren oder durch eine saubere Build-Konfiguration ersetzen.
- Standalone-Tests und Aufgaben-Engine ohne ACM ausführbar halten.
- Snapshot, Java-Version, Build-Anleitung und Testbefehle dokumentieren.

**M1 — LUMINI-Quest stabilisieren**
- Aufgaben-Dispatcher statt Zufalls-ID-Schleife.
- Seed, Task-ID, Zielkompetenz und Basenbereich protokollieren.
- Zehn-Fragen-Ziel, Levelziel, Bonusleben und Zeit sauber trennen.
- Randfälle einschließlich negativer Zahlen, Basisgrenzen und Überlauf testen.

**M2 — Didaktik-Feedback**
- Fehlerkategorien und gestufte Hinweise ergänzen.
- Eine kurze Transferaufgabe pro Kompetenzpunkt.
- Wiederholungsaufgabe nach Abstand ohne Streak- oder Abbruchstrafe.

**M3 — Portable Schnittstelle**
- Bestehende Schemas und Snapshot-/RunManifest-Verträge auf Wiederverwendung prüfen.
- Erst danach einen minimalen Java-Adapter und eine Beispiel-Quest hinzufügen.

**M4 — Plattform- und Kollaborationsbrücke**
- Öffentlichen Linkkatalog starten.
- Ein oder zwei Plattformen mit erlaubtem API-/Exportweg pilotieren.
- freiwillige Playtests und unabhängige Didaktikreviews durchführen.

## 11. Quellen und Referenzen

### Matrixgame-Projekt
- [LUMINI Formula Compiler MVP](LUMINI_FORMULA_COMPILER_MVP_2026-11-23.md)
- [Learning Quests and Responsible Gamification](LEARNING_QUESTS_AND_GAMIFICATION.md)
- [Development Orchestration and Continuity](DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md)
- [Q279 — First playable shared Matrixgame world](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/279)
- [Q283 — Declarative mini-game block editor](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/283)
- [Q162 — Vision portability and voluntary collaboration](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/162)

### Externe Lern- und Spielplattformen
- [CheckiO — Python and TypeScript coding games](https://checkio.org/)
- [CheckiO CLI client](https://github.com/CheckiO/checkio-client)
- [CodeCombat source and API notes](https://github.com/codecombat/codecombat)
- [Lichess API documentation](https://lichess-org.github.io/api/)
- [Lichess open-source project](https://lichess.org/source)
- [Online-Go developer resources](https://docs.online-go.com/)
- [Online-Go source repositories](https://github.com/online-go)
- [Bernhard Gaul — Gehirnjogging und Online-Spiele](https://bernhard-gaul.de/index.shtml)
- [NeuroNation — group training reports](https://www.neuronation.com/lp/corp/?lang=en)

### Lernforschung
- Murray, Horner & Göbel (2025), *A Meta-analytic Review of the Effectiveness of Spacing and Retrieval Practice for Mathematics Learning*, Educational Psychology Review 37, Article 75. [DOI: 10.1007/s10648-025-10035-1](https://doi.org/10.1007/s10648-025-10035-1)
- Camp et al. (2026), *A Meta-Analysis of the Effectiveness and Boundary Conditions of Retrieval Practice, Distributed Practice, and Interleaved Practice in Authentic School Classrooms*. [Springer article](https://link.springer.com/article/10.1007/s10648-026-10225-5)

---

**Leitprinzip:** Make the game better than the players found it. Ein guter Lernloop macht nicht den Menschen zum Problem, wenn der Programmfluss stockt. Er macht den nächsten Schritt verständlicher, testbarer und leichter wiederholbar.
