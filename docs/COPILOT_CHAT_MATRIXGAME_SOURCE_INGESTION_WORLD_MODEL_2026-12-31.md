# Matrixgame × Copilot — Quellenintegration, Worlds und kollektiver Game-Loop

**Datum:** 31. Dezember 2026  
**Status:** SOURCE SYNTHESIS + DESIGN PROPOSAL  
**Quelle:** vom Nutzer in ChatGPT eingefügter Copilot-Chat; kein separater Original-Dateianhang enthalten  
**Zweck:** Ideen aus dem Copilot-Dialog mit vorhandenen Matrixgame-Verträgen verbinden, ohne bestehende Architektur zu duplizieren oder Aussagen über nicht untersuchte Dateien zu erfinden.

## 0. Vorlesefassung

Der Copilot-Chat enthält drei brauchbare Impulse: Erstens sollen Dateien und Berechtigungen nachvollziehbar geprüft werden. Zweitens sollen neue KI-Gesprächsinhalte in ein gemeinsames Matrixgame-Wissenssystem gelangen. Drittens soll daraus eine modulare Simulation mit Units, Worlds, Quests, XP und globalen Updates entstehen.

Der wichtigste Befund ist zugleich eine Grenze: Im eingefügten Copilot-Verlauf wird ausdrücklich gesagt, dass dort keine auslesbare Datei sichtbar war. Der Verlauf beweist deshalb weder, welches Dateiformat betroffen ist, noch dass eine andere Copilot-Version die Datei verwendet, verändert oder den OneDrive-Zugriff blockiert. Dafür braucht man die tatsächliche Datei oder mindestens ihren Namen, Dateityp, Speicherort und die genaue Fehlermeldung.

Im GitHub-Projekt existieren bereits wichtige Grundlagen: ein Research-Inbox-Verfahren, ein Research-Signal-Schema, ein Game-State-Schema, ein Knowledge-Node-/Evidence-Modell, LUMINI mit Model IR, ein Dual-Interface-Konzept für Konsole, JSONL und Canvas sowie Regeln für faire Gamification. Wir sollten diese Teile verbinden, nicht neu erfinden.

Die neue Designidee ist ein Quellen-Eingang für KI-Transkripte und Anhänge. Er speichert die Herkunft, den Zugriffszustand und den Prüfstatus jedes Dokuments. Aus einem Transkript werden einzelne Aussagen extrahiert und als Quellenbericht, bestätigte Tatsache, Interpretation, Modell, Hypothese, offene Frage oder Fiktion gekennzeichnet. Anschließend werden sie mit vorhandenen Wissensknoten und Quests verknüpft.

Für die Spielarchitektur trennen wir physische Entitäten von entscheidungsfähigen Agenten. Eine Massekugel ist nicht automatisch ein denkendes Wesen. Ein Agent kann eine physische Unit steuern, beobachten, planen und handeln. Ein Planeswalker ist am besten ein Agent mit expliziten Berechtigungen für mehrere Worlds und Übergänge zwischen ihnen, nicht eine allmächtige Sonderklasse.

Der gemeinsame Loop lautet: Beobachten, entscheiden, handeln, Aktionen auflösen, Weltzustand aktualisieren, messen, lernen und den nächsten Schritt vorschlagen. XP belohnt nachvollziehbare Erkenntnisse, reproduzierbare Tests, hilfreiche Kritik und gute Erklärungen – nicht Nachrichtenmenge, Onlinezeit oder bloße Zustimmung. Pausen und unfertige Quests bekommen keine Strafe.

Das Gravity Lab bleibt eine spezialisierte Physik-Engine. Seine Zeitsteuerung, N-Body-Verfahren, Massenmodule und Symmetrieanalysen werden über versionierte Schnittstellen in Worlds eingebunden. Für große Körperzahlen bleibt die direkte Paarberechnung die Referenz; Baumverfahren müssen bei gleicher Genauigkeit, Laufzeit und Erhaltungsgrößen verglichen werden.

## 1. Was der Copilot-Dialog tatsächlich belegt

### SOURCE_REPORT

