# Matrixgame Portfolio- und Ressourcenplan — 22. Dezember 2026

**Version:** 0.1  
**Status:** Arbeitsentwurf zur Prüfung; keine Verpflichtung und keine Erfolgsgarantie  
**Interpretation:** Die Formulierung „Gartenplan“ wird hier als **Gantt-/Zeitplan** für Wohn-, Arbeits- und Projektstruktur interpretiert. Ein wörtlicher Garten-/Pflanzplan ist nicht Gegenstand dieses Dokuments.

## 1. Zweck und Leitprinzip

Der Plan soll die verfügbare Zeit und Energie auf wenige überprüfbare Projekte verteilen, stabile Lebens- und Arbeitsbedingungen unterstützen und aus den Ergebnissen ein nachvollziehbares Portfolio aufbauen. Er trennt:

1. **Lebens- und Wohnbasis:** administrative Aufgaben, verlässliche Unterlagen, wiederkehrende Verpflichtungen und tatsächliche Ressourcenlage.
2. **Einkommen und Qualifikation:** Bewerbungswege, Weiterbildung, Arbeitsmarktanforderungen und Portfolio-Nachweise.
3. **Produktentwicklung:** kleine sichtbare Softwareprodukte mit reproduzierbaren Tests.
4. **Forschung und Simulation:** klar abgegrenzte Modelle, Datenquellen und Validierung.

Öffentliche Projektdokumentation enthält keine privaten Wohn-, Gesundheits-, Behörden- oder Kontaktdaten. Individuelle Lebensplanung bleibt in einem privaten lokalen Dokument.

## 2. Status quo am 22.12.2026

### Repositories und Referenzprojekte

Die folgenden GitHub-Pull-Requests sind bei der Bestandsaufnahme offen und als Entwurf markiert; sie sind nicht Teil von `main`.

| PR | Inhalt | beobachteter Stand | Integrationsgrenze |
|---|---|---|---|
| #293 | Cognitive Lab + generischer Condition Quest | 29 neue Condition-Quest-Assertions und lokaler 5-Tab-GUI-Smoke-Test erfolgreich; GitHub Actions Run #51093395790 erfolgreich (Core-Selbsttests, Condition Quest und GUI-Smoke-Test) | Condition DSL, gewichtete Regeln, Sudoku-Adapter, Undo, Zeitlimit und lokaler Highscore; Nutzer hatte die ursprüngliche GUI am 22.12. als funktionierend bestätigt, neuer 5. Tab noch separat zu prüfen |
| #290 | Existence Loop / Entscheidungsdiagnostik | GitHub Actions erfolgreich | eigenständiger Referenzkern, kein allgemeines Bewusstseinsmodell |
| #289 | Strategische Operationen für Infinity Canvas | Sparse-Checkout-Fix angewendet; GitHub Actions Run #51078451683 erfolgreich: Checkout, Java-17-Setup, strenge Kompilierung und deterministische Taktiktests | gestapelt auf #288; Tests grün, Live-Integration bleibt separat zu prüfen |
| #288 | Turm-Feuerkontrolle und Combat-Quests | GitHub Actions erfolgreich | isolierter Referenzkern und HTML-Lab; nicht live verdrahtet |
| #286 | Zerstörbare Gebäude / Bauplätze | 78 Assertions, CI erfolgreich laut PR-Nachweis | gestapelt auf Round-Body-Physik; nicht live verdrahtet |
| #278 | Startskript für Collision Viewer | PR offen | startet lokalen read-only HTML-Viewer; keine Live-Simulation |
| #277 | 2D-Disk-/3D-Sphere-Kollisionen | 35 Assertions und früherer CI-Lauf erfolgreich dokumentiert | Snapshot-Demo; keine Live-Integration in Infinity Canvas |

**Wichtige Korrektur der Produktannahme:** Ein Java-JAR öffnet nur dann ein Fenster, wenn es als Desktop-GUI-Anwendung gebaut wurde. Das bisherige Round-Body-Demo-JAR erzeugt einen JSON-Snapshot; es ist kein Canvas-Programm. Der Viewer benötigt den separaten lokalen Start über das Windows-Batchskript in PR #278. Auch dieser Viewer ist read-only und zeigt keinen laufenden Unit-Kampf.

### Externe Entwicklungsarbeit

Ein anderer Coding-Agent (Mistral in VS Code) bearbeitet aktuell das Infinity-Canvas-Projekt. Dessen lokale Änderungen sind in diesem Plan **nicht als vorhanden oder getestet** markiert, bis sie als Commit, Patch oder reproduzierbarer Build vorliegen. Vor Änderungen an gemeinsamen Dateien ist ein Abgleich der Branches und Dateipfade erforderlich.

