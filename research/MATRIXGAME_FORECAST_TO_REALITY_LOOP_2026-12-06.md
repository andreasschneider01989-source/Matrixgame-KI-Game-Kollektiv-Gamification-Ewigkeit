# Matrixgame — Vom Modell zur überprüften Zukunft
## Forecast-to-Reality Loop, World Memory und kollektive Lernquests

**Stand:** 6. Dezember 2026  
**Status:** Architektur- und Implementierungsvorschlag; keine Behauptung, dass der vollständige Prognosekreislauf bereits implementiert ist.  
**Anschluss:** Issue [#67 — WORLD MEMORY 001](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/67), [#158 — Rational Strategic Loop](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/158), [#200 — Real-World Data Adapters](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/200), [#194 — Scenario IR / Universal Grid Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/194).

> **Leitidee:** Ein Simulator wird nicht dadurch zukunftsfähig, dass er möglichst viele Variablen besitzt. Er wird zukunftsfähig, wenn seine Annahmen, Daten, Prognosen und Fehler reproduzierbar bleiben und er aus dem Vergleich mit späteren Beobachtungen lernt.

---

## 1. Executive Summary

Das Repository enthält inzwischen mehrere wichtige, aber noch überwiegend getrennte Entwicklungsstränge:

- LUMINI: ein begrenzter, ausführbarer Formel-Compiler mit AST, SI-Dimensionsprüfung, Model IR und reproduzierbarem Run Manifest.
- Kausaler Kern: offene Draft-PRs für deterministische Zustandsentwicklung, Graph-Adapter und Infinity-Canvas-Kausalspuren (#174, #175, #177).
- Weltzustand und Raum: Draft-PR #205 für immutable Scene Snapshots und #207 für Grid-Physik.
- Materialien: Draft-PR #210 für einen engine-neutralen Materialkatalog und Build-Rezepte.
- Szenarien und Agenten: LIFE-Quest #150/#152 sowie #189 für deterministische Agenten- und Mehrweltenexperimente.
- Daten und Evidenz: #200 für provenance-erhaltende Datensätze sowie PR #206 als ModelVerifier-Ansatz.
- Prognose: #67 als vorhandener World-Memory-/Backtesting-Anker.
- Kollektive Governance: #213/#214 für intent-aware Safe Enablement und überprüfbare Agentenrechte.

Der sinnvollste nächste Schritt ist deshalb **ein gemeinsamer Vertrag zwischen Daten-Snapshot, Modelllauf, Prognose und späterer Bewertung**. Er soll die vorhandenen Module verbinden, keine zweite Simulationswelt und kein konkurrierendes Prognosesystem erzeugen.

### Die neue Hauptschleife

`OBSERVE → CLASSIFY → MODEL → SIMULATE → FORECAST → WAIT → SCORE → LEARN`

Die Schleife hat zwei getrennte Pfade:

1. **Was-wäre-wenn:** Szenarien vergleichen, ohne sie als Vorhersage auszugeben.
2. **Was-erwarten-wir:** eine zeitlich eingefrorene Prognose erstellen und später gegen tatsächlich eingetroffene Beobachtungen prüfen.

---

## 2. Die entscheidende Unterscheidung: Szenario ist nicht Prognose

Diese Begriffe müssen in Code, Bericht und Benutzeroberfläche getrennt bleiben.

| Objekt | Frage | Bedeutung |
|---|---|---|
| `ScenarioSpec` | Was könnte unter Annahme X passieren? | Bedingtes Was-wäre-wenn-Modell |
| `ModelSpec` | Welche Regeln und Parameter erzeugen das Ergebnis? | Formale Modellbeschreibung |
| `RunManifest` | Mit welchen exakten Eingaben wurde gerechnet? | Reproduzierbarkeitsvertrag |
| `ForecastRecord` | Was erwarten wir bis zu welchem Zeitpunkt? | Vorab festgehaltene Prognose |
| `ObservationRecord` | Was wurde später tatsächlich beobachtet? | Quellengebundene Beobachtung |
| `EvaluationRecord` | Wie gut passte die Prognose zur Beobachtung? | Nachträgliche, nachvollziehbare Bewertung |

Ein Szenario darf alternative Bedingungen untersuchen. Es darf aber nicht nachträglich als „Vorhersage“ verkauft werden, nur weil sein Ergebnis interessant aussieht.

Eine Forecast-Entscheidung muss vor dem Eintreffen des Zielzeitraums eingefroren werden. Spätere Änderungen erzeugen eine neue Forecast-Version. Alte Prognosen werden nicht überschrieben.

---

## 3. Gemeinsame Datenverträge

### 3.1 ObservationEnvelope

Jede Beobachtung sollte mindestens enthalten:

- `observationId`, `datasetId`, `sourceId`
- `eventTime`: wann das beschriebene Ereignis stattfand
- `sourcePublishedAt`: wann eine Ursprungsquelle es veröffentlichte, falls verfügbar
- `providerAvailableAt`: wann der Datenprovider den Datensatz verfügbar machte
- `ingestedAt`: wann Matrixgame ihn übernommen hat
- `periodStart`, `periodEnd`, `geography`
- `value`, `unit`, `missingness`, `revision`
- Quellenreferenz, Abrufdatum, Lizenz-/Nutzungsstatus, Hash und Unsicherheit

Diese Zeitpunkte sind nicht austauschbar.

**Wichtig für WORLD MEMORY 001:** Der GDELT-Codebook unterscheidet den Ereignistag `Day` von `DATEADDED`, dem Zeitstempel, an dem der Eintrag dem GDELT-System hinzugefügt wurde. `DATEADDED` ist damit ein Provider-Verfügbarkeits-/Erfassungszeitpunkt, nicht automatisch der ursprüngliche Veröffentlichungszeitpunkt eines Artikels. Die beiden Felder müssen getrennt bleiben. Ebenso dürfen Event-Datensätze und wiederholte Medien-Erwähnungen nicht als dasselbe gezählt werden.

GDELT-Ereigniszahlen sind **news-coded event counts**, nicht eine vollständige Messung aller realen Ereignisse. Medienabdeckung, Sprache, Quellenmix, Klassifikationsregeln und spätere Ergänzungen beeinflussen die Beobachtung. Das muss im Modell sichtbar sein.

### 3.2 RunManifest

Jeder Simulationslauf speichert mindestens:

- `runId`, `scenarioId`, `modelId`, Modell- und Schema-Version
- Code-/Compiler-Version oder Commit-Hash
- Datensatz-Snapshot-Hash und Daten-Cutoff
- Parameter, Einheiten und Parameterverteilungen
- Seed und PRNG-Version, falls Zufall verwendet wird
- Integrator, Zeitschritt, Tick-/Zeitkonvention und Engine-Version
- Umgebung/Runtime und relevante Konfiguration
- gestartete Zeit, Horizont und deklarierte Zielgröße

Gleiche Inputs, Versionen und Seeds sollen dasselbe reproduzierbare Ergebnis liefern, soweit die Engine dies verspricht. Nichtdeterministische Komponenten müssen ausdrücklich markiert werden.

### 3.3 ForecastRecord

Ein Forecast wird unveränderlich und vor dem Zielzeitraum abgelegt:

- Zielvariable, Definition und räumlich/zeitlicher Geltungsbereich
- Ausgabezeitpunkt, Informations-Cutoff und Prognosehorizont
- Punktschätzung und/oder Wahrscheinlichkeitsverteilung bzw. Quantile
- Modellversion, RunManifest-ID und Datensatz-Hash
- Referenz-Baselines und bekannte Einschränkungen
- verantwortlicher Agent/Modellanbieter, Reviewstatus und Begründung

### 3.4 EvaluationRecord

Die spätere Bewertung verknüpft Forecast und tatsächliche Beobachtung:

- Forecast-ID und Observation-/Snapshot-ID
- verwendete Zieldefinition und Auswertungszeit
- Metriken nach Horizont, Ziel und Segment
- Vergleich mit Baselines
- Kalibrierung, Intervallabdeckung und Datenlücken
- Revisionen, Abweichungsursachen und offene Fragen

Ein Ergebnisbericht darf keine Prognose anhand von Daten bewerten, die zum damaligen Forecast-Cutoff noch nicht verfügbar waren.

---

## 4. Der Schutz gegen Datenleckage und Scheingenauigkeit

Für Zeitreihen ist eine zufällige Aufteilung in Train/Test häufig ungeeignet. Das Modell könnte Informationen aus der Zukunft indirekt sehen.

Für WORLD MEMORY 001 daher:

1. Ein Forecast-Cutoff wird pro Lauf festgeschrieben.
2. Nur Daten, die zu diesem Zeitpunkt verfügbar waren, dürfen Features bilden.
3. Der Zielzeitraum beginnt nach dem Cutoff.
4. Rolling-origin-Backtests wiederholen diesen Ablauf an mehreren historischen Zeitpunkten.
5. Ein finaler zeitlicher Holdout bleibt bis zur endgültigen Bewertung unangetastet.
6. Später eingetroffene oder revidierte Datensätze werden als eigene Revision erfasst.
7. Wenn historische Provider-Verfügbarkeit nicht rekonstruierbar ist, heißt der Lauf `RETROSPECTIVE_ANALYSIS`, nicht `REALTIME_BACKTEST`.

Bei GDELT müssen außerdem Event-IDs dedupliziert, Event-Tage und Provider-Erfassungszeiten getrennt, Quellenabdeckung und Sprachmix erfasst und Datenrevisionen sichtbar gemacht werden. Ein Forecast der Medienzählung ist keine automatische Prognose der zugrundeliegenden gesellschaftlichen Realität.

---

## 5. Bewertung: nicht nur Treffer, sondern gute Wahrscheinlichkeiten

Ein Modell kann zufällig häufig nahe am richtigen Punkt liegen und trotzdem seine Unsicherheit schlecht einschätzen.

Für den ersten Prototyp genügt ein kleiner, klarer Metriksatz:

### Punktprognosen
- MAE: durchschnittlicher absoluter Fehler.
- RMSE: stärkere Gewichtung großer Abweichungen.
- MASE: Vergleich mit einer naiven Prognosebasis.

### Verteilungs-/Wahrscheinlichkeitsprognosen
- CRPS für prognostizierte Verteilungen kontinuierlicher oder diskreter Werte.
- Brier Score für klar definierte binäre Ereignisse.
- Logarithmic Score für begründete Wahrscheinlichkeitsverteilungen; extreme Überkonfidenz wird stark bestraft.

### Unsicherheitsqualität
- Abdeckung und Breite von Prognoseintervallen.
- Kalibrierung nach Horizont und Daten-/Regime-Segment.
- Häufigkeit und Größe von Fehlprognosen.
- Vergleich gegen naive Baselines.

Diese Kennzahlen dürfen nicht heimlich in einer einzigen „Intelligenzpunktzahl“ verschwinden. Ein Modell kann besser im Mittelwert, aber schlechter kalibriert sein. Beides muss sichtbar bleiben.

**Neue Forschungseinordnung:** Die 2026 erschienene Übersicht von Waghmare und Ziegel behandelt Proper Scoring Rules und insbesondere CRPS als theoretisch fundierte Werkzeuge zur Bewertung probabilistischer Prognosen. Die aktuelle Literatur zu Agent-Based Models betont außerdem, dass Parameterisierung und Sensitivitätsanalyse zum Modellzweck passen müssen. Ein Modell, das ein Szenario nur reproduziert, hat damit noch keine externe Prognosegüte bewiesen.

---

## 6. Unsicherheit in einzelne Ursachen zerlegen

Ein einzelnes Konfidenzfeld ist zu grob. Mindestens fünf Unsicherheitsarten werden getrennt:

1. **Datenunsicherheit:** fehlende, verspätete, revidierte oder verzerrt abgedeckte Daten.
2. **Parameterunsicherheit:** unbekannte oder nur geschätzte Parameterwerte.
3. **Stochastische Unsicherheit:** Zufall im Modell; über Seeds/Ensembles untersuchbar.
4. **Strukturunsicherheit:** alternative Modellstrukturen oder Wirkmechanismen.
5. **Szenariounsicherheit:** die Zukunftsbedingungen selbst sind nicht festgelegt.

Daraus folgen konkrete Tests:

- Parameter-Sensitivität: Welche Eingaben verändern das Ergebnis am stärksten?
- Seed-Replikation: Wie stark streuen Läufe bei identischem Szenario?
- Strukturalternativen: Bleibt das Ergebnis bei plausiblen anderen Modellregeln stabil?
- Datenablation: Was passiert, wenn eine Quelle, ein Feature oder ein Zeitraum fehlt?
- Baseline-Vergleich: Ist das Modell wirklich besser als eine einfache Regel?

Eine plausible Simulation ist nicht automatisch ein realistisches Modell. Eine gute Anpassung an historische Daten ist nicht automatisch eine gute Zukunftsprognose.

---

## 7. Brücke zu den vorhandenen Matrixgame-Modulen

| Bestehender Baustein | Rolle im gemeinsamen Kreislauf | Nächster Anschluss |
|---|---|---|
| LUMINI Compiler / Model IR | Typisierte Modellbeschreibung und Formeln | RunManifest um Daten-/Code-Hashes ergänzen |
| #205 Scene Snapshot | Versionierter Weltzustand | Snapshot-ID als Simulationsinput referenzieren |
| #174 Causal State Engine | Deterministische Zustandsentwicklung | Zeit-/Update-Regeln als Modellkomponente ausweisen |
| #175 Causal Graph Adapter | Abhängigkeiten lesbar machen | Kausalgraph nur als Modellstruktur, nicht als Kausalbeweis |
| #177 Infinity Canvas | Zustand und Kausalspur inspizieren | Forecast, Beobachtung und Unsicherheit getrennt anzeigen |
| #207 Grid Physics | Räumliche Mechanik | Validierungsbenchmarks und Einheiten |
| #210 Material Catalog | Materialparameter und Provenienz | Datensatzversion im RunManifest festhalten |
| #152 Scenario Suite | gleiche Policies über Seeds/Szenarien vergleichen | Replikation und Aggregation wiederverwenden |
| #189 Two-Worlds / Mesa | Agenten und kollektive Dynamik | Modellzweck und Agentenannahmen ausweisen |
| #200 Data Adapters | echte, provenance-erhaltende Beobachtungen | erst nach Szenario-/Action-Resolver-Vertrag #194 |
| #67 World Memory | Prognose-Cutoff und Backtesting | zentrale Forecast-/Evaluation-Records |
| #213/#214 Safe Enablement | Rechte und Prüfschritte der Agenten | Forecast-Erstellung darf keine Ausführungsrechte verleihen |

**Eine autoritative Welt, viele Perspektiven:** Der Forecast-Store ist kein zweiter Simulationskern. Snapshots und Datenstände sind versionierte Eingaben; Prognosen und Bewertungen sind unveränderliche Ergebnisobjekte.

---

## 8. Infinity Canvas: aus einer Visualisierung wird ein Lerninstrument

Der Canvas sollte vier Ebenen umschaltbar machen:

1. **World State:** Was enthält die Welt zu Tick/Zeitpunkt T?
2. **Causal Model:** Welche Abhängigkeiten nimmt das Modell an?
3. **Forecast Fan:** Welche Verteilungen/Intervalle wurden für spätere Zeitpunkte prognostiziert?
4. **Reality Overlay:** Was wurde später gemessen? Wo liegt die Prognose daneben?

Ein Cursor-Klick auf einen Zeitpunkt zeigt:
- verwendeten Daten-Cutoff,
- Modell-/Szenarioversion,
- Forecast-Intervall,
- tatsächliche Beobachtung, wenn verfügbar,
- Fehler und Unsicherheitsursachen,
- offene Modellannahmen.

Die Visualisierung bleibt read-only. Änderungen an Szenarien werden als validierte Commands an den zuständigen Simulationskern gesendet. Ein Forecast wird nicht durch Verschieben einer Canvas-Markierung überschrieben.

---

## 9. Gamification: The Forecast Arena

Die Arena belohnt nicht die kühnste Behauptung und nicht die meisten KI-Antworten. Sie belohnt überprüfbare Lernqualität.

### Rollen

- **Explorer:** schlägt neue Fragestellungen und Szenarien vor.
- **Model Builder:** erstellt Modell-/Parameterentwurf und RunManifest.
- **Skeptic:** sucht Gegenbeispiele, Confounder und fehlende Daten.
- **Auditor:** prüft Cutoff, Quelle, Units, Seed und Reproduzierbarkeit.
- **Forecaster:** gibt eine Prognose vor dem Beobachtungszeitraum ab.
- **Reality Keeper:** verknüpft später die eingetroffenen Beobachtungen.
- **Teacher:** erklärt, was gelernt und was noch nicht verstanden wurde.

### Quest-Lifecycle

`ASK → MODEL → SIMULATE → FORECAST → WAIT FOR OBSERVATION → SCORE → REFLECT → UPDATE`

### XP für

- reproduzierbare Läufe und vollständige RunManifests;
- gute Kalibrierung und ehrliche Unsicherheitsintervalle;
- robuste Ergebnisse bei Sensitivitäts- und Seed-Tests;
- das Erkennen von Datenleckage oder Quellenverzerrung;
- dokumentierte negative oder uneindeutige Ergebnisse;
- Korrektur einer eigenen falschen Annahme;
- verständliche Erklärungen und wiederverwendbare Tests.

Eine ehrliche Enthaltung oder Korrektur wird nicht bestraft. Keine Streak-Pflicht, kein Ranking menschlichen Werts, kein XP für reine Aktivitätszeit. Die Arena ist ein Lernspiel, keine Messung der Intelligenz eines Menschen.

### Kooperative Spielregel

Ein Forecast-Duell ist nur fair, wenn alle Modelle denselben eingefrorenen Datenstand, denselben Cutoff, dieselbe Zieldefinition und denselben Horizont erhalten. Die späteren realen Beobachtungen entscheiden über die Bewertung – nicht die Zahl der Modelle, die derselben Meinung waren.

---

## 10. Konkrete Umsetzung: kleinster sinnvoller vertikaler Slice

Keine neue Forecast-Engine und keine direkte Live-Datenbindung als erster Schritt.

### Slice A — Contract & Synthetic Replay
- Ein versioniertes Beispiel mit ObservationEnvelope, RunManifest, ForecastRecord und EvaluationRecord.
- Eine Zeitreihe mit synthetischen Testdaten und bekannten Ground-Truth-Werten.
- Zwei naive Baselines.
- Ein Forecast-Cutoff und ein späterer Zielzeitraum.
- Tests, die Daten nach dem Cutoff zuverlässig ausschließen.
- Ein Forecast-Freeze-Test: alte Prognose bleibt unverändert.
- MAE/MASE plus ein probabilistischer Score für eine einfache Verteilung.
- Ein reproduzierbarer Ergebnis-Hash.

### Slice B — Anbindung an WORLD MEMORY 001
- Das bestehende #67-Ziel beibehalten: GDELT aggregierte, news-coded Event Counts für den nächsten 7-Tage-Zeitraum.
- Daten-Audit, Deduplikation, Provider-Verfügbarkeit, Medienabdeckung und Rechte dokumentieren.
- Naive Baselines und Rolling-Origin-Backtest ausführen.
- Erst nach Verfügbarkeit historischer as-of-Daten einen Echtzeit-Backtest behaupten.
- Ergebnisse als Forecast-/Evaluation-Artefakt ablegen.

### Slice C — Breitere Weltmodelle
- Dieselben Contracts für Klima-/Energiedaten, Gaia-Wasserhaushalt, Agentensimulationen und spätere Gesellschaftsszenarien wiederverwenden.
- Den Realwelt-Datenadapter #200 erst nach der Szenario-/Action-Resolver-Grundlage #194 an die laufende Simulation anschließen.
- Pro Domäne eigene Zieldefinitionen, Einheiten, Quellen und Validierungsverfahren verlangen.

### Definition of Done

- [ ] JSON Schemas für vier Objekttypen sind versioniert.
- [ ] Test- und Live-Daten können nicht versehentlich vermischt werden.
- [ ] Zeitliche Cutoffs und Revisionen sind explizit.
- [ ] Derselbe RunManifest-/Seed-Vertrag reproduziert denselben Ergebnis-Hash, soweit deterministisch zugesagt.
- [ ] Daten nach dem Forecast-Cutoff werden in Negativtests ausgeschlossen.
- [ ] Forecasts werden vor dem Zielzeitraum eingefroren.
- [ ] Baselines, Fehler und Unsicherheit sind sichtbar.
- [ ] Prognosequalität und Kausalitätsbehauptung bleiben getrennt.
- [ ] Canvas zeigt Forecast und spätere Beobachtung als getrennte Ebenen.
- [ ] Software-Teststatus und wissenschaftlicher Evidenzstatus bleiben getrennt.

---

## 11. Die nächste Quest

**Q-WM-02 — Forecast Ledger & Temporal Replay Contract**

Der vorhandene Issue #67 erhält diese Spezifikation als nächste überprüfbare Ausbaustufe. Es wird kein neues paralleles Forecast-Projekt angelegt.

Erster Meilenstein: ein kleines, synthetisches Replay, das beweist, dass Daten-Cutoff, Prognose-Freeze, Ergebnis-Hash und spätere Bewertung zusammenpassen. Erst wenn das funktioniert, folgt die öffentliche GDELT-Pilot-Pipeline aus #67.

**Micro-Quest für eine kurze Session:**
1. Ein Forecast-JSON mit Cutoff und 7-Tage-Horizont anlegen.
2. Zwei naive Baselines berechnen.
3. Einen Datensatz nach dem Cutoff hinzufügen.
4. Testen, dass dieser Datensatz die alte Prognose nicht verändert.
5. Nach Ablauf des Zielzeitraums einen EvaluationRecord erzeugen.

Erfolg ist nicht eine spektakuläre Zukunftszahl. Erfolg ist ein Lauf, den ein anderes Modell oder ein anderer Entwickler exakt nachvollziehen kann.

---

## 12. Forschungsbasis

- Waghmare, K. & Ziegel, J. (2026): [Proper Scoring Rules for Estimation and Forecast Evaluation](https://doi.org/10.1146/annurev-statistics-042424-050626), *Annual Review of Statistics and Its Application*, Vol. 13. Review zu Proper Scoring Rules und probabilistischer Forecast-Bewertung.
- [Building Standards for Agent-Based Models](https://doi.org/10.3390/standards6020024), *Standards* 6(2), 2026. Zu Parameterdefinition, Wahrscheinlichkeitsverteilungen und Sensitivitätsanalyse.
- Collins et al. (2024): [Methods That Support the Validation of Agent-Based Models: An Overview and Discussion](https://www.jasss.org/27/1/11.html), *Journal of Artificial Societies and Social Simulation* 27(1). Überblick über Validierungsmethoden und deren Grenzen.
- Troost et al. (2023): [How to keep it adequate: A protocol for ensuring validity in agent-based simulation](https://doi.org/10.1016/j.envsoft.2023.105767). Validität über den gesamten Modellierungs- und Unsicherheitsprozess.
- [GDELT 2.0 Event Database Codebook](https://data.gdeltproject.org/documentation/GDELT-Event_Codebook-V2.0.pdf), insbesondere die getrennten Felder `Day` und `DATEADDED`.
- [GDELT Project — Data](https://www.gdeltproject.org/data.html), Datenformate und Zugriffshinweise.

Alle wissenschaftlichen Quellen begründen Methoden und Vorsichtsmaßnahmen. Sie validieren nicht automatisch ein Matrixgame-Modell. Für jede konkrete Domäne sind eigene Referenzdaten, Einheiten, Zieldefinitionen, Baselines und Fehlertests erforderlich.

---

## 12. Live-Status und Integrationsreihenfolge (6. Dezember 2026)

Dieser Abschnitt ist ein GitHub-Status-Snapshot aus der aktuellen Sitzung. Er ersetzt keine spätere Live-Prüfung.

### Verifizierter Integrationsstand
- **PR #216 — Forecast Ledger Core v0.1:** now implemented as a reusable Java 17 module in an open Draft PR. The current head passed Java 17 compilation with `-Xlint:all -Werror`, 33 assertions across 7 test groups, the synthetic temporal/schema validator, and GitHub Actions runs [#47692050246](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/47692050246) and [#47692050396](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/actions/runs/47692050396). This verifies the software contract only; no live GDELT ingestion, database persistence, statistical model fit or Canvas integration exists yet. See [PR #216](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/216).
- PR #212 enthält diesen Bericht, den Global-Research-Bericht und die maschinenlesbaren Metriken. Er ist weiterhin Draft und nicht gemergt. Der Python-Workflow am aktualisierten Head `dfa1fab037c40beec94add1cb66938a0bf0ce339` lief erfolgreich (Run #47688426565). Das ist kein Java-Compile und keine wissenschaftliche Validierung.
- Issue #67 wurde um Phase 5 (Forecast Ledger & Temporal Replay Contract) ergänzt.
- PR #174, #175 und #177 sind offene Drafts in einer gestapelten Abhängigkeitskette. Auf den geprüften Head-Commits waren die jeweiligen Formula-Contract-, Canvas-MVP- und Research-Artifact-Workflows erfolgreich. Keiner dieser PRs ist gemergt.
- PR #180 ist ebenfalls Draft. Sein Base-Branch ist derselbe Feature-Branch wie der Head-Branch von #177, aber der bei #180 gespeicherte Base-SHA (`5b7685e7a20684a09e5f8d01723803de8804faba`) unterscheidet sich vom aktuellen Head-SHA von #177 (`1c5c5e0a2eadf1f9d711bcee1c060144479e90b7`). Vor einer Integration muss die tatsächliche Commit-Abstammung geprüft und #180 gegebenenfalls auf den aktuellen Elternstand aktualisiert werden.
- PR #152 blieb Draft; sein Scenario-Suite-Workflow auf dem geprüften Head-Commit war erfolgreich.
- PR #205 (Snapshot), #207 (Grid-Physik) und #210 (Materialkatalog) sind weiterhin offene Drafts auf separaten Feature-Branches. Die bereits dokumentierten erfolgreichen Tests beziehen sich auf die jeweiligen geprüften Commit-Versionen, nicht auf eine integrierte Gesamtplattform.
- Issue #200 fordert explizit die Szenario-/Action-Resolver-Grundlage aus #194, bevor echte Datensätze an den laufenden Simulationszustand gebunden werden.

### Empfohlene Reihenfolge
1. **Integration vor Erweiterung:** die alte PR-Kette #169 → #170 → #171 → #172 → #173 → #174 → #175 → #177 und den Safe-Point-Zweig #180 topologisch prüfen. Base/Head, Commit-Ancestry, Review-Feedback und aktuelle CI gemeinsam kontrollieren. Nicht nach PR-Nummer allein mergen.
2. **Review des Forecast-Slices:** den bereits implementierten synthetischen Temporal-Replay-Kern in [PR #216](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/216) fachlich prüfen; danach die Verträge bei #67 um Rolling-Origin-Backtest und geeignete probabilistische Scores erweitern.
3. **Weltzustand anbinden:** nach Prüfung/Integration des Snapshot-Vertrags #205 und der nötigen Engine-/Szenarioverträge auf denselben WorldSnapshot- und Model-IR-Vertrag aufsetzen.
4. **Datenquelle anschließen:** #200 erst nach #194 mit einer kleinen, quellengerecht dokumentierten öffentlichen Zeitreihe starten. Für WORLD MEMORY 001 bleibt GDELT-Coding ein Medien-/Datenprodukt, nicht die vollständige Wirklichkeit.
5. **Kollektive Arena und Canvas:** erst wenn derselbe Forecast-Lauf reproduzierbar ist, Modelle fair gegeneinander antreten lassen und Forecast-vs-Reality im Canvas darstellen.

Die sinnvollste konkrete Coding-Quest ist damit nicht „noch mehr globale Simulation“, sondern **ein synthetischer, leakage-sicherer Forecast-Replay-Test in #67**. Er legt einen wiederverwendbaren Vertrag für spätere Physik-, Gaia-, Energie- und Agentenmodelle.

---

## 13. Schluss: Der Simulator soll aus der Realität lernen

Die Vision wird greifbarer, wenn jede Runde eine überprüfbare Spur hinterlässt:

**Wir beobachten die Welt. Wir bilden ein Modell. Wir simulieren mögliche Wege. Wir halten Prognosen fest. Wir vergleichen sie mit dem, was wirklich geschieht. Und wir verbessern das Modell, ohne die Vergangenheit umzuschreiben.**

So können Physik, Gaia, Energie, Gesundheit, Agenten, Kooperation und menschliches Lernen dieselbe methodische Infrastruktur teilen – ohne ihre wissenschaftlichen Unterschiede zu verwischen.

**Maintenance before Maximization. Evidence before Confidence. Cooperation before Competition.**

Let's play. Let's build. Let's learn. Let's win together.
