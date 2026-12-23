# Architektur

## Die Schleife

```
Existenz -> Wahrnehmung -> Information -> Verarbeitung -> Entscheidung -> Aktion -> Rückmeldung -> Lernen -> Anpassung
```

Im Code: `Observation` → `Agent.decide` → `Action` → `World.step` → `Feedback` → `Agent.learn`.

Die Planungsansicht ergänzt den Code um eine lokale Interaktionsschleife: kleine, freiwillige
Aufgabe wählen → einen sichtbaren nächsten Schritt starten → nach eigenem Ermessen pausieren,
überspringen oder abschließen → Ergebnis und optionale Prognose prüfen. Routine-Text wird lokal
gespeichert und fließt nicht in den Core-Simulator oder GitHub-Commits ein.

## Systemformel

`System = Zustand + Regeln + Zufall + Rückkopplung + Zeit`

- Zustand: `Resource`, Energie der Agents
- Regeln: `World.step`
- Zufall: seeded `Random` (Reproduzierbarkeit!)
- Rückkopplung: `Feedback`, `lastAvgHarvest`
- Zeit: `tick`

## Reproduzierbarkeit als Grundregel

Jedes Experiment läuft über feste Seeds `baseSeed .. baseSeed+n-1`. Gleicher Seed → identische Messwerte
(wird in `SelfCheck` getestet). Ergebnisse landen als Markdown in `results/`.

## Produktionsloop und Infinity Canvas

Der vorhandene Allmende-Zyklus ist `Observation → decide → Action → Resource update → Feedback → learn`. Die Infinity-Canvas-Karte verbindet ihn mit N-Max-Max, Arena-Experimenten, `ProjectPlanner`, Software-Engineering-Akzeptanztests und den noch offenen privaten Arbeit/Habitat-Szenarien. Siehe [`../../PRODUCTION_LOOP.md`](../../PRODUCTION_LOOP.md) und [`../../infinity-canvas/0.4.7/README.md`](../../infinity-canvas/0.4.7/README.md).

Szenarien müssen Ziel, Maßeinheit, Zeithorizont, Ressourcenbegrenzung, Modellversion und Seed ausweisen. Realisierungschancen, Seed-Häufigkeiten und persönliche Prognosen bleiben unterschiedliche Kennzahlen.

## PAL (Probability Annotation Layer)

| Stufe | Bedeutung |
|---|---|
| FACT | unabhängig belegt |
| MODEL | im Modell gestützt, Übertragung auf die Realität offen |
| HYPOTHESIS | Vermutung / nicht gestützt / widerlegt |
| FICTION | bewusst erfunden (Spielwelt, Allegorie) |

Ein `Experiment` kann eine Hypothese höchstens auf `MODEL` heben.

## Was dieses Modell nicht behauptet

- Die Abstraktion „Input → Transformation → Output“ ist so allgemein, dass sie fast alles beschreibt.
  Ihren Wert hat sie erst, wenn daraus **prüfbare** Vorhersagen folgen – deshalb gibt es `Experiment` und Negativkontrollen.
- Die Gewichte des `NMaxMaxAgent` sind Annahmen, keine Naturkonstanten.
- Das Urteil `SUPPORTED` nutzt die Daumenregel |t| > 2 (Welch). Bei Simulationen mit deterministischen Teilen
  (z. B. identische Greedy-Agents) ist die Streuung 0 und t wird künstlich riesig – aussagekräftig ist dann die Effektgröße.
- Ein erfolgreicher Algorithmus in der Allmende sagt nichts über Menschen oder Gesellschaften, solange das nicht separat belegt ist.
