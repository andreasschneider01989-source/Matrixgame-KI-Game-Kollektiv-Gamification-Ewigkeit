# Die Wissensbrücke — Text Adventure und portable Quest-Schnittstelle

**Stand:** 30. Dezember 2026  
**Quest-ID:** `quest.matrixgame.knowledge-crossroads`  
**Version:** 0.1.0  
**Status:** EXPERIMENTAL — Datenvertrag und Chat-Spielinhalt; noch kein integrierter Runtime-Adapter.

## 1. Warum dieses Format?

Die bestehende Matrixgame-Basis besitzt bereits eine Learning-Quest-Designsprache, eine Research Inbox, ein Evidence-/Knowledge-Node-Modell, `matrixgame_science` und den LUMINI-Formelcompiler. Diese Quest ergänzt keine zweite Engine. Sie definiert einen kleinen, portablen Inhaltstyp, der von verschiedenen Laufzeiten gelesen werden kann.

- `matrixgame-protocol/quest-content.schema.json`: zweisprachiger Quest-Inhalt.
- `matrixgame-protocol/quest-run.schema.json`: datensparsames Run-Manifest.
- `quests/knowledge-crossroads/quest.json`: konkrete Quest mit acht Szenen und DE/EN-Texten.
- Dieser Bericht: Spielregeln, Herkunft, Grenzen und nächste Integration.

Der gemeinsame Nenner ist UTF-8-JSON mit stabilen IDs und JSON Schema Draft 2020-12. Ein Java-, Python- oder TypeScript-Adapter kann denselben Inhalt lesen und anhand desselben Conformance-Fixtures auswerten. **Die Adapter sind noch nicht implementiert.** JSON Schema beschreibt den Vertrag; es ist selbst kein Compiler und kein Spiel-Engine-Code.

## 2. Die Spielwelt

Die sechs bestehenden Zivilisationen bilden ein gemeinsames Forschungsnetz:

| Welt | Beitrag in dieser Quest |
|---|---|
| Aurelia | Wissensarchiv, Concept-IDs, Lernqualität |
| Pelagia | Graphen, Routen und Verbindung zwischen Knoten |
| Solaria | Logik, Mathematik und dimensionsbewusste Rechnungen |
| Sylva | Biologie, Resilienz und sauber begrenzte Analogien |
| Vulkan | Fusion, Energie- und Wärmebilanz, Materialgrenzen |
| Noctis | Evidenzstatus, Unsicherheit und Quellenkritik |

**Handlungsziel:** Ein fehleranfälliges Informationsnetz soll zu einer nachvollziehbaren Wissensbrücke werden. Jede Welt steuert eine überprüfbare Fähigkeit bei. Das ist eine fiktionale Spielkulisse; die wissenschaftlichen Aussagen bleiben an Quellen und Status gebunden.

## 3. Acht Missionen

1. **Aurelia — Index the Archive:** exakte ID-Abfragen passend mit einer HashMap lösen; typische erwartete Kosten und Grenzen erklären.
2. **Pelagia — Connect the Worlds:** Wissensbeziehungen als Graph mit Adjazenzliste modellieren und BFS/DFS einordnen.
3. **Solaria — Open the Logic Gate:** Boolesche UND-Verknüpfung korrekt auswerten.
4. **Solaria — Measure the Model:** `ρ = m / V` mit SI-Einheiten berechnen; die Aufgabe ist ein definiertes Modellbeispiel, keine Messung.
5. **Sylva — Learn from Biology, Keep the Difference:** verteilte Erkennung und Feedback als begrenzte Analogie nutzen; keine Gleichsetzung biologischer und technischer Mechanismen.
6. **Vulkan — Balance the Fusion World:** Energiebilanz, Wärmeabfuhr, Materialien, Wartung, Verfügbarkeit und Stromauskopplung getrennt betrachten.
7. **Noctis — Guard the Evidence Ledger:** den Interviewgast korrekt als Quelle einer Position abbilden, nicht als Beweis für deren Wahrheit.
8. **Aurelia — Measure Learning, Not Human Worth:** Sofortleistung, Behalten, Transfer und freiwillige Verständlichkeit getrennt messen; keine globale Intelligenzrangliste.