Der eingefügte Verlauf enthält:
- die Bitte, eine angeblich angeschlossene Datei zu prüfen;
- die Antwort, dass in diesem Gespräch keine auslesbare Datei sichtbar sei;
- fünf angebotene Unterstützungsfelder: Datei-/Zugriffsanalyse, Copilot-Kontext, Matrixgame-Konzeption, intelligente Simulation und Build-&-Loop-Programmierung;
- eine Liste möglicher OneDrive-Ursachen und erste Prüfschritte;
- die vorgeschlagene Spielschleife: Observe → Decide → Act → Learn → Update.

### OPEN / UNKNOWN

Nicht festgestellt sind:
- die betroffene Datei, deren Inhalt, Dateiendung, Dateigröße oder Prüfsumme;
- ob sie lokal, online-only, in OneDrive Personal, OneDrive for Business oder SharePoint gespeichert ist;
- ob die OneDrive-App läuft, pausiert ist oder einen Synchronisationsfehler zeigt;
- ob ein Berechtigungsproblem, ein gesperrtes Dokument, ein nicht unterstützter Editor oder ein beschädigter Dateizustand vorliegt;
- ob eine andere Copilot-Version mit der Datei interagiert hat.

**Sicherheitsregel:** Aus „Datei ist für Copilot in diesem Chat nicht sichtbar“ darf nicht „eine andere KI benutzt die Datei“ oder „eine KI sperrt OneDrive“ abgeleitet werden.

## 2. Anschluss an vorhandene Matrixgame-Bausteine

Diese Quellen und Verträge existieren im Repository bereits und sollten die Grundlage bilden:

| Vorhandener Baustein | Zuständigkeit | Konsequenz für diesen Vorschlag |
|---|---|---|
| docs/RESEARCH_INBOX_AND_QUEST_ROUTER.md | Quelle erfassen, Claims trennen, querverlinken und ACTIVE_QUEST/BACKLOG/WATCHLIST/ARCHIVE zuweisen | KI-Transkripte werden als Research Signals aufgenommen; kein neues Projekt allein wegen einer interessanten Idee |
| matrixgame-protocol/research-signal.schema.json | Quellenmetadaten, Claim-Status, Crosslinks und Routing | Schema erweitern oder ergänzen, nicht parallel ein unverbundenes Inbox-System schaffen |
| docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md | stabile Wissensknoten, Belegstatus, Provenienz und Revisionshistorie | Aussagen aus Gesprächen werden einzeln und nachvollziehbar gespeichert |
| matrixgame-protocol/game-state.schema.json | versionierter gemeinsamer Game State mit Prioritäten, Metriken, Quests und Events | Quest- und Spielzustände bleiben getrennt von wissenschaftlichen Model IRs |
| docs/LUMINI_COMPILER_SIMULATION_AND_CAREER_ENGINE_2026-11-07.md und LUMINI Formula Compiler MVP | menschlich lesbare Modellbeschreibung → Parser/Typprüfung → Model IR → Engine → Result | KI darf Vorschläge formulieren; Parser, Einheitenprüfung, Tests und menschliche Freigabe bleiben maßgeblich |
| docs/INFINITE_CANVAS_DUAL_INTERFACE_AND_QUALITY_MODEL_2026-11-11.md | ein kanonischer Snapshot für Human Console, JSONL und Canvas | Grafik und Text lesen denselben Snapshot; die Canvas-Ansicht verändert die Physik nicht |
| docs/LEARNING_QUESTS_AND_GAMIFICATION.md | freiwillige Lernquests und verantwortliche Belohnungen | XP an überprüfbare Beiträge knüpfen und keine Strafen für Pausen einsetzen |
| docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md | additive, testbare Änderungen, Prioritäten, Review-Gates und Kontinuität | neue Integration als kleiner PR mit Tests und Dokumentation; keine unreviewten Merge-Aktionen |

### Gravity Lab / GitHub-Snapshot vom 31.12.2026

- Draft PR #349 — Adaptive 3D Gravity Lab ist laut Live-Metadaten offen, Draft und nicht gemergt.
- Issue #350 — 51-point precision audit and parameter/convergence sweep ist offen.
- PR #349 dokumentiert eine 51-Punkt-Geometrie, N-Body-Tests, direkte Kraftsummation, Barnes–Hut-Prototypen und einen gegenseitigen Cell-Cell-Baumansatz. Die dokumentierten Ergebnisse haben unterschiedliche Genauigkeits-, Laufzeit- und Erhaltungseigenschaften.
- Die 51 Punkte sind ein geometrisches Modell. Zweite-Moment-Isotropie beweist keine vollständige Kugelsymmetrie; höhere Momente zeigen verbleibende kubische Anisotropie.
- Das Gravity Lab bleibt ein dimensionsloses Newton-Modell, sofern nicht explizit SI-Einheiten und ein validiertes physikalisches Modell angegeben sind. Es ist kein Protonen- oder Atommodell.

