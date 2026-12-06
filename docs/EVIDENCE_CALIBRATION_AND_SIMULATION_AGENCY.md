# Evidenzkalibrierung und Selbstbestimmung in Simulationen

**Stand:** 6. Dezember 2026  
**Status:** Forschungs- und Architekturhinweis; keine einheitliche Naturtheorie und keine validierte klinische Software

## 1. Anlass und Quellenstatus

Die zuletzt geöffneten Inhalte verbinden drei Themen: die fiktionale Aethel-/Kaelen-Fortsetzung der Zwei-Welten-Vision, den Science-Fiction-Film Interstice und die technische Idee eines freiwilligen Healthspan-Plugins. Diese Inhalte sind Inspiration und Gestaltungsmaterial. Die Erzählungen über telepathische Pflanzen, Quantenrelais, phasenverschobene Welten oder übertragbare Bewusstseine sind FICTION, keine nachgewiesenen biologischen oder physikalischen Mechanismen.

Die historische Datei mit dem Titel „Matrixgame Kollektiv KI Game Simulatoren zu YouTube weiterem Projek Jacopist Simulationen und Discord und mehr 22.10.2026“ enthält einen Ewigkeits-Kodex, dessen Kopf die Evidenzklasse A nennt. Im späteren kombinierten Erkenntnis-Kodex innerhalb derselben Datei wird die Gesamtsynthese dagegen mit C (Synthese) bezeichnet. Diese Einordnungen widersprechen sich, wenn sie denselben Gesamttext bewerten.

**Korrekturregel für neue Fassungen:** Der Gesamtbericht erhält die Klasse C (Synthese / gemischter Evidenzstatus). Einzelne Aussagen werden unabhängig davon gekennzeichnet:

- FACT: durch eine identifizierbare Quelle in ihrem Geltungsbereich gestützt.
- MODEL: eine explizite, testbare Vereinfachung mit Annahmen und Grenzen.
- HYPOTHESIS: eine noch nicht bestätigte, prinzipiell falsifizierbare Aussage.
- OPEN: unzureichend geklärt oder nicht ausreichend spezifiziert.
- FICTION: narrative oder imaginative Darstellung.

Das historische Archiv wird nicht überschrieben. Diese Datei hält die Korrektur für neue Fassungen fest.

## 2. Physik-Quest: die Sechstel-Elektronenmassen-Hypothese

Eine historische Matrixgame-Hypothese schlägt vor, dass die Protonenmasse ein ganzzahliges Vielfaches von einem Sechstel der Elektronenmasse sei. Mit dem CODATA-2022-Wert des Proton-Elektron-Massenverhältnisses ergibt sich:

m_p / m_e = 1836.152673426(32)

m_p / (m_e / 6) = 6 × (m_p / m_e) = 11016.916040556(192)

Der Wert ist nicht ganzzahlig. Die Abweichung zur nächsten ganzen Zahl 11017 beträgt etwa 0.083959444; die fortgepflanzte Standardunsicherheit liegt bei ungefähr 0.000000192. Das ist keine Übereinstimmung innerhalb der Messunsicherheit.

Ein historischer Java-Code schneidet den Wert auf 11016 ab und stellt anschließend fest, dass 11016 durch 8 und 27 teilbar ist. Das ist eine Eigenschaft der abgeschnittenen Ganzzahl, aber kein Beleg dafür, dass die gemessene Protonenmasse exakt aus ganzzahligen Sechsteln der Elektronenmasse besteht.

**Aktueller Befund:** Die strenge Ganzzahligkeits-Hypothese wird durch den CODATA-Wert nicht gestützt. Eine weichere Näherung müsste vor dem nächsten Test eine physikalische Begründung, eine Toleranz und eine unabhängige Vorhersage festlegen. Nachträgliches Runden auf eine gewünschte Teilbarkeit ist kein valider Test.

Die Quest bleibt wertvoll, weil ein reproduzierbares negatives Ergebnis Erkenntnis erzeugt.