## 3. Portfolio-Zielbild

Das Portfolio soll zunächst drei nachvollziehbare Demonstratoren liefern:

- **Cognitive Lab GUI:** ein sichtbares, lokal startbares Desktop-Programm für Logik, Sudoku, Gleichungssysteme und Modellvergleich.
- **Physics / Collision Viewer:** eine reproduzierbare Visualisierung mit dokumentierter Trennung von physikalischem Modell, Game-Damage-Regel und Rendering.
- **Infinity Canvas:** eine spielbare Echtzeit-Simulation, in der Eingaben, Unit-Zustände, Kollisionen, Ressourcen und KI-Entscheidungen über einen gemeinsamen Ereignis- und Snapshot-Vertrag laufen.

Darauf aufbauend kann ein viertes Demonstrator-Modul entstehen:

- **Goal & Evidence Planner:** Ziele in abhängige Arbeitspakete zerlegen, Aufwand prognostizieren, Hypothesen mit Messungen vergleichen und nach jeder Iteration Planwerte aktualisieren.

Ein Portfolio kann die Chancen für bezahlte Arbeit, Projektaufträge oder eine geförderte Weiterbildung verbessern, garantiert aber weder Aufträge noch Einnahmen. Jede Präsentation soll belegbare Artefakte, Build-Anleitungen, Tests und die eigene tatsächliche Rolle zeigen.

## 4. Priorisierung: transparent statt intuitiv

Projekte werden mit einer gewichteten Skala von 1 bis 5 beurteilt:

| Kriterium | Gewicht | Leitfrage |
|---|---:|---|
| Nutzen / Wirkung | 0,25 | Welches reale Problem wird gelöst? |
| Wiederverwendung | 0,20 | Können andere Module oder Personen den Baustein nutzen? |
| Beschäftigungswert | 0,20 | Belegt das Ergebnis übertragbare, nachgefragte Fähigkeiten? |
| Testbarkeit | 0,15 | Sind Erfolg und Fehler reproduzierbar messbar? |
| Motivation / Lernwert | 0,10 | Ist das Vorhaben interessant genug, um dranzubleiben? |
| Machbarkeit | 0,10 | Ist ein klarer, kleiner Abschluss mit verfügbaren Ressourcen möglich? |

`Score = Σ(Gewicht × Bewertung)`, maximal 5,0.

Zusätzliche Gates (nicht durch Punkte kompensierbar):
- Kein Merge ohne nachvollziehbare Tests und Review.
- Keine Integration ohne klaren Datenvertrag und Rückfallmöglichkeit.
- Keine wissenschaftliche Aussage ohne Quellen, Einheiten, Gültigkeitsbereich und Validierung.
- Keine medizinische oder psychologische Wirksamkeitsbehauptung aus Spielwerten oder synthetischen Modellen.
- Keine Veröffentlichung privater Wohn-, Gesundheits-, Behörden- oder Kontaktdaten.

Motivation wird nicht als feststehende Eigenschaft vorausgesetzt. Die Hypothese „sichtbare, kurze Fortschritte fördern die Fortsetzung“ wird über freiwillige Session-Notizen (Interesse, Energie, Friktion und Abschlussstatus) geprüft, nicht als Diagnose oder Persönlichkeitsmessung behandelt.

## 5. Gantt-Plan / Sequenz der Arbeitspakete

Kalenderfenster sind vorläufige Zielkorridore. Sie berücksichtigen, dass um Weihnachten/Jahreswechsel Verfügbarkeit und Behördenöffnungszeiten eingeschränkt sein können. Aufwand wird in Personenstunden angegeben und muss nach realen Sessions neu geschätzt werden.