Links:
- https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/349
- https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/350

**Versionshinweis:** Der PR ist ein gestapelter Draft. Vor Codeänderungen sind seine tatsächliche Branch-Ancestry, Head-SHA, Checks und die Abhängigkeiten zu übergeordneten PRs erneut zu prüfen. Dieses Dokument ändert oder merged PR #349 nicht.

## 3. Neue Integrationsschicht: Transcript & Attachment Intake

Der Copilot-Chat sollte als ResearchSignal mit source.kind = conversation erfasst werden. Für Anhänge braucht es einen zusätzlichen kleinen Manifest-Vertrag.

### 3.1 TranscriptSource

~~~json
{
  "sourceId": "source.copilot-chat.2026-12-31",
  "provider": "Microsoft Copilot",
  "capturedAt": "2026-12-31T10:49:00+01:00",
  "captureMethod": "user_pasted_transcript",
  "contentStatus": "transcript_only",
  "sourceUrl": null,
  "permissionStatus": "user_supplied_for_analysis",
  "notes": "The transcript says no readable attachment was visible in the Copilot session."
}
~~~

### 3.2 AttachmentManifest

~~~json
{
  "attachmentId": "attachment.unknown.001",
  "displayName": null,
  "mediaType": null,
  "sizeBytes": null,
  "sha256": null,
  "availability": "not_attached_to_transcript",
  "parseStatus": "not_attempted",
  "accessStatus": "unknown"
}
~~~

Allowed availability values should distinguish at least:
- attached_and_readable
- attached_but_parse_failed
- referenced_but_not_attached
- online_only_unavailable
- permission_denied
- not_attached_to_transcript
- unknown

Do not infer a filename, format or content when it is absent. If the file is later uploaded, create a new evidence record and link it to the transcript; do not silently rewrite the earlier observation.

### 3.3 ClaimRecord

Each extracted claim records:
- stable claimId;
- exact quote or faithful paraphrase;
- source message index or source span;
- epistemic status (SOURCE_REPORT, INDEPENDENTLY_CORROBORATED, INTERPRETATION, MODEL, HYPOTHESIS, SPECULATION, FICTION_SCENARIO, CREATIVE_SIGNAL, OPEN);
- evidence references;
- reviewer state;
- links to existing Knowledge Nodes and Quests.

A model-generated claim does not become corroborated merely because another model repeats it. Independent source checks or reproducible tests are needed.

## 4. Unit- und World-Modell: Verantwortlichkeiten trennen

### 4.1 Entity / Unit

Eine Entity ist ein Objekt in einer World. Eine physikalische Unit trägt physikalische Zustandsgrößen; ein Agent ist eine separate Fähigkeit oder Komponente, die beobachten und handeln kann.

~~~json
{
  "entityId": "entity.masspoint.001",
  "worldId": "world.gravity-lab",
  "kind": "physical_body",
  "position": {"x": 0.0, "y": 1.0, "z": 0.0, "unit": "model_length"},
  "velocity": {"x": -0.1, "y": 0.0, "z": 0.0, "unit": "model_length/model_time"},
  "mass": {"value": 1.0, "unit": "model_mass"},
  "variables": [],
  "relations": []
}
~~~

Eine Unit sollte Masse, KI-Identität, Emotionen, Gedächtnis, Ziele und Bewusstsein nicht in einer überladenen Klasse vermischen. Nutze Komposition:

- PhysicalComponent: Masse, Ladung, Position, Impuls, Kollisions- und Wechselwirkungseigenschaften.
- AgentComponent: Policy-ID, Beobachtungsberechtigungen, Aktionsraum, optionaler Speicherverweis.
- SocialComponent: Gruppenmitgliedschaft und Beziehungslinks.
- GameComponent: Fraktion, Level, Gesundheit, Inventar und Queststatus.
- ProvenanceComponent: Quelle, Erzeugungsmethode, Modellversion und Grenzen der Evidenz.