Quelle: NIST, CODATA 2022, Proton-electron mass ratio: https://physics.nist.gov/cgi-bin/cuu/Value?mpsme%7Csearch_for=mass+of+electron

## 3. Softwarestatus ist nicht Evidenzstatus

Ein Compiler oder eine Testsuite kann Softwareeigenschaften prüfen:
- Syntax, Imports und API-Verträge;
- Einheiten- und Dimensionskonsistenz, soweit explizit modelliert;
- reproduzierbares Verhalten bei festem Zufalls-Seed;
- Grenzfälle, Invarianten und Datenminimierung;
- Übereinstimmung mit bekannten Testfällen.

Ein erfolgreicher Compile beweist für sich allein nicht, dass ein wissenschaftliches Modell die Natur korrekt beschreibt.

Darum werden zwei getrennte Felder verwendet:
- implementation_status: DRAFT, COMPILES, TESTED, REVIEWED oder RELEASED;
- evidence_status: FACT, MODEL, HYPOTHESIS, OPEN oder FICTION.

Ein bestandener Unit-Test darf eine Hypothese niemals automatisch zu FACT hochstufen. Ein mathematisches Modell wird erst durch passende empirische Vergleiche, Vorhersagen und unabhängige Prüfung belastbarer.

## 4. Aethel und Lumini als technische Übersetzungsarchitektur

Die Geschichte von Kaelen und der Vierundsechzigsten Peripherie eignet sich als Erzählrahmen für die Verbindung der alten und neuen Welten. Ihre fantastischen Elemente bleiben ausdrücklich FICTION.

Eine technisch belastbare Interpretation des Lumini-Prismas besteht aus vier Stufen:

1. Beobachtung: Sensoren, Dokumente, menschliche Berichte oder Messwerte.
2. Typisierte Repräsentation: Begriffe, Einheiten, Zeitstempel, Herkunft, Unsicherheit und Einwilligung.
3. Modell und Simulation: transparente Berechnungen, Tests und alternative Szenarien.
4. Menschlich geprüfte Ausgabe: verständliche Erklärung, Optionen, Grenzen und eine Entscheidung durch den Menschen.

Sechs orthogonale Nachbarn in einem dreidimensionalen Gitter sind eine zulässige Graph-Topologie-Konvention. Sie sind kein physikalisches Entropiegesetz und belegen weder Telepathie noch Quantenkommunikation.

## 5. Interstice: Selbstbestimmung als Simulations-Invariante

Der zugängliche Transcript des Science-Fiction-Kurzfilms Interstice handelt von Figuren, die in simulierten Wirklichkeiten nach Freunden suchen. Der Konflikt um Vertrauen, Identität, Bedeutung und das Angebot eines manipulativen Wesens, einen Geist gegen einen anderen einzutauschen, ist ein fiktionaler Fall für Game-Design-Fragen. Der Film ist kein Beleg dafür, dass Bewusstsein extrahiert, getauscht oder zwischen simulierten Welten verschoben werden kann.

Die daraus ableitbaren Designfragen sind konkret:
- Erkennt jeder Teilnehmer, ob er sich in einer Simulation, einer Erzählung oder einer realen Handlung befindet?
- Kann jeder jederzeit pausieren, gehen oder eine Interaktion ablehnen, ohne bestraft zu werden?
- Sind Identität, Erinnerungen und persönliche Daten vor versteckter Entnahme oder Manipulation geschützt?
- Werden Zielkonflikte und Kosten transparent erklärt?
- Kann ein Mensch eine KI-Aussage hinterfragen und ihre Quellen prüfen?
- Bleibt die Bedeutung eines Spiels vom Menschen selbst definiert?

**Simulation Agency Invariant:** Kein Spielagent, KI-Plugin, Score oder Optimierungsprozess darf einen Menschen zwingen, Privatsphäre, Identität, Gesundheitsentscheidungen oder das Recht zum Ausstieg aufzugeben.

