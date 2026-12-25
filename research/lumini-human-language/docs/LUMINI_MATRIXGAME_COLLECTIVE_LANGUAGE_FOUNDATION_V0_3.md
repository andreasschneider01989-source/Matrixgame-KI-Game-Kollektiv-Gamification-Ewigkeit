# LUMINI × Matrixgame × Collective AI Games
## Sprach-, Wissens- und Aktionsarchitektur v0.3 — Proposal

**Stand:** 25.12.2026  
**Status:** PROPOSED / EXPERIMENTAL. Keine kanonische Grammatik- oder Engine-Änderung.  
**Anschluss:** bestehender PR #305, Issue #22 (LUMINI compiler / Model IR), Issue #279 (first playable shared world), Issue #283 (declarative mini-game packages).  
**Leitentscheidung:** Bestehende Wurzeln, Compiler, Model IR, Game-State- und Quest-Verträge erweitern; keine parallelen Systeme erzeugen.

---

## Vorlesefassung — der Kern

LUMINI soll eine gemeinsame Sprache für Menschen, KI-Agenten, Wissenschaft, Mathematik und Spiele werden. Dafür braucht es nicht nur neue Wörter. Es braucht eine verlässliche Verbindung zwischen Wörtern, Bedeutungen, Aussagen, Belegen, Modellen und Handlungen.

Wir behalten die sieben bisherigen Projektwurzeln bei: **Lu, Mi, Na, Ke, So, Ta und Ve**. Lu behält drei unterscheidbare Bedeutungen: Existenz, Licht und Information. Auch der Rückkopplungszyklus **So → Ta → Ve → So** bleibt erhalten. Er ist ein hilfreiches Projektmodell, aber kein Naturgesetz.

Die vorhandene Grammatik v0.1 und ihre Erweiterungen v0.2 bleiben Vorschläge. Wir ändern ihre Bedeutung nicht heimlich. Neue Grammatikregeln brauchen Beispiele, Gegenbeispiele, Tests und menschliche Verständlichkeitsprüfungen.

Die wichtigste neue Brücke ist das **IntentFrame**. Es beschreibt, was eine Person oder ein KI-Agent erreichen möchte: erklären, vergleichen, berechnen, übersetzen, prüfen oder eine Simulation vorschlagen. Erst danach wird geprüft, ob die gewünschte Operation erlaubt, vollständig beschrieben und mit einem vorhandenen Matrixgame-Vertrag kompatibel ist.

Ein Satz ist kein ausführbarer Befehl. Ein ConceptFrame beschreibt Bedeutung. Ein IntentFrame beschreibt eine Absicht. Erst ein bereits vorhandener, freigegebener Action-Resolver darf daraus eine erlaubte Spielaktion machen. So bleibt die Sprache ausdrucksstark, ohne unkontrolliert Code auszuführen oder den Spielzustand zu verändern.

Die Wissenschaftsbasis verbindet Linguistik, Logik, Mathematik, Informatik, Informationstheorie, Wissenschaftstheorie, Physik, Systemwissenschaft, Spieltheorie und Lernforschung. Offene Standards helfen bei der Verbindung: JSON Schema für geprüfte Daten, JSON-LD und SKOS für verknüpfte Begriffe, PROV-O für Herkunft, Unicode für Textverarbeitung, Sprachkennzeichnungen nach BCP 47 und SI für physikalische Größen.

Das didaktische Bild ist ein Baum. Der Stamm enthält stabile Begriffe, Quellen und Regeln. Die Äste verbinden Sprache, Mathematik, Wissenschaft, Simulation und Zusammenarbeit. Die Blätter sind kurze Quests. Jede Quest führt vom Erkennen über Erklären und Anwenden bis zum Transfer. Fehler und Hinweise sind Lerninformationen, keine Bestrafung.

So entsteht ein gemeinsames Fundament, das mit jeder neuen Sprache, Wissenschaft, Simulation und Spielwelt weiterwachsen kann — ohne jedes Mal von vorne anzufangen.

**Let's play. Let's build. Let's improve.**

---

## 1. Browser-Tabs und Quellenlage

Die sichtbare Tab-Liste enthielt mehrere Dutzend offene Tabs. Für diese Synthese wurden die erreichbaren Projekt- und Entwicklungsinhalte priorisiert.