Die JSON-Datei enthält pro Szene die Frage, drei Antwortmöglichkeiten, den Lösungsschlüssel, eine Erklärung, einen optionalen Hinweis und Quellen-IDs. Übersetzungen teilen dieselben stabilen Szenen- und Antwort-IDs.

## 4. Punkte, Highscores und Lernmessung

Jede Szene hat maximal 20 Punkte:

| Dimension | Maximum | Was wird bewertet? |
|---|---:|---|
| Genauigkeit | 10 | passende Antwort |
| Begründung | 4 | nachvollziehbarer Gedankengang |
| Evidenzhygiene | 3 | Quelle und Erkenntnisstatus korrekt einordnen |
| Transfer | 3 | Verbindung auf ein anderes Modul übertragen |

Das Ergebnis ist ein Vektor, kein vermeintlich objektives Maß für Intelligenz. Bei acht Szenen sind maximal 160 Quest-Punkte möglich. Vergleiche sind nur innerhalb derselben Quest-Version, Assessment-Version und Scoring-Policy sinnvoll; die Sprache allein darf den Vergleich nicht verändern.

**Keine Minuspunkte:** Falsche Antwort, Hinweis, Pause oder Überspringen kosten keine Punkte. Wiederholungen sind erlaubt; die höchste gültige Bewertung pro Szene wird nur einmal gezählt. Es gibt keinen Zeitbonus. Eine Bestenliste ist standardmäßig nicht vorgesehen.

Ein Run speichert standardmäßig keine freien Antworttexte. Persönliche Fortschritte bleiben lokal, sofern sie nicht ausdrücklich exportiert oder geteilt werden. Ein Highscore beschreibt die Leistung in dieser konkreten Aufgabe und nicht den Wert oder die allgemeine Fähigkeit einer Person.

## 5. Mehrsprachigkeit und Compiler-Route

Die Datenquelle hält Übersetzungen unter Sprach-Tags (`de`, `en`) und benutzt Sprach-unabhängige IDs. Lokalisierte Texte werden nicht als Schlüssel benutzt. Damit bleiben Antworten, Tests, Szenen und Messwerte zwischen Sprachen vergleichbar.

Geplante Adapter, in dieser Reihenfolge:

1. **Python:** JSON laden, Schema prüfen, Szenen ausgeben und RunManifest erzeugen; Anschluss an die vorhandene Python-Toolchain.
2. **Java:** denselben JSON-Vertrag lesen; später Integration in Matrix Core / Grid Tactics ohne Kopieren der Questlogik.
3. **TypeScript:** Browser/Text-Adventure-Ansicht als barrierearme Darstellung, sobald der bestehende UI-Integrationspfad bereit ist.

Jeder Adapter muss dieselben Testfälle bestehen: gleiche gültige IDs, gleiche richtige Antworten, gleiche Punkte, gleiche Retry-Regeln und derselbe Vergleichsschlüssel. Zufallsbasierte Varianten brauchen einen expliziten Seed. Die aktuelle Quest ist deterministisch und benötigt keinen Zufallsseed.

LUMINI bleibt das System für versionierte Begriffe und Formeln. Dieser Quest-Vertrag konsumiert lokalisierte Beschreibungen und Quellen-IDs, ohne den LUMINI-Compiler zu ersetzen oder natürliche Sprache auszuführen.

## 6. Open-Source-Prinzipien und Zusammenarbeit