Nicht jede Entity besitzt jede Komponente. Ein Massepunkt hat nicht automatisch Handlungsfähigkeit; ein menschlicher oder KI-Teilnehmer muss nicht als Newtonscher Punktkörper modelliert werden.

### 4.2 WorldSnapshot und Updates

Ein WorldSnapshot ist eine unveränderliche Ansicht eines committeten Zustands:

~~~json
{
  "schemaVersion": "1.0.0",
  "worldId": "world.gravity-lab",
  "tick": 120,
  "simulationTime": {"value": "0.012", "unit": "model_time"},
  "localTimeScale": 1.0,
  "entities": [],
  "relations": [],
  "events": [],
  "runManifestRef": "run.gravity.seed42"
}
~~~

Nutze BigDecimal oder eine Decimal-String-Repräsentation für aufsummierte Makrozeit, wenn erforderlich. Positionen und Vektoren können zunächst double bleiben, bis ein konkretes Modell höhere Präzision benötigt. Eine winzige Makro-Zeiteinstellung garantiert nicht, dass double-Ortsupdates jede zugehörige Verschiebung auflösen können.

### 4.3 Local, Global und Cross-World Updates

- Local tick: Eine World wird entsprechend ihrer eigenen Modellzeit und ihres Schedulers fortgeschrieben.
- World update: Zustandsänderungen werden atomar übernommen und als neuer Snapshot veröffentlicht.
- Global update: Koordiniert Events oder Regelrevisionen zwischen ausgewählten Worlds; überschreibt lokale Zustände nicht ohne explizite Konfliktregel.
- Planeswalker: Ein Agent oder Wesen mit expliziten Berechtigungen, mehrere Worlds zu beobachten oder dort zu handeln, einschließlich erlaubter Portalübergänge. Jeder Übergang ist ein Event mit Quell-World, Ziel-World, Tick, Aktion und Autorisierung.
- World hierarchy: Parent-/Child-Verbindungen beschreiben Einschluss oder Szenarioverzweigung. Sie bedeuten nicht, dass alle Child-Worlds dieselbe physikalische Zeitskala verwenden.

Ein Planeswalker ist somit ein Cross-World-Capability-Profil und kein Bypass für Sicherheits-, Datenschutz- oder Spielregeln.

## 5. Deterministischer Game Loop

Empfohlene Tick-Transaktion:

1. SNAPSHOT: den committeten Zustand einfrieren, den alle Akteure in diesem Tick lesen.
2. OBSERVE: Agenten erzeugen Beobachtungen gemäß ihren Berechtigungen und Sensorregeln.
3. PLAN: Strategien erzeugen mögliche Aktionen.
4. DECIDE: eine Aktion wird gewählt; der Decision Trace speichert Eingaben und Policy-Version.
5. RESOLVE: Konflikte, Ressourcenlimits und gleichzeitige Aktionen werden deterministisch aufgelöst.
6. COMMIT: alle akzeptierten Änderungen atomar anwenden.
7. EMIT_EVENTS: typisierte Events mit Quelle, Ziel, Tick und Provenienz anhängen.
8. MEASURE: Statistiken und Qualitätsprüfungen aktualisieren.
9. WORLD_UPDATE: den nächsten unveränderlichen Snapshot veröffentlichen.
10. LEARN / ROUTE: eine Quest, einen Test oder ein Dokumentationsupdate vorschlagen; generierten Code nicht automatisch ausführen oder veröffentlichen.

Physikintegration ist eine Engine-Phase in diesem Loop. KI-Züge, Quests und UI-Redraws lösen keine jeweils versteckten zusätzlichen Physikupdates aus.

## 6. Quest, XP und Improvement-Regeln

Optionale GAME-MODEL-Beiträge:
- +5: klare testbare Frage mit Scope und Annahmen;
- +10: nachvollziehbare Quellenzusammenfassung mit Attribution;
- +10: Einheitenprüfung, Schema-Validierung oder reproduzierbare Konfiguration;
- +15: bestandener Regressionstest oder unabhängig reproduziertes Ergebnis;
- +15: nützliches Gegenbeispiel oder sorgfältiges Peer Review;
- +10: dokumentiertes negatives Ergebnis, das wiederholte Arbeit verhindert;
- +15: verständliche Erklärung, die ein anderer Lernender erfolgreich verwenden kann.