| Bereich | Tatsächlich sichtbarer Inhalt | Einordnung |
|---|---|---|
| Matrixgame Journal / Fragment des Übergangs 6 | Sehr umfangreiche Gliederung mit 382 Seiten: Formelsammlung, Genesis-Core, Raumzeit-Axiome, Compiler, Didaktik-Kausalkette, Sprache/Grammatik, Kognition, Wissenschaft, Gesellschaft, Ethik und Zukunftsplanung | Breite Ideensammlung und historische Kontinuität. Einzelne Aussagen müssen als Fakt, Modell, Hypothese oder Fiktion eingeordnet werden. |
| LUMINI Copilot 25.12 | Gliederung zu Sprache, Grammatik, Mathematik, Logik, sieben Sprachebenen, Audio, KI-Spiel, Belohnung, Open Source und Entwicklungsstufen | Gute thematische Landkarte; keine eigenständige normative Spezifikation. |
| Matrixgame Knowledge Forge in Notion | Kuratierte Zusammenfassung mit LUMINI v0.1/v0.2, sieben Wurzeln, Concept Graph, ConceptFrame, Mathe-/Physik-Brücke, Quests, Tests, PR #305 und CI-Status | Wichtiger konsolidierter Projektstand. |
| GitHub / PR #305 | Human Language Layer v0.1, Concept Graph v0.2, Grammar Refinement, Mathematik-/Physik-Brücke, Lexikon, Quests, Schemas und Validatoren | Bestehende technische Anschlussstelle; dieser Vorschlag erweitert genau diesen Zweig. |
| Qwen | Sichtbarer Projektindex mit Chats zu kollektiver KI-Didaktik, Weltmodell, Zukunftsoptimierung, Evolution, Infinity Canvas, Spielen, Motivation, Earth Simulator und Go-Strategie | Die Chatliste war sichtbar; die vollständigen Inhalte einzelner Qwen-Chats wurden in diesem Zugriff nicht gelesen. |
| Mistral und Gemini | Offene Projekt-Tabs zu KI-Didaktik und Matrixgame-Fortschritt | Vollständige Gesprächstexte waren in diesem Zugriff nicht zuverlässig abrufbar. Frühere kuratierte Zusammenfassungen sind keine vollständigen Transkripte. |
| Grammatik, Linguistik und Wissenschaft | Wikipedia-Tabtitel und Recherche zu W3C-, Unicode-, IETF- und BIPM-Standards | Wikipedia-Tabs waren nicht auslesbar; normative Standards wurden ergänzend anhand der Herausgeber geprüft. |
| NeuroNation, Brilliant, Tak, Go, Schach und Gehirnspiele | Sichtbare Lern- und Spieloberflächen bzw. Tabtitel | Inspiration für kurze Übungsformen und Strategieaufgaben; keine Lernwirkung aus Tabtiteln abgeleitet. |
| YouTube-Videos und Musik | Titel zu Drogenwirkung, KI und Denken, Musik mit „Addictive“- und „Venom“-Ästhetik sowie eigene Playlists | Medien- und Motivationsmaterial denkbar. Nicht ausgelesene Videoinhalte werden nicht als wissenschaftliche Evidenz behandelt. |

**Zugriffsgrenzen und Datenschutz:** Mehrere Google-Docs-, Mistral-, Gemini-, YouTube- und Lernplattform-Tabs erlaubten keinen vollständigen Inhaltsabruf. Das Matrixgame-Journal zeigte eine große Gliederung, aber nicht verlässlich den gesamten Dokumenttext. Im Dokument „Fragment des Übergangs 6“ wurden nicht gespeicherte Änderungen in Drive angezeigt; das Dokument wurde nicht bearbeitet. Private Kommunikations-, Mail-, Social-Media-, Dating- und präzise Standort-Tabs wurden nicht in die öffentliche Projektdokumentation aufgenommen. Es wurden keine Google Docs verändert und keine privaten Nachrichten kopiert.

### Wiederkehrende, tragfähige Linien

1. **Ein Wissensnetz statt vieler Inseln:** Journal, Formelsammlung, Sprache, Quests, Simulation und Agenten nutzen dieselben stabilen Begriffe und Datenverträge.
2. **Ein Compiler, mehrere Eingabeschichten:** Die menschlich lesbare Sprache liefert Bedeutung; die vorhandene technische Formel-DSL und das Model IR bleiben für technische Modelle zuständig.
3. **Reproduzierbarkeit:** Versionen, Seeds, Einheiten, Quellen, Eingaben, Entscheidungen und Ergebnisse werden nachvollziehbar gespeichert.
4. **Didaktik als aktiver Entwicklungsweg:** kurze Aufgaben, direktes Feedback, Erklären, Gegenbeispiele, Transfer und spätere Wiederholung.
5. **Kollektive Entwicklung mit Grenzen:** KI-Agenten dürfen Vorschläge machen, prüfen und vorbereiten; Berechtigungen, menschliche Freigabe und Merge-Verantwortung bleiben explizit.

