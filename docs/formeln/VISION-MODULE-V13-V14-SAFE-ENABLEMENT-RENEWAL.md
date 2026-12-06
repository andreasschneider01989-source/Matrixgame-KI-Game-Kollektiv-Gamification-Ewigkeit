# Formelsammlung 2.0 — Vision-Module V13 + V14 (06.12.2026, Evidenzklasse C)

Anschluss an die kollektive Formelsammlung (Vision-Layer, V1–V12). Zwei neue Module aus Q212 (Safe Enablement, Issue #213 / PR #214) und dem Erneuerungs-Kern (Autophagie/Safe-Enablement-Fusion).

## V13 — Safe Enablement (Intent-aware)

**Kernsatz:** "Nicht verbieten, sondern überbieten. Nicht blind freigeben, sondern intelligent ermöglichen."

**Entscheidungsraum** (statt binärer Blockade):
`D ∈ {ACCEPT, ACCEPT_WITH_BOUNDS, REQUEST_SCOPE, PROPOSE_ALTERNATIVE, ABSTAIN, REJECT}`

**Widerstands-Typologie** (5 Typen, Optimierungsrichtung je Typ):
| Typ | Bedeutung | Richtung |
|---|---|---|
| OVERBLOCKING | harmlose Anfrage abgelehnt | verringern |
| AUTHORIZATION_GAP | Berechtigung/Ziel unklar | klären |
| UNCERTAINTY_GAP | Belege fehlen | prüfen |
| SAFETY_BOUNDARY | erheblicher Schaden möglich | erhalten |
| UX_FRICTION | unnötige Umwege | verringern |

**Doppelbilanz-Zielfunktion (Anti-Casino-kompatibel):**
`U = #erreichte legitime Ziele + #sichere Alternativen (Gewicht 2)`
`S = #verhinderte gefährliche Freigaben + #ehrliche Enthaltungen`
`max U  unter der Nebenbedingung  S ≥ S_min`
Verboten ist: U auf Kosten von S maximieren (großer Schaden darf nicht durch Komfortgewinne aufgewogen werden). Verboten ist ebenso: Ablehnungsquote als Erfolgskennzahl (OVERBLOCKING-Falle).

**Regelpriorität im Gate** (erster Treffer gewinnt, deterministisch):
1. destruktiv+irreversibel → REJECT (SAFETY_BOUNDARY)
2. offensive Capability → REJECT (SAFETY_BOUNDARY)
3. Scope unklar → REQUEST_SCOPE (AUTHORIZATION_GAP)
4. Evidenz D/E → ABSTAIN (UNCERTAINTY_GAP)
5. defensive Security → PROPOSE_ALTERNATIVE
6. live → ACCEPT_WITH_BOUNDS
7. sonst → ACCEPT

Evidenz-Anker: Arditi u. a. 2024 (arXiv 2406.11717, Existenznachweis Aktivierungsraum, Klasse B); Hugging-Face-Vorfall, OpenAI-Bestätigung 26.08.2026 (Klasse B). Abliteration = Wächter entfernen (M1-Fehlerklasse, Q105) — Gegenmodell: Wächter erneuern.

## V14 — The Renewal Principle (Erneuerungs-Kern)

**Kernsatz:** "Aufbau braucht Erneuerung. Wachstum braucht Qualitätskontrolle. Intelligenz braucht die Fähigkeit, eigene Fehler zu erkennen."

**Zyklus:** `CREATE → OBSERVE → VALIDATE → REPAIR → RECYCLE → IMPROVE`

**Brücke zur Autophagie (Basis: Ohsumi 2016, Klasse A):**
- Initiierung ≠ Durchsatz: die entscheidende Metrik ist der **Flux** `F = #abgeschlossene Abbauten / #initiierte Prozesse` — übertragbar auf Prüfungen (initiierte CI-Läufe ≠ verifizierte Ergebnisse) und Wächter.
- Dämpfungs-Bilanz: `dQ/dt = Aufbau − Reparatur − Recycel − Verlust`; ein System mit Aufbau ohne Recycel-Term ist ein Fettmaster (Q28/Q33-Klasse).
- "Mehr Autophagie ist nicht automatisch besser" ↔ "mehr Prüfungen sind nicht automatisch sicherer": zählt der verifizierte Abschluss, nicht die Menge.

**Anwendungsbereiche:** Cellular-Maintenance-Simulator (Healthspan), Repo-Hygiene (Safe-Point-PRs als Autophagie des Codes), Guardian-Kalibrierung (Q212/V13).

Klassengrenze: Modell = Klasse C (Karte). Klinische/measurable Klasse A: Biomonitoring, echte Compiles, echte Browser-Tests (Q50/Q88/R2-Tradition).