| Arbeitspaket | Zeitraum (Ziel) | Aufwand (PERT-Band) | Abhängigkeit | Ergebnis / Definition of Done |
|---|---|---:|---|---|
| W0 — Wohn- und Lebensbasis privat aktualisieren | 22.–28.12. | 0,5–1,5 h | keine | aktuelle Wohn-/Haushaltsdaten, wiederkehrende Kosten, Fristen und offene Rückmeldungen privat verifiziert; keine privaten Angaben im öffentlichen Repo |
| W1 — Cognitive Lab GUI | 22.–27.12. | 2–4 h | PR #293 | fünf GUI-Tabs einschließlich Condition Quest; Windows-Startanleitung; Build- und Headless-Smoke-Test; neuer Condition-Quest-Tab separat am Desktop geprüft |
| W1Q — Condition Quest Engine und Sudoku-Adapter | 22.–29.12. | 3–5 h | W1, PR #293 | generische Condition DSL; RISING_EDGE und COUNT_INCREASE; positive/negative Punkte; Schweregrad und Fundamental-Gates; Zeitlimit; Undo mit monotonic clock; 29 Assertions und Highscore-JSONL |
| W2 — Collision Viewer starten und dokumentieren | 27.12.–03.01. | 1–2 h | PR #277/#278 | Batch-Start auf Windows; Viewer lädt Snapshot; JSON und Canvas-Ansicht verifiziert; read-only Grenze klar |
| W3 — Infinity-Canvas Integrationsvertrag | 04.–10.01. | 3–6 h | W2, Mistral-Patch-Review | WorldSnapshot/Event-Adapter entworfen; kein doppelter Collision-Solver; Feature-Flag und reproduzierbarer Vergleichslauf |
| W4 — KI-Taktik und Kampf-Szenarien | 11.–17.01. | 3–6 h | W3; PR #288/#289 | Seeded Tests für Bewegung, Zielauswahl, Feuerkontrolle, Kollision und Stalemate; #289-CI-Fehler geklärt |
| W5 — Goal & Evidence Planner | 18.–24.01. | 3–5 h | Cognitive Lab / Existence Loop | Aufgaben-DAG, PERT-Aufwand, bedingte Wahrscheinlichkeiten, Evidenzlabel, Forecast-vs-Actual-Report |
| W6 — Portfolio und Bewerbungsunterlagen | 25.–31.01. | 3–5 h | W1–W5 | 2–3 präsentierbare Demos, kurze technische Fallstudien, nachvollziehbare persönliche Beitragsliste und zielgerichtete Bewerbungsfassung |
| W7 — Domänenspezifische Wissenschaftsadapter | ab Februar | 6–12 h je Adapter | W5, Daten/Quellen | zunächst ein enges Beispiel (z. B. Enzymkinetik oder Populationsmodell); Einheiten, Datenprovenienz, Gültigkeitsbereich und Benchmarks |

### Zeitachsen-Ansicht

```mermaid
gantt
    title Matrixgame Portfolio — vorläufiger Arbeitsplan
    dateFormat YYYY-MM-DD
    axisFormat %d.%m.
    section Lebensbasis
    W0 Privat aktualisieren :w0, 2026-12-22, 7d
    section Sichtbare Demonstratoren
    W1 Cognitive Lab GUI :w1, 2026-12-22, 6d
    W1Q Condition Quest Engine :w1q, 2026-12-22, 8d
    W2 Collision Viewer :w2, 2026-12-27, 7d
    section Infinity Canvas
    W3 Snapshot/Event Adapter :w3, 2027-01-04, 7d
    W4 Taktik und Kampf-Validierung :w4, 2027-01-11, 7d
    section Planung und Portfolio
    W5 Goal & Evidence Planner :w5, 2027-01-18, 7d
    W6 Portfolio und Bewerbungen :w6, 2027-01-25, 7d
    section Forschung
    W7 Erster Wissenschaftsadapter :w7, 2027-02-01, 14d
```

### Iterationsregel

Nach jeder Arbeitsphase werden tatsächliche Zeit, unerwartete Hindernisse, Tests, Nutzerfeedback und nächste Abhängigkeiten aktualisiert. Nicht abgeschlossene Arbeit wird nicht als Misserfolg gewertet; sie wird mit neuem Umfang und neuer Prognose versehen. Wichtiger als Aktivitätsmenge ist ein reproduzierbares, vorzeigbares Ergebnis.

## 6. Prognose von Aufwand und Erfolgswahrscheinlichkeit

Für Aufwände werden drei Schätzungen genutzt:

- O = optimistische Dauer,
- M = wahrscheinlichste Dauer,
- P = pessimistische Dauer.

PERT-Erwartungswert:

`T = (O + 4M + P) / 6`

Die Bandbreite bleibt sichtbar; der Erwartungswert ist keine Zusage.

Die Erfolgswahrscheinlichkeit einer abhängigen Kette wird als bedingte Wahrscheinlichkeit notiert:

`P(A ∩ B ∩ C) = P(A) × P(B|A) × P(C|A,B)`

Ein einfaches Multiplizieren einzelner Prozentwerte ist nur gerechtfertigt, wenn Unabhängigkeit begründet ist. Anfangswerte werden als niedrig/mittel/hoch oder als begründete Bandbreite erfasst. Nach ausreichend vielen eigenen Projektdaten kann eine Kalibrierung anhand der Prognosefehler erfolgen.