---

## 2. Gemeinsame Wissensarchitektur

### 2.1 Der Bedeutungs- und Handlungspfad

**Welt / Quelle / Beobachtung → Claim + Evidenz + Unsicherheit → Concept-ID + LexicalSense → Wortform + Morphologie + Satzgrammatik → AST + ConceptFrame → Speech Act + IntentFrame → Typ-, Berechtigungs- und Sicherheitsprüfung → vorhandener Matrixgame Action- oder Model-Vertrag → registrierte Engine / Compiler / Simulation → Event Log + DecisionTrace + RunManifest → Auswertung + Erklärung + nächste Quest.**

Jede Schicht hat einen klaren Auftrag. Sie darf die darunterliegende Schicht nicht stillschweigend ersetzen.

### 2.2 Begriffe, die getrennt bleiben müssen

| Begriff | Bedeutung | Beispiel |
|---|---|---|
| Zeichen / Graphem | Sichtbare oder codierte Texteinheit | „ä“, „A“, Morsezeichen |
| Morphem | Kleinste bedeutungstragende sprachliche Einheit | vorgeschlagene Wurzel Mi, Endung -a |
| Orthografischer Token | Einheit der geschriebenen Oberfläche | Mi-a |
| Modell-Token | Token eines bestimmten Sprachmodells | modellabhängige Token-ID |
| LexicalEntry | Spracheintrag | deutsches „Relation“ |
| LexicalSense | Eine konkrete Wortbedeutung | mi.relation |
| Concept | Sprachunabhängiger Begriff | concept.relation |
| Entity | Konkrete Instanz eines Begriffs | ein bestimmter Knoten im Spiel |
| Relation | Typisierte Verbindung zwischen Dingen | part_of, causes, depends_on |
| Claim | Überprüfbare Aussage | „Die Summe bleibt in diesem Modell erhalten.“ |
| Evidence | Beleg, Messung, Quelle oder Test | Paper, Messreihe, reproduzierbarer Test |
| ConceptFrame | Strukturierte Bedeutung eines Satzes | Rollen, Operator-Scope, Messwerte, Provenienz |
| IntentFrame | Strukturierter Handlungswunsch | „Erkläre“, „vergleiche“, „simuliere“ |
| Action | Konkrete, bereits validierte Spielaktion | ein vorhandener Engine-Zug |
| Model IR | Technischer Vertrag für ein mathematisches Modell | vorhandenes versioniertes JSON-IR |

Ein Embedding ist eine gelernte numerische Darstellung. Es kann Ähnlichkeitskandidaten liefern, aber weder eine Definition beweisen noch eine Quelle ersetzen.

### 2.3 Wissensobjekt und Belegstatus

Jeder wichtige Wissensknoten sollte mindestens besitzen:

- stabile ID und Version;
- Bezeichnung und Definition in einer oder mehreren Sprachen;
- Sense- und Domain-Verweise;
- typisierte Beziehungen;
- epistemischen Status: FACT, MODEL, HYPOTHESIS, OPEN, FICTION_GAME oder PROJECT_DEFINITION;
- Reifegrad: PROPOSED, EXPERIMENTAL, REVIEWED, CANONICAL oder DEPRECATED;
- Quellen, Lizenz, Datum und Provenienz;
- zuständige Tests, offene Einwände und Review-Verlauf.

Epistemischer Status, Sprachreife, Software-Teststatus, Änderungsaufwand und Abhängigkeitskritikalität bleiben getrennte Achsen. Ein erfolgreicher JSON-Test macht eine Behauptung nicht wahr. Ein populärer Begriff wird nicht automatisch kanonisch.

---

## 3. LUMINI: Was bleibt, was wird ergänzt?

### 3.1 Unveränderte Kompatibilitätsbasis

Die sieben bisherigen Projektwurzeln bleiben bestehen:

| Wurzel | Bisherige Projektbedeutung |
|---|---|
| Lu | Existenz / Licht / Information — drei getrennte Sinne |
| Mi | Relation / Verbindung |
| Na | Veränderung / Fluss |
| Ke | Struktur / Ordnung |
| So | Wahrnehmung / Input |
| Ta | Transformation |
| Ve | Ausgabe / Manifestation |

Der Zyklus So → Ta → Ve → So bleibt ein Projektmodell für Wahrnehmung, Verarbeitung, Ausgabe und neue Wahrnehmung. Er ist keine empirisch bewiesene Theorie des Bewusstseins.

Die vorgeschlagene v0.1-Morphologie bleibt als experimentelle Lehrbasis erhalten:

- -a Substantiv / Konzept;
- -e Eigenschaft / Adjektiv;
- -o Handlung / Verb;
- -i Art und Weise / Adverb;
- -u Akteur / Funktionsträger;
- -s Plural;
- -t Vergangenheit;
- -n Zukunft;
- no Negation vor dem Verb;
- ka am Satzanfang für Ja/Nein-Fragen;
- Grundwortfolge SVO.

Diese Endungen und Partikeln sind Vorschläge, keine bestätigte historische Sprache und noch nicht kanonisch. Neue Partikeln aus dem v0.2-Entwurf bleiben Kandidaten, bis Kollisionen, Bindungsregeln, Gegenbeispiele und Verständlichkeit geprüft sind.

### 3.2 Vier Grammatikebenen plus Diskurs

1. **Morphologie:** Wie Wurzeln, Ableitungen und Flexion Wortformen bilden.
2. **Syntax:** Wie Wortformen zu Phrasen, Klauseln und Sätzen werden.
3. **Semantik:** Welche Rollen, Beziehungen, Zeit-, Mengen- und Operatorbedeutungen ausgedrückt werden.
4. **Pragmatik:** Ob etwas gefragt, behauptet, vorgeschlagen, zitiert, abgelehnt, bestätigt oder angefordert wird.
5. **Diskurs:** Wie Referenzen, Themen, Gesprächsreparaturen, Sprecherwechsel und Kontext über mehrere Sätze erhalten bleiben.

Die Grammatik soll nicht alle wissenschaftlichen Eigenschaften in Wortendungen pressen. Maßeinheiten, Unsicherheit, Koordinatenrahmen und Kausalbeziehungen gehören in typisierte Datenfelder.

### 3.3 Sense-bewusste Übersetzung

Übersetzung läuft nicht als Aneinanderreihung einzelner Wörter. Sie folgt dieser Reihenfolge:

1. beabsichtigten Begriff und Sinn bestimmen;
2. semantische Rollen und Operator-Scope erhalten;
3. Zielsprachengrammatik anwenden;
4. natürliche Übersetzung erzeugen;
5. Mehrdeutigkeit oder Bedeutungsverlust anzeigen;
6. bei Bedarf Rückübersetzung und menschliche Prüfung durchführen.

Deutsch, Englisch und Latein dienen zunächst als Lernbrücken. Lateinische Formen bleiben Kandidaten, bis eine unabhängige fachkundige Prüfung erfolgt ist.

---

## 4. Neue Brücke: Speech Act und IntentFrame

### 4.1 Warum ein IntentFrame?

Ein ConceptFrame beschreibt, was ein Satz bedeutet. Ein IntentFrame ergänzt, was die sprechende Person damit erreichen möchte.

Beispiele:
- Frage: „Was bedeutet Impuls?“
- Aussage: „Der Impuls ist in diesem abgeschlossenen Modell erhalten.“
- Vorschlag: „Vergleichen wir zwei Integrationsverfahren.“
- Bitte: „Erkläre das in drei kurzen Schritten.“
- Spielwunsch: „Zeige eine mögliche Bewegung des Raumschiffs.“
- Freigabe: „Ich bestätige diesen zuvor geprüften Export.“

Diese Sprechakte dürfen nicht zu einem einzigen undifferenzierten Befehl verschmolzen werden.

### 4.2 Minimaler IntentFrame

Ein IntentFrame enthält:

- eindeutige ID und Schema-Version;
- ursprünglichen Text oder Verweis auf die Eingabe;
- Sprachkennung;
- Sprechakt, etwa ASK, ASSERT, PROPOSE, REQUEST, CONSENT, REFUSE, CANCEL oder REPORT;
- Akteur- und Zielreferenzen;
- stabile Operations-ID;
- typisierte Parameter und Bedingungen;
- Voraussetzungen und benötigte Fähigkeiten;
- Provenienz und Parser-Version;
- Freigabe- und Auflösungsstatus;
- Datenklassifikation für öffentliche oder private Verarbeitung.