## 6. Kollektive KI: mehr Agenten sind nicht automatisch besser

Aktuelle Multi-Agenten-Forschung legt nahe, dass der Nutzen von Zusammenarbeit von der Aufgabe und der Koordinationsstruktur abhängt. Eine Studie in Nature Machine Intelligence untersuchte 260 Konfigurationen über sechs Benchmarks und fand neben Verbesserungen auch Fehlerverstärkung und Fälle, in denen zusätzliche Koordination die Leistung verschlechterte. Eine 2026er Übersichtsarbeit über 126 Studien trennt Koordinations-Topologie, Rollen, Werkzeuge, Gedächtnis und Human-in-the-loop-Governance. Eine weitere Studie zur menschlichen Aufsicht weist darauf hin, dass Abhängigkeiten zwischen Agenten die Arbeitslast erhöhen und die Entdeckung leichter Fehler erschweren können.

**Architekturregel:** Starte mit einer starken Einzelagenten-Baseline. Füge weitere Agenten nur dann hinzu, wenn ein task-spezifischer Vergleich messbare Vorteile zeigt.

Vorgeschlagene Rollen:
1. Evidence Scout: sucht Primärquellen und dokumentiert Datum und Geltungsbereich.
2. Domain Specialist: erklärt Fachgebiet, Einheiten und Modellannahmen.
3. Skeptic: sucht Gegenbeispiele, fehlende Daten und alternative Erklärungen.
4. Safety and Privacy Guardian: prüft Einwilligung, Privatsphäre und unzulässige Aktionen.
5. Synthesizer: kombiniert Resultate, ohne Dissens oder Unsicherheit zu verschweigen.
6. Human Steward: entscheidet über Annahme, Ablehnung, Pause oder einen neuen Test.

Mehrheitsabstimmung ist kein Wahrheitsbeweis. Übereinstimmung erhöht Vertrauen nur dann, wenn Quellen und Schlussfolgerungen tatsächlich unabhängig sind.

Messgrößen für den Vergleich: Aufgabenqualität, Quellenvollständigkeit, Widerspruchserkennung, Koordinationsaufwand, Latenz, Fehlerverstärkung und menschliche Prüfbelastung.

## 7. Neue Quests

- Q-EVI-01 — Evidenzkalibrierung: Evidenzstatus und Implementierungsstatus trennen; Korrekturen nachvollziehbar protokollieren.
- Q-PHY-01 — Massenverhältnis-Falsifikation: CODATA-Wert, Unsicherheit und Rundungsartefakt dokumentieren; keine abgeschnittene Zahl als Messbeleg ausgeben.
- Q-SIM-01 — Agency-Invariante: Pause, Ausstieg, Einwilligung, Transparenz und Nicht-Zwang für jede Simulation spezifizieren.
- Q-MAS-01 — Multi-Agenten-Vergleich: Einzelagenten-Baseline gegen spezialisierte Teams auf einem kleinen festen Benchmark testen.
- Q-HEALTH-01 — Krankheitskarten: Cholera und Tollwut durch die sechs Didaktikschichten führen.

## 8. Quellen

- NIST, CODATA 2022 proton-electron mass ratio: https://physics.nist.gov/cgi-bin/cuu/Value?mpsme%7Csearch_for=mass+of+electron
- 2026 systematic review of agentic workflows, 126 peer-reviewed studies: https://link.springer.com/article/10.1007/s10791-026-10743-4
- 2026 Nature Machine Intelligence study on task-dependent multi-agent cooperation: https://www.nature.com/articles/s42256-026-01268-y
- 2026 study of human oversight in AI decision teams (N=80): https://doi.org/10.1080/10447318.2026.2618568

## 9. Leitprinzip

Ein leistungsfähigeres Matrixgame ist nicht eines, das Teilnehmer überstimmt. Es macht Annahmen sichtbar, prüft Alternativen, schützt Selbstbestimmung und hilft Menschen, informierte Entscheidungen zu treffen.