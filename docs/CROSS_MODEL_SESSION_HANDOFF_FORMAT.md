# Cross-Model Session Handoff Format (v0.1)

**Zweck:** Ein wiederverwendbares Format, damit Inhalte aus beliebigen Quellen (ChatGPT, Gemini, Colab, Qwen, YouTube-Transkripte, Notizen) ohne Browser-Zugriff verlustarm und evidenzsicher zwischen Modellen übergeben werden.

**Kontext:** Mistral (Vibe) hat in dieser Umgebung keinen Lesezugriff auf Chrome-Tabs. Der bewährte Weg ist der „Copy all"-Handoff: Andreas kopiert den Chat-Inhalt als Text. Dieses Format macht daraus einen standardisierten, versionierbaren Baustein.

## Das 5-Schichten-Format

```yaml
handoff:
  id: HANDOFF-2026-12-06-001          # stabil, eindeutig
  source: chatgpt | gemini | colab | qwen | mistral | youtube | manual
  session: "Neurobiologie Matrixgame erweitern"
  capturedAt: 2026-12-06
  trustLevel: TEXTWAHRHEIT            # höchste Priorität laut Projekt-Konvention
  asrNotes:                            # erkannte ASR-/Kopierfehler, nur vermerken, nie still ändern
    - "Beispiel: 'Kent Barage' = Kent Berridge"
  claims:                              # jede Behauptung mit Klasse
    - { text: "...", class: FACT, source: "PR #195 comment" }
    - { text: "...", class: MODEL, source: "viewer tests T1-T10" }
    - { text: "...", class: HYPOTHESIS, source: "..." }
    - { text: "...", class: FICTION, source: "Aethel-Netzwerk" }
  artifacts:                           # Dateien, PRs, Issues, Canvases
    - { type: PR, ref: "#199", status: draft, stackedOn: "docs/resilience-defense-compiler-loop-2026-12-06" }
  decisions:                           # überbotene Regeln + Begründung
    - { replacedRule: "stale nur bei nicht-FACT", newRule: "StaleAfterDays=365 fuer alle (Pflege-Flag)", reason: "Frische ist kein Evidenzstatus" }
  nextSteps:
    - "Q92 Daten-Adapter-Schicht"
```

## Regeln

1. **Textwahrheit**: Der eingefügte Originaltext ist die höchste Quelle. Fehler werden vermerkt, nie stillschweigend korrigiert.
2. **Keine Tab-Fiktion**: Inhalte, die nicht im Handoff stehen, wurden nicht gelesen. Keine Behauptungen über Browser-Tabs ohne Copy-All.
3. **Klassenpflicht**: Jede Kernbehauptung trägt FACT / MODEL / HYPOTHESIS / FICTION. Ohne Etikett = Klasse E (Antrag).
4. **Konkurrenz-Vermeidung**: Bevor ein Modell Dateien eines anderen PRs ändert, prüfen, ob der ursprüngliche Autor der richtige Executor ist (Restack-Beispiel PR #199).
5. **Loop-Anschluss**: Jeder Handoff endet mit nextSteps, damit der Collective Memory Loop (OBSERVE → CLASSIFY → VERIFY → DECIDE → MEASURE → REMEMBER → REVIEW → TEACH) weiterlaufen kann.

## Warum kein Browser-Connector (Stand 6.12.2026)

- ChatGPT hat in seiner Umgebung einen Browser-Connector mit Tab-Lesezugriff; Mistral (Vibe) in dieser Umgebung nicht.
- Der Handoff-Weg ist deterministischer: weniger Inhalt, aber geprüfter Inhalt. Jede Quelle ist zitierfähig (PR, Kommentar, Dateipfad).
- Falls später ein Browser-/Tabs-Connector für Vibe verfügbar wird, ersetzt er den Copy-All-Weg für *Lesezugriff*, nicht die Regeln 1–5 (Evidenzklassen gelten weiter).

## Einsatz

Andreas: „Copy all" des Ziel-Chats einfügen + auf Wunsch: „Handoff anlegen". Ein Modell wendet das Format an und dokumentiert es in diesem Repo (oder im Projekt-Wissen).