**IntentFrame ist kein Action-Objekt.** Es ist eine beschreibende, prüfbare Absicht. Ein vorhandener Action-Resolver darf daraus nur nach erfolgreicher Validierung eine zugelassene Aktion erzeugen. Spracheinträge dürfen keinen Code, Shell-Befehl, Dateizugriff, Netzwerkzugriff oder beliebige Engine-Ausführung auslösen.

### 4.3 Operationsvokabular

Operationsnamen werden als stabile IDs geführt. Ihre menschlichen Wörter können je nach Sprache variieren.

| Bereich | Operations-IDs |
|---|---|
| Wahrnehmen und Fragen | observe, ask, inspect, report |
| Sprache und Wissen | define, explain, translate, summarize, classify, link |
| Vergleichen und Denken | compare, infer, estimate, calculate, plan |
| Wissenschaft | measure, model, simulate, predict, test, falsify, reproduce |
| Entwicklung | propose, implement, validate, review, version, export |
| Zusammenarbeit | request, consent, refuse, pause, cancel, handoff |

Beispiele für Namespaces: learning.explain, language.translate, science.measure, simulation.preview, collaboration.handoff.

Die bestehenden Spielaktionen — etwa Warten, Bewegen, Graben, Schieben, Sammeln, Ablegen, Bauen und Benutzen — bleiben Teil der jeweiligen Spiel-Action-Verträge. Sie werden nicht als allgemeine Sprachverben mit realweltlicher Ausführungsberechtigung behandelt.

Jede Operations-ID braucht eine Definition, Eingabetypen, mögliche Ausgaben, Berechtigungsstufe, Fehlermeldungen, Gegenbeispiele und Tests.

### 4.4 Beispiel: vom deutschen Satz zur geprüften Absicht

Eingabe: „Bitte erkläre die Beziehung zwischen Impuls und Masse in einem zweidimensionalen Raumschiffmodell.“

Semantische Zuordnung:
- Sprechakt: REQUEST
- Operation: learning.explain
- Ziele: concept.physics.momentum und concept.physics.mass
- Kontext: model.dimension = 2
- Einheitenregel: SI
- Stilbedingung: kurze, vorlesefreundliche Erklärung
- Ausführung: keine Simulation und keine Änderung eines Spielzustands erforderlich

Die gleiche Spracheingabe kann in einer anderen Anwendung anders dargestellt werden. Stabile Concept- und Operation-IDs verhindern, dass dafür neue Wurzeln oder eine zweite Grammatik erfunden werden müssen.

### 4.5 Brücke zu existierenden Matrixgame-Verträgen

Vorgeschlagener Pfad:

**ConceptFrame → IntentFrame → vorhandener Action-/Model-Vertrag → Capability- und Policy-Prüfung → Resolver → Event Log / DecisionTrace.**

Beobachtung, Aktion, Agentenmanifest, Entscheidungsspur und RunManifest werden wiederverwendet, sobald ihr jeweiliger Stand und ihre Abhängigkeiten geprüft sind. Dieser Vorschlag erzeugt keine zweite Game-State-Struktur und keinen zweiten Quest- oder Simulationsdienst.

---

## 5. Basiswissenschaften

| Wissenschaft / Disziplin | Beitrag zur LUMINI- und Matrixgame-Basis |
|---|---|
| Linguistik | Phonetik, Phonologie, Morphologie, Syntax, Semantik, Pragmatik, Typologie |
| Formale Logik | Aussagen, Prädikate, Quantoren, Negation, Bedingungen und Schlussregeln |
| Typentheorie und Mathematik | Einheiten, Vektoren, Mengen, Relationen, Funktionen und überprüfbare Ausdrücke |
| Informatik und Compilerbau | Lexer, Parser, AST, semantische Analyse, Typprüfung und bestehende Model-IR-Kette |
| Wissensrepräsentation | kontrollierte Vokabulare, Ontologien, Taxonomien, Concept Graphs und Provenienz |
| Informationstheorie | Codierung, Unsicherheit, Redundanz, Kompression und Fehlererkennung |
| Wissenschaftstheorie und Methodik | Trennung von Beobachtung, Messung, Claim, Modell, Hypothese, Fiktion und Evidenz |
| Physik und Chemie | dimensionsrichtige Größen, SI, Erhaltung, Stoff- und Energiebilanzen |
| Systemwissenschaft und Kybernetik | Rückkopplung, Zustände, Regelung, Kausalgraphen und Stabilität |
| Spieltheorie und Operations Research | Strategien, Ressourcen, Mehrzieloptimierung und faire Spielregeln |
| Kognitions- und Lernwissenschaft | Abruftraining, verteiltes Lernen, Feedback, Transfer und verständliche Darstellung |
| Ethik und Governance | Einwilligung, Urheberschaft, Datenschutz, Sicherheit und menschliche Verantwortung |

Diese Disziplinen bilden ein Fundament, aber keine Behauptung, dass LUMINI alle ihre Forschungsfragen selbst lösen könnte.

---

## 6. Open-Source- und Schnittstellenarchitektur

| Standard | Aufgabe | Empfehlung |
|---|---|---|
| JSON Schema 2020-12 | Formale Prüfung von JSON-Daten und Schnittstellen | Für bestehende Datenverträge und IntentFrames verwenden. |
| JSON-LD 1.1 / RDF | JSON-kompatible Veröffentlichung verknüpfter Daten | Als Export- und Interoperabilitätsschicht vorsehen. |
| SKOS | Konzepte, mehrsprachige Labels, Ober-/Unterbegriffe und verwandte Begriffe | Für kontrolliertes LUMINI-Vokabular und Glossare abbilden. |
| PROV-O | Herkunft und Verarbeitung von Daten | Quellen, Bearbeitungsschritte, Agenten und Versionen verbinden. |
| SHACL | Strukturregeln für RDF-Graphen validieren | Erst einsetzen, wenn ein RDF-Graph tatsächlich gebraucht wird. |
| Unicode UAX #29 | Segmentierung von Graphemen, Wörtern und Sätzen | Für robuste Textverarbeitung; LUMINI-Segmentierung zusätzlich selbst definieren. |
| IETF BCP 47 | Sprachkennzeichnungen | Sprachcodes wie de, en und la sauber kennzeichnen. |
| BIPM SI | Einheitensystem und physikalische Größen | Autoritative Einheitenbasis für naturwissenschaftliche Modelle. |
| MCP | Verbindung von KI-Hosts mit Datenquellen und Werkzeugen | Als Werkzeug-/Ressourcenadapter nutzen, nicht als Sprachgrammatik. |
| A2A | Zusammenarbeit zwischen unterschiedlichen KI-Agenten | Später für Agenten-Übergaben und Aufgabenstatus prüfen. |

Für den ersten stabilen Kern reichen versionierte JSON-Datensätze, JSON Schema, ein lokaler Validator, reproduzierbare JSONL-Ereignisprotokolle, stabile Concept-/Sense-/Operation-/Quest-IDs und Quellen-/Lizenzangaben.

JSON-LD, RDF, SKOS, PROV-O und SHACL werden über Adapter angebunden, wenn konkrete Interoperabilitätsanforderungen es rechtfertigen. Nicht jeden Standard sofort als Laufzeitabhängigkeit einbauen.

MCP und A2A sind Transport- und Interaktionsprotokolle. Sie ersetzen weder LUMINI-Definitionen noch den semantischen Vertrag oder die Sicherheitsprüfung.

---

## 7. Der didaktische Baum

**Stamm — gemeinsame Grundlagen:** stabile IDs, Quellen, Status, Datenschutz, Tests und Versionen.

**Ast A — Sprache:** Laute, Schrift, Wortbildung, Grammatik, Bedeutung und Gesprächsabsicht.

**Ast B — Wissen:** Beobachtung, Aussage, Beleg, Unsicherheit, Gegenbeispiel und Erklärung.

**Ast C — Mathematik und Naturwissenschaft:** Zahlen, Einheiten, Größen, Formeln, Kausalität und Simulation.

**Ast D — Spiel und Handlung:** Weltzustand, Beobachtung, Aktion, Regeln, Agent, Strategie und Ereignisprotokoll.

**Ast E — Kollektive Entwicklung:** Beiträge, Review, Provenienz, Schnittstellen, Kompatibilität und sichere Übergabe.

**Blätter — kleine Quests:** eine konkrete Frage oder Operation mit sichtbarem Ziel und überprüfbarem Ergebnis.

### 7.1 Einheitlicher Lernzyklus