Schutzregeln:
- keine XP für Nachrichtenmenge, Onlinezeit oder automatische Zustimmung;
- keine Strafe für verpasste Tage, Erholung, Unsicherheit oder unfertige Quests;
- keine öffentlichen Ranglisten mit persönlichen oder sensiblen Lerninformationen;
- keine Belohnung für unbelegte Wissenschaftsbehauptungen oder riskante Experimente;
- XP beschreibt Spielbeiträge, nicht Intelligenz, Gesundheit, Bewusstsein oder menschlichen Wert;
- eine Quest ist erst abgeschlossen, wenn Ergebnis und Akzeptanzkriterien erfüllt sind.

Der Loop bleibt Build → Connect → Test → Reflect/Regenerate; der Nutzer kann an jeder Stelle pausieren.

## 7. Gravity Lab Integration

Gravity Lab sollte einen PhysicsEngineAdapter implementieren und typisierte WorldSnapshots veröffentlichen. Es sollte nicht Questverwaltung, Quellenaufnahme, Planeswalker-Berechtigungen oder globales World-Routing besitzen.

Empfohlene Engine-Grenze:
- PhysicsModel: Gleichungen, Einheiten, Wechselwirkungsgesetze und Gültigkeitsbereich;
- Integrator: feste/variable Schrittweite, Toleranz, Ereigniserkennung, akzeptierte/abgelehnte Schritte;
- ForceSolver: direkter Referenzsolver, target-local tree, mutual/conservation-aware tree oder später FMM;
- Scenario: Anfangszustand, Seed und Konfiguration;
- Diagnostics: Energie, linearer und angularer Impuls, Minimalabstand, Kraftauswertungen, Schritte pro Sekunde und Symmetrietensoren;
- RunManifest: Code-Commit, Modellversion, Seed, Einheiten, Parameter und Integrator-Policy.

Halte Modellzeit, Echtzeit-Pacing und Renderfrequenz getrennt:
- Modellzeit: physikalische oder dimensionslose Zeit, die der Integrator fortschreibt;
- Wall-clock pacing: wie schnell ein Batch für den Benutzer ausgeführt wird;
- Render rate: wie häufig das Canvas Snapshots zeichnet.

Ein Benutzer kann einen großen Makro-Zeitsprung oder ein winziges Δt anfordern; der Integrator kontrolliert weiterhin interne Schritte. Ein großer äußerer Schritt darf Nahbegegnungserkennung und Genauigkeitskontrolle nicht umgehen. Für viele Körper Solver bei gleichem Kraftauswertungsbudget und gleicher Genauigkeit vergleichen; ein Tree-Solver ist nicht automatisch schneller, nur weil er weniger Paarinteraktionen zählt.

## 8. Fünf konkrete Unterstützungsmöglichkeiten

1. File Detective: eine hochgeladene Datei auf Format, Metadaten, Hash, Lesbarkeit und Parserfehler untersuchen; OneDrive-Konto-, Synchronisierungs- und Berechtigungssymptome getrennt klassifizieren.
2. AI Transcript Curator: Copilot-, Gemini- und ChatGPT-Gespräche in ResearchSignals und claim-level Knowledge Records mit Herkunft, Datum, Grenzen und Crosslinks umwandeln.
3. Matrixgame Architect: versionierte Entity-, Unit-, Agent-, World-, Event-, Quest- und Planeswalker-Verträge entwerfen und validieren; vorhandene Schemas wiederverwenden.
4. Simulation Engineer: Gravity Lab, Spielwelten und KI-Agenten über Adapter, reproduzierbare RunManifests und benchmarkte Update-Loops verbinden.
5. Quest and Test Designer: aus einer Forschungsfrage eine kleine Quest mit messbarem Ergebnis, Regressionstests, optionalen XP und einer Vorlesezusammenfassung machen.

## 9. OneDrive: vorsichtiger Diagnosepfad

Der Copilot-Verlauf enthält nur Hypothesen und allgemeine Vorschläge. Eine echte Diagnose benötigt die konkrete Fehlermeldung und den Status der Datei.