Jeder Planungsdatensatz sollte enthalten:
- `estimate_id`, Datum und Version der Schätzmethode,
- Aufgaben-ID, Ergebnisdefinition und Abhängigkeiten,
- optimistische / wahrscheinliche / pessimistische Aufwandsschätzung,
- angenommene Erfolgswahrscheinlichkeit samt Begründung,
- tatsächliche Zeit, Blocker und Testergebnis,
- Forecast Error und eine kurze Ursachenanalyse,
- Evidenzklasse (FACT / MODEL / HYPOTHESIS / OPEN).

## 7. Income- und Qualifikationspfad

Der Einkommenspfad wird nicht auf einen einzelnen Traumjob verengt:

1. **Kurzfristig:** reale, bezahlte Einstiegs- und Supportrollen mit überschaubarem Anforderungsprofil prüfen; Arbeitszeit, Pendelweg, Ausbildung, Schicht- und Belastungsanforderungen müssen zur tatsächlichen Situation passen.
2. **Mittelfristig:** durch Cognitive Lab und Infinity-Canvas-Testprotokolle Fähigkeiten in Java, Testautomatisierung, Fehleranalyse, Dokumentation und Datenverarbeitung nachweisen.
3. **Qualifizierung:** Förder- oder Weiterbildungsschritte erst nach schriftlicher Klärung von Voraussetzungen, Zuständigkeit, Dauer und Finanzierung planen.
4. **Projektarbeit:** erst nach einem stabilen Demo- und Dokumentationspaket kleinere bezahlte Aufträge oder Zusammenarbeit ansprechen. Open-Source-Beiträge sind ein Kompetenznachweis, nicht automatisch ein Umsatzkanal.

Jede Stelle wird als `OPEN_VERIFIED`, `UNVERIFIED` oder `CLOSED` eingestuft, mit Prüfdatum und Arbeitgeber-URL. Eine Jobbörsenanzeige allein ist noch kein Beleg, dass der Arbeitgeber Bewerbungen annimmt.

### Marktprüfung am 22.12.2026 (Arbeitgeberseiten direkt geprüft)