1. **Sehen:** Ein kurzes Beispiel oder eine anschauliche Darstellung.
2. **Vorhersagen:** Eine kleine Frage beantworten, bevor die Lösung gezeigt wird.
3. **Handeln:** Eine Aufgabe lösen, übersetzen, zeichnen oder simulieren.
4. **Feedback:** Direkt sagen, was stimmt und warum.
5. **Erklären:** Den Zusammenhang in eigenen Worten wiedergeben.
6. **Transfer:** Ein ähnliches, aber neues Beispiel bearbeiten.
7. **Wiederholen:** Später noch einmal abrufen und vergleichen.

### 7.2 Motivation ohne Druck

- Hinweise und falsche Antworten kosten keine Punkte.
- Fehler öffnen eine kurze Reparatur-Quest.
- Pausen und Abbruch bleiben jederzeit gültig.
- XP belohnt nachvollziehbare Lern- und Open-Source-Beiträge: Erklärung, Transfer, Quelle, Gegenbeispiel, unabhängige Prüfung und Regressionstest.
- XP misst weder Wahrheit noch Intelligenz, Gesundheit, persönliche Wertigkeit oder Zustimmung.
- Ranglisten enthalten keine privaten Gesundheits-, Finanz- oder Sozialdaten.
- Motivation wird über Verständlichkeit, wahrgenommenen Nutzen, freiwillige Wiederkehr und Lernerfolg betrachtet — nicht über möglichst lange Bildschirmzeit.

### 7.3 Messbarer Flusswiderstand

„Flusswiderstand“ bleibt eine Projektmetapher, bis er operationalisiert ist. Geeignete Messgrößen sind:

- ungelöste Begriffe oder Sinne je 100 Sätze;
- mehrdeutige Parses und notwendige Klärungsfragen;
- Typ-, Einheiten- und Referenzfehler;
- Bedeutungsverlust bei Hin- und Rückübersetzung;
- abgewiesene IntentFrames und ungültige Aktionsvorschläge;
- Zeit und Schritte bis zur erfolgreichen Reparatur;
- verzögerte Erinnerungs- und Transferleistung;
- fehlgeschlagene Builds, Synchronisationskonflikte und Wiederanlaufzeiten.

Weniger Rückfragen sind nicht automatisch besser. Eine gezielte Klärungsfrage ist besser als eine selbstsichere Erfindung.

---

## 8. Priorisierter Realisierungsplan

### P0 — Kontinuität sichern
- Sieben Legacy-Wurzeln und Lu-Mehrdeutigkeit unverändert lassen.
- v0.1 als Kompatibilitätsbaseline und v0.2 als Proposal markieren.
- Bestehenden Compiler, Model IR, Matrixgame-Action-Verträge und Quest-Systeme zuerst prüfen.
- Alle Projekteingänge in einem gemeinsamen Dokumentationsindex verlinken.

### P1 — IntentFrame-Datenvertrag
- Schema, Beispielereignisse und Validator ergänzen.
- Sprechakt, Operation, Parameter, Freigabe, Status und Provenienz abbilden.
- Ungültige oder mehrdeutige Absichten sicher ablehnen oder zur Klärung zurückgeben.
- Noch keine automatische Ausführung aus natürlicher Sprache.

### P2 — Menschlich lesbarer Workbench-Vertikalschnitt
- Vokabular und Sense-Auswahl anzeigen.
- Morphologie und Syntax sichtbar zerlegen.
- ConceptFrame und IntentFrame nebeneinander darstellen.
- Fehlende Felder und Mehrdeutigkeiten markieren.
- Export und Import als versioniertes JSON/JSONL unterstützen.

### P3 — Anschluss an Matrixgame
- Einen existierenden Action-Vertrag über einen expliziten Adapter verwenden.
- Erst einen kleinen, reversiblen 2D-Spiel-Vertikalschnitt integrieren.
- Seed, Modellversion, Eingaben, Ausgaben und DecisionTrace protokollieren.
- Tests für Berechtigungen, deterministische Wiederholung und ungültige Aktionen ergänzen.

### P4 — Sprach- und Wissenschaftsreview
- Deutsch/Englisch mit menschlichen Übersetzungs- und Verständnisprüfungen testen.
- Latein unabhängig prüfen lassen.
- Unicode, Morse und weitere Schriftsysteme als getrennte Codierungs-/Schriftquests behandeln.
- Erst nach erfolgreichen Tests einzelne Grammatikregeln in einen höheren Reifegrad überführen.

---

## 9. Akzeptanzkriterien

Eine Erweiterung ist nicht fertig, nur weil sie schön klingt oder ein Sprachmodell sie bestätigt.