- Das Repository enthält bereits eine MIT-Lizenz; diese Änderung schlägt keinen Lizenzwechsel vor.
- Die Quelle bleibt die bevorzugte bearbeitbare Form. Keine eingebetteten externen Videos, Bilder, Transkripte oder proprietären Assets.
- Quellen-URLs, Abruf-/Transkriptstatus und Erkenntnisstatus bleiben sichtbar.
- Stabile IDs erlauben Übersetzungen, Forks, alternative Oberflächen und eigene Quest-Pakete.
- Keine Netzwerkanfragen, Telemetrie, Benutzerkonten oder versteckten Ausführungsmechanismen in den Daten.
- Fehler, Gegenbeispiele und negative Ergebnisse sind willkommen, sofern sie nachvollziehbar dokumentiert sind.
- Änderungen an Aufgaben, Lösungsschlüsseln oder Punktevergabe erhöhen die Quest-/Scoring-Version, damit historische Runs nicht stillschweigend neu bewertet werden.

Referenzstandards: [Open Source Definition (OSI)](https://opensource.org/osd), [JSON Schema 2020-12](https://json-schema.org/specification) und [REUSE Specification](https://reuse.software/spec/). Die OSI-Definition beschreibt mehr als öffentliche Lesbarkeit: Sie umfasst unter anderem freie Weitergabe, Quellcode, abgeleitete Werke, Nichtdiskriminierung und technologische Neutralität. REUSE bietet eine konkrete Methode zur maschinenlesbaren Kennzeichnung von Copyright und Lizenzen.

## 7. Browser- und Forschungsanschlüsse

Die aktuelle Browser-Inventur umfasste 53 offene Tabs. Dieser Snapshot ist ein Tab-Inventar, kein Beleg dafür, dass alle Seiteninhalte gelesen wurden. Nach dem Auflisten brach die Browser-Verbindung bei weiteren Tab-Kontexten mit einem internen Sitzungsfehler ab; ChatGPT-Seiten waren zusätzlich durch die Browser-Host-Sicherheitsgrenze gesperrt. Es wurde kein alternativer Zugriff auf diese gesperrten ChatGPT-Inhalte versucht.

Die vorherige Teil-Auswertung steht in [Open Browser Research Batch 30.12.2026](../research/inbox/2026-12-30-open-browser-research-batch.md). Die neue Metadaten-Ergänzung steht in [Open Browser Tabs Metadata Extension](../research/inbox/2026-12-30-open-tabs-metadata-extension.md).

Persönliche Kommunikations-, Trainings-, Konto- und Einstellungsseiten werden nicht in öffentliche ResearchSignals oder Spielstände kopiert. Bereits im Repository vorhandene Wissens- und Codeartefakte sind die sichere Kontinuitätsbasis; geöffnete private Docs werden nicht als frisch ausgelesen dargestellt.

## 8. Qualitätsgrenzen und nächste Schritte

**Was jetzt vorliegt:** zwei JSON-Schema-Verträge, acht zweisprachige Szenen, stabile Referenzen und eine definierte Punkte-/Datenschutzpolitik.

**Was noch nicht vorliegt:** ein Quest-Parser, Schema-Validator im CI, Python-/Java-/TypeScript-Runtime, Browser-Oberfläche, persistenter Spieler-Score oder Multiplayer-Synchronisation. Dies wird nicht als implementiert behauptet.

Nächster sinnvoller Implementierungsschritt nach Freigabe der bestehenden P0/P1-Integrationsfolge: ein kleiner Python-CLI-Adapter und Conformance-Tests; anschließend ein gleichwertiger Java-Reader. Kein neues Engine-Framework und keine zusätzlichen Abhängigkeiten ohne begründeten Bedarf.

**Definition of Done für die nächste Stufe:** dasselbe JSON kann auf Python und Java geladen werden, alle Szenen/Antworten werden identisch validiert, und derselbe Run erzeugt denselben Score-Vektor. Die sichtbare Oberfläche bleibt vom Simulations- und Scoring-Kern getrennt.