| Rolle | Status / Ort | beobachtete Anforderungen | Einordnung |
|---|---|---|---|
| Telespazio Germany — IT Support Specialist (L1/L2) | Arbeitgeberboard: offen; Darmstadt, Europahaus; Vollzeit, vor Ort; Anzeige 03.12.2026 | solide L1/L2-Service-Desk-Erfahrung, Identity & Access Management, Virtual Desktop/Virtualisierung, Hardware-Reparatur sowie Asset-/Inventarverwaltung; Englisch fließend, Deutsch von Vorteil | Erfahrungsorientierte Rolle, kein belegter Junior-Einstieg. Gehalt in der geprüften Anzeige nicht ausgewiesen. [Arbeitgeberanzeige](https://leonardocompany.wd3.myworkdayjobs.com/LeonardoCareerSite/job/DE---Darmstadt---Europahaus/IT-Support-Specialist--L1-L2-_R0035915) |
| Covetrus — IT Support Specialist | Arbeitgeberboard: offen; Darmstadt-Büro mit Hybrid-/Remote-Anteil; Vollzeit; Anzeige 15.12.2026 | IT-Ausbildung/Studium oder gleichwertige Kombination; 1–2 Jahre IT-Service-Desk und Kundenservice; Okta, Microsoft 365, Windows 11, Ticketing (idealerweise Jira); Deutsch fließend, gutes Englisch | Inhaltlich interessanter lokaler Hybridpfad, aber Berufserfahrung wird verlangt. Gehalt nicht beziffert. [Arbeitgeberanzeige](https://covetrus.wd5.myworkdayjobs.com/CovetrusCareers/job/Germany-DE---Remote/IT-Support-Specialist_R-14941) |
| Döhler — Specialist IT Service Operations (Dispatching) | Arbeitgeberboard: offen; Darmstadt; Vollzeit; als remote markiert; Anzeige 26.10.2026 | IT-Ausbildung oder vergleichbar; praktische Erfahrung in Service Desk/Helpdesk/IT-Support; Windows/Microsoft 365, Ticketsysteme, IT-Service-Management, gute Deutsch- und Englischkenntnisse | Aufgaben umfassen Ticket-Triage/Dispatching, First-Level-Lösung, Benutzerrechte, Hardware-Rollouts und Dokumentation. Keine Juniorrolle ohne Erfahrungsgarantie; Vergütung nicht ausgewiesen. [Arbeitgeberanzeige](https://jobs.smartrecruiters.com/DohlerGmbH/744000157840889-specialist-m-w-d-it-service-operations) |
| Telespazio — MTG QA Engineer (fixed term) | Arbeitgeberboard: offen; Darmstadt, EUMETSAT; Vollzeit; befristet; Anzeige 18.12.2026 | abgeschlossenes technisches Hochschulstudium oder vergleichbar; QA-Prozesse, Integration/Verification/Validation, Reviews und Non-Conformance-Management | Möglicher mittelfristiger QA-/Test-Zielpfad, sofern Qualifikation und Erfahrung passen. [Arbeitgeberanzeige](https://leonardocompany.wd3.myworkdayjobs.com/LeonardoCareerSite/job/DE---Darmstadt---EUMETSAT/MTG-QA-Engineer--fixed-term-_R0036479) |

Die drei Anzeigen waren bei der direkten Prüfung am 22.12.2026 auf den Arbeitgeberseiten als offen gelistet. Das bestätigt nicht die persönliche Eignung. Lebenslauf, Ausbildung, tatsächliche Support-/QA-Erfahrung, Deutsch-/Englischniveau, zeitliche Belastbarkeit, Pendelweg und Arbeitszeitpräferenz müssen vor einer Bewerbung abgeglichen werden. Es wurde keine Bewerbung versandt. Die XING-Empfehlungs-E-Mail vom selben Tag enthielt überwiegend Vollzeitstellen in weit entfernten Orten und ist kein Ersatz für eine regionale Arbeitgeberprüfung.

## 8. Wissenschafts- und Simulationsgrenzen

Eine gemeinsame Software-Architektur kann Daten und Ereignisse zwischen Modulen transportieren. Sie vereinheitlicht nicht die Naturgesetze verschiedener Ebenen.

- Atomare, molekulare, Protein-/Biochemie-, Zell-, neuronale, Immun- und Alterungsmodelle benötigen eigene Zustandsgrößen, Einheiten, Mechanismen, Parameter und empirische Benchmarks.
- Ein Modelloutput ist eine Prognose, kein Messwert.
- Ein bestandener Softwaretest zeigt, dass der Code seine spezifizierte Regel erfüllt; er beweist nicht, dass die Regel die Realität korrekt beschreibt.
- Kausale Schlussfolgerungen erfordern alternative Hypothesen, Gegenbeispiele, geeignete Kontrollen und möglichst unabhängige Daten.
- Neurotransmitterwerte oder Spielpunkte dürfen nicht als direkte Messung von Stimmung, Bewusstsein oder medizinischem Nutzen ausgegeben werden.

## 9. Risiko- und Review-Register

| Risiko | Frühindikator | Gegenmaßnahme |
|---|---|---|
| Zu viele parallele Projekte | mehrere offene PRs ohne nutzbare Demo | WIP-Limit: höchstens zwei aktive Entwicklungsstränge |
| Agenten überschreiben Änderungen | dieselben Dateien in mehreren Branches | Branch-/Dateiabgleich und klare Ownership vor Integration |
| Konsolenprogramm wird mit GUI verwechselt | JAR ohne Fenster/Viewer | Artefakttyp im Namen und README; Windows-Starttest |
| Modell wird als Realität ausgegeben | keine Datenquelle/Einheit/Benchmark | FACT/MODEL/HYPOTHESIS trennen; empirische Gates |
| Beschäftigungserfolg wird überschätzt | Portfolio ohne Nutzer/Arbeitgeberfeedback | echte Stellenanforderungen und Bewerbungsfeedback prüfen |
| Private Daten gelangen ins öffentliche Repo | personenbezogene Inhalte in Demos/Logs | Public-Repo-Datensparsamkeit und Review vor Merge |

**Review-Rhythmus:** nach jedem abgeschlossenen Paket ein kurzer Review; alle vier Wochen die Prioritäten und Aufwandsschätzungen neu kalibrieren.

## 10. Konkrete nächste Aktionen

1. Cognitive Lab GUI als eigene, getestete Ergänzung zu PR #293 reviewen.
2. Unter Windows tatsächlich starten und bestätigen, dass das Fenster sichtbar und bedienbar ist.
3. Den Collision Viewer mit dem richtigen Batchskript starten, nicht nur das Snapshot-JAR doppelklicken.
5. Mistrals Änderungen zunächst als Diff/Branch prüfen und mit den offenen Matrixgame-PRs abgleichen.
6. Aus einem echten Projektlauf die erste Forecast-vs-Actual-Zeile für den Goal Planner erzeugen.

---

**Planstatus:** erste Version. Alle Kalendertermine, Aufwände und Prioritäten sind Prognosen und werden mit Messdaten aktualisiert.