- Alle sieben Legacy-Wurzeln und drei Lu-Sinne bleiben erhalten.
- Bestehende v0.1-Beispiele behalten ihre Bedeutung.
- Vokabular-Einträge besitzen stabile IDs und Provenienz.
- Mehrdeutige Sätze erzeugen Alternativen oder eine Rückfrage.
- Maßeinheiten und Größen werden typisiert und auf Kompatibilität geprüft.
- IntentFrames führen keinen Code aus und umgehen keine Berechtigung.
- Nur registrierte, getestete Adapter dürfen gültige vorhandene Actions oder Modelle anfordern.
- Gleiche Seed-/Input-Bedingungen ermöglichen reproduzierbare Vergleiche, soweit die Engine dies garantiert.
- Menschliche Testpersonen können Beispiele verstehen, erklären und korrekt übersetzen.
- Tests, menschliche Verständlichkeit, Evidenzstatus und Sprachreife bleiben getrennte Ergebnisse.

---

## 10. Offene Entscheidungen

1. Welche der sieben Wurzeln und bisherigen Sinne sollen anhand konkreter Beispiele abschließend bestätigt werden?
2. Welche v0.2-Rollenpartikeln sind leicht erlernbar und frei von störenden Bedeutungs- oder Lautkollisionen?
3. Welche Operationen gehören in den allgemeinen Sprachkern und welche bleiben domänenspezifisch?
4. Welcher bestehende Matrixgame-Action-Vertrag ist der richtige erste Adapter für den 2D-Vertikalschnitt?
5. Welche menschlichen Testpersonen übernehmen die unabhängige Prüfung von Deutsch, Englisch und Latein?

Bis zu dieser Prüfung bleibt die Architektur ein offener Vorschlag. Das schützt die vorhandenen Ideen vor vorschneller Festschreibung.

---

## 11. Referenzen und Standards

- W3C, [JSON-LD 1.1](https://www.w3.org/TR/json-ld11/) — JSON-basierte Darstellung verknüpfter Daten.
- W3C, [SKOS Reference](https://www.w3.org/TR/skos-reference/) — standardisiertes Konzeptmodell für kontrollierte Vokabulare und Thesauri.
- W3C, [PROV-O](https://www.w3.org/TR/prov-o/) — interoperable Herkunfts- und Provenienzbeschreibung.
- W3C, [SHACL Core](https://www.w3.org/TR/shacl-core/) — Validierung von RDF-Graphen.
- JSON Schema, [Specification](https://json-schema.org/specification) — Spezifikation 2020-12.
- Unicode Consortium, [UAX #29](https://www.unicode.org/reports/tr29/) — Graphem-, Wort- und Satzsegmentierung; Unicode 18.0, Revision 49 (2026-09-01).
- IETF, [BCP 47 / RFC 5646](https://datatracker.ietf.org/doc/rfc5646/) — Sprachkennzeichnungen.
- BIPM, [SI Brochure, 9th edition, updated 2026](https://www.bipm.org/en/publications/si-brochure) — Referenz für das Internationale Einheitensystem.
- [Model Context Protocol Specification 2026-07-28](https://modelcontextprotocol.io/specification/2026-07-28) — Host-/Client-/Server-Schnittstelle für Kontext und Werkzeuge.
- [Agent2Agent Project](https://github.com/a2aproject/A2A) — offenes Agent-zu-Agent-Protokollprojekt.

Diese Standards sind Anschlussstellen, keine Aufforderung, alle gleichzeitig einzubauen. Für die erste Umsetzung gilt: kleinster passender Vertrag, überprüfbare Daten, klare Herkunft und keine parallele Engine.

---

## 12. Fortsetzungsauftrag

1. Dieses Dokument und die in PR #305 vorhandenen Grammatik-, ConceptGraph- und Modellbrücken lesen.
2. Prüfen, ob PR #305 weiterhin offen ist und welche Abhängigkeiten inzwischen integriert wurden.
3. Einen kleinen IntentFrame-Beispielsatz durch den Datenvalidator führen.
4. Einen realen Beispielsatz in Deutsch, Englisch und LUMINI parallel darstellen.
5. Eine Quest entwickeln, die Concept, LexicalSense, ConceptFrame und IntentFrame voneinander unterscheiden lässt.

**Leitsatz:** Nicht alles neu bauen. Vorhandenes verbinden. Jede Bedeutung erhält eine ID, jede Behauptung ihren Status, jede Handlung eine Berechtigung und jeder Fortschritt eine prüfbare Spur.