Empfohlene Reihenfolge:
1. Eine unabhängige Kopie wichtiger lokaler Dateien sichern, bevor Synchronisierung oder Berechtigungen geändert werden.
2. OneDrive-Cloudsymbol prüfen: Synchronisierung pausiert, ausstehend oder mit Fehler?
3. Angemeldetes Microsoft-Konto und Speicherort prüfen: OneDrive Personal, OneDrive Arbeit/Schule oder SharePoint?
4. Dateistatussymbol kontrollieren. Microsoft dokumentiert: Eine blaue Wolke bedeutet online-only; zum Öffnen ist eine Internetverbindung erforderlich. Ein grünes Häkchen kennzeichnet eine lokal verfügbare Datei.
5. Versuchen, dieselbe Datei mit demselben Konto über OneDrive im Web zu öffnen. Funktioniert der Webzugriff, aber der lokale Editor nicht, dann lokale Synchronisierung, Dateizuordnung, Editor-Kompatibilität oder veraltete lokale Kopie untersuchen.
6. Freigabeberechtigungen des Ordners und der Datei prüfen. Sichtbarkeit eines Ordners beweist keine Schreibberechtigung des aktuellen Kontos.
7. Pausierte Synchronisierung fortsetzen und den konkreten Fehler lesen, bevor der Client zurückgesetzt wird.
8. OneDrive-Reset als späteren Reparaturschritt behandeln: Microsoft sagt, dass dabei Synchronisierungsverbindungen getrennt und eine vollständige Synchronisierung gestartet werden. Ein Reset ist keine erste Reaktion auf einen unbekannten Berechtigungsfehler.

Microsoft-Referenzen:
- https://support.microsoft.com/en-us/sharepoint/sync/work-with-synced-files-in-file-explorer
- https://support.microsoft.com/de-de/onedrive/fix-onedrive-sync-problems
- https://support.microsoft.com/en-us/onedrive/how-to-pause-and-resume-onedrive-sync
- https://support.microsoft.com/de-de/onedrive/reset-onedrive
- https://support.microsoft.com/en-us/microsoft-365-copilot/how-microsoft-365-copilot-pages-works

Microsoft beschreibt Copilot Pages als Zugriff auf Microsoft-365-Inhalte, die der Nutzer selbst ansehen darf, darunter OneDrive und SharePoint. Das beschreibt eine Produkt-Berechtigungsgrenze. Es beweist nicht, dass eine bestimmte Datei durch eine andere Copilot-Instanz geöffnet wurde oder dass Copilot eine Zugriffsverweigerung verursacht hat.

## 10. Kleinster nächster Implementierungsschritt

Nicht das ganze Multiversum auf einmal bauen. Der kleinste nützliche Schritt ist:

1. Ein AttachmentManifest-Schema und ein Transcript-Capture-Beispiel hinzufügen.
2. Ein vom Nutzer bereitgestelltes Copilot-Transkript validieren und den fehlenden Anhang ausdrücklich markieren.
3. Das ResearchSignal mit vorhandenen Research-Inbox- und Knowledge-Node-Strukturen verknüpfen.
4. Eine Beispiel-World mit zwei physischen Entities und einem beobachtenden Agenten anlegen.
5. Ein deterministisches Tick-Event und einen unveränderlichen WorldSnapshot ausgeben.
6. Eine read-only Canvas-Ansicht und einen kurzen Konsolenbericht aus demselben Snapshot erzeugen.
7. Einen Test hinzufügen, der beweist, dass fehlende Anhänge UNKNOWN bleiben und nicht aus Chattext erraten werden.

**Definition of done:** Ein weiterer Contributor kann den Quellenrecord reproduzieren, Copilot-Bericht und bestätigte Fakten unterscheiden, eine kleine World laden, einen deterministischen Tick ausführen und erkennen, welche Funktionen implementiert beziehungsweise nur vorgeschlagen sind.

## 11. Provenienz und Status dieses Dokuments

- Copilot-Transkript: SOURCE_REPORT, vom Nutzer eingefügter Inhalt, 31. Dezember 2026.
- Fehlender Original-Anhang: OPEN / UNKNOWN.
- Vorhandene Repository-Architekturen: Repository-Dokumentation, geprüft am 31. Dezember 2026.
- Neue Transcript-/Attachment-Intake- und Unit-/World-Kompositionsdetails: PROPOSED.
- Es wird nicht behauptet, dass die neu vorgeschlagenen Verträge bereits implementiert sind.
