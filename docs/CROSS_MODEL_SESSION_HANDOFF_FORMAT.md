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


## 6. Cross-model evidence review (v0.2 extension)

The handoff format remains the canonical transfer envelope. This section adds a review procedure; it does **not** create a second knowledge schema. Reuse:
- `matrixgame-protocol/research-signal.schema.json` for source intake and routing;
- `docs/KNOWLEDGE_NODE_AND_EVIDENCE_SCHEMA.md` for claims, evidence levels and typed relations;
- `matrixgame-protocol/game-state.schema.json` for the shared, coarse-grained game snapshot.

### 6.1 Independent-first protocol

1. **Freeze the question and evidence pack.** Record the exact question, scope, date, source IDs/versions, relevant code revision, allowed tools and known access gaps.
2. **Collect independent first passes.** Each model records its initial answer before seeing other models' answers. Store provider/model/version where available, timestamp, prompt or task identifier, context summary, tools used and unavailable sources.
3. **Separate claims.** Each material claim records: epistemic class (FACT / MODEL / HYPOTHESIS / OPEN / FICTION_GAME), source, supporting passage or test, assumptions, uncertainty, counterevidence, and a falsification or reproduction test.
4. **Run role-based review.** Assign task-specific roles rather than permanent brand rankings:
   - proposer / synthesizer;
   - independent source auditor;
   - skeptical reviewer / red team;
   - domain or methods reviewer;
   - deterministic test runner;
   - human maintainer / decision owner.
5. **Resolve by evidence, not votes.** Prefer primary evidence, independent observations, validated calculations, executable tests and qualified review. Preserve unresolved dissent. A model's confidence statement is not a measurement.
6. **Stop when information saturates.** Further rounds should stop when they add no new source, counterexample, test result or material distinction. Unanimity is neither required nor a stopping criterion.

### 6.2 Independence and evidence rules

- Multiple model outputs that repeat the same user-supplied text, source, prompt framing or retrieval result are correlated interpretations, not independent corroboration.
- Repeating a claim across several models does not raise its evidence level. Use the existing E0–E4 definitions and state the actual method: source-linked, independently corroborated, reproduced, or formally/reviewed.
- When the independence of sources or model context cannot be established, record `independence: unknown`.
- A disagreement must remain visible until a source, experiment or explicit scope distinction resolves it.
- Do not average incompatible definitions, units, populations, time periods or model assumptions.
- For human-facing or sensitive topics, use only voluntary, proportionate, privacy-minimizing information. Do not infer a person's diagnosis, mental state, consent, worth or future from game scores or model-generated profiles.

### 6.3 Process-quality diagnostics

Do not evaluate a committee only by its final consensus. Where appropriate, record:
- source traceability and coverage;
- whether reviewers respond to the actual arguments and evidence;
- balance of influence and preservation of dissent;
- correction of initially wrong claims and accidental reversal of correct claims;
- reproducibility / test pass status;
- unresolved uncertainty and abstentions;
- compute or review cost relative to the value of new information.

This is motivated by published work showing that debate outcomes can conceal sycophancy, domination or premature convergence, and that increased consensus need not mean increased accuracy:
- Pitre et al., ICML 2026, *A Diagnostic Study of Multi-Agent LLMs for Real-World Debates*: https://proceedings.mlr.press/v306/pitre26a.html
- Zhang et al., arXiv:2612.20577 (preprint, 13 Dec 2026), *Consensus Without Verification*: https://arxiv.org/abs/2612.20577
- Batra et al., arXiv:2610.35930 (preprint, 18 Oct 2026), *Who Convinced Whom?*: https://arxiv.org/abs/2610.35930

The preprints are research signals, not settled standards. Their reported results should be checked against the paper version and task scope before use in a scientific conclusion.

## 7. Canonical game-state and turn-event integrity

The existing `matrixgame-protocol/game-state.schema.json` stores a portable game snapshot and general events. It does **not** currently specify a turn-by-turn replay log, branch lineage or cryptographic state hashes. Keep the existing snapshot contract stable; treat the following as a proposed event-ledger extension, not an already implemented feature.

### 7.1 Proposed turn-event fields

For deterministic board games and other replayable simulations, each event should carry, as applicable:

- `game_id`, `ruleset_id` and `ruleset_version`;
- `branch_id`, `event_id`, `parent_event_id` and `parent_event_hash`;
- monotonic `ply` / sequence number (the ordering authority; timestamps are descriptive);
- `actor_id`, and provider/model/version only when an AI proposed the action;
- structured `action` and the authoritative engine-produced `result`;
- `pre_state_hash` and `post_state_hash`;
- optional `legal_action_set_hash`, capture/effect summary, random seed and RNG algorithm/version;
- `source_snapshot_id`, code revision, and timestamp.

Model text is a proposal/audit attachment, not the authoritative game state. The deterministic rules engine decides whether an action is legal and computes the resulting state.

### 7.2 Canonical hashing

For JSON states, use a documented canonical serialization before hashing. RFC 8785 (JSON Canonicalization Scheme) defines deterministic JSON property ordering and serialization for repeatable cryptographic operations: https://www.rfc-editor.org/rfc/rfc8785.html

Suggested procedure:
1. Validate the state/event against its versioned schema.
2. Canonicalize the JSON according to RFC 8785.
3. Compute SHA-256 over the canonical UTF-8 bytes.
4. Store the hash, algorithm, schema version and ruleset version.
5. Verify the event chain and replay from a known initial state.

Define numeric conventions explicitly. For cross-language deterministic simulations, prefer integers, fixed-point values or explicitly quantized decimal representations over unspecified floating-point serialization.

A hash proves byte-level integrity relative to the canonicalized input; it does **not** prove that the input is true, the rules are correct, or the move is legal. Legality and replay consistency require independent engine validation.

### 7.3 Branch and replay rules

- A fork receives a new `branch_id` and records the exact `forked_from_event_id` and `parent_state_hash`.
- Two branches are equivalent only when their canonical state hashes and relevant ruleset versions match.
- A downstream model must reject or pause on a pre-state hash mismatch rather than silently continuing from a different board.
- Every move is replayed through the same versioned ruleset; captures, turn ownership and derived effects are recalculated, not trusted from narrative text.

### 7.4 Acceptance tests before implementation

1. Same state + same canonicalization produces the same hash across supported clients.
2. A single state change changes the hash.
3. Every event's pre-state hash equals the previous replay state hash.
4. Replaying a complete event branch reconstructs the recorded final state.
5. Illegal moves are rejected by the deterministic engine.
6. A branch fork records its parent and does not mutate the parent branch.
7. A deliberately mismatched state hash is detected before the next model is allowed to act.

Do not change `game-state.schema.json` or create a second parallel state format until this event contract is reviewed and a minimal fixture can be validated against the existing protocol.

## 8. Cross-model synthesis captured on 20 December 2026

This snapshot summarizes only the model responses that were readable in the connected browser session. It is not a live synchronized session and not a complete export of previous conversations.

### Accessible model responses
- Claude: reported that it had prepared a Java `ToxicityEngine` artifact and README, with signed signal channels, a safety gate, feedback-based utility learning and evidence labels. The actual downloadable source artifact was not readable in the tab extraction; its compile/test status remains **UNVERIFIED**. Do not import it as implemented code without obtaining the files and running the repository build.
- DeepSeek: emphasized signed signals, neurobiological/chemical causal chains, policy context and candidate agent-simulation frameworks.
- Gemini: contributed the canonical board-state / branch / hash / replay requirement; also argued for separating facts, models and hypotheses.
- Meta AI and Perplexity: emphasized preserving warning information, alternatives to harmful behavior, autonomy, harm reduction and evidence tags.
- Mistral: proposed separate signal decay, a craving differential equation, a reward-source HHI and additional guardian rules. These numeric parameters, HHI cut-offs and 30–90-day recalibration claims are **UNVALIDATED HYPOTHESES** and are not adopted as scientific or personal-health measures. A punitive XP freeze is rejected; safety gates may block an unsafe simulated action, but must not punish, shame or coerce a human participant.
- Qwen: the accessible page showed a related Signal-Kern / Guardian proposal and a large historical attachment; the complete attachment was not independently recovered in this browser pass.
- Grok: the tab was listed, but its conversation body was not readable in this session.

Google Docs, YouTube, and social-network tabs were visible by title/URL but their page bodies were not accessible through the current read permission. No transcript or private message from those tabs is represented as read.

### Accepted synthesis
- Preserve positive and negative signal channels as information, but do not equate this mathematical representation with a clinical or validated psychological model.
- Offer constructive alternatives and a voluntary pause/rest path; do not erase negative feedback, force positivity, create compulsive streaks or rank human worth.
- Maintain consent, privacy, dissent, source provenance and human approval for consequential external actions.
- Use the existing research intake, knowledge/evidence records, shared game-state snapshot and Q94 handoff rather than duplicating their schemas.

### Deferred or rejected proposals
- Do not adopt uncalibrated thresholds, decay constants, reward HHI targets or craving time constants as FACT.
- Do not use LLM majority voting as scientific evidence.
- Do not activate automatic cross-provider calls, external posting, personal-data synchronization or self-modifying objectives.
- Do not import a code artifact based only on another model's summary; source, licence, build and tests must be inspected first.

## 9. External framework note: Concordia

Google DeepMind's Concordia is a public Apache-2.0 library for generative agent-based social simulation. It models interacting entities in grounded physical, social or digital environments through entity components and an engine / Game Master pattern; it requires access to a standard LLM API: https://github.com/google-deepmind/concordia

Recommended Matrixgame use: a later **benchmark or adapter experiment** for social-agent scenarios after the local Matrixgame contracts and deterministic tests are stable. Do not replace Matrixgame's existing physics, causal-state or game engines, and do not add a runtime dependency solely because the framework exists.

The names LLM-Game-Lab and BDPD were mentioned by one model, but were not verified sufficiently in this research pass. They are not approved dependencies or current implementation targets.

## 10. Next steps and current status

1. Review this additive Q94 extension and the source references.
2. Keep the existing P0/P1 dependency chain `#168 → #174 → #175 → #177` unchanged.
3. After the stable protocol checkpoint, validate one generic turn-event fixture and replay test before changing any shared schema.
4. Keep Toxicity Reduction as an extension to the existing Neurogame × Social Intelligence document; do not create a duplicate engine.
5. Obtain and inspect Claude's actual Java artifact before considering code reuse.
6. Route further accessible model and transcript material through the existing Research Inbox and Research Signal schema.

**Status:** documentation proposal only. No new runtime module, model integration, game-event schema, cross-provider API call or automatic agent execution is implemented by this extension.
