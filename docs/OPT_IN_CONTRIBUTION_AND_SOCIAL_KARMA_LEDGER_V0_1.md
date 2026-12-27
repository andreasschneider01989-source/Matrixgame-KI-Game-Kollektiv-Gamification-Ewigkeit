# Matrixgame — Opt-in Contribution & Social Karma Ledger

**Version:** 0.1.0  
**Status:** Proposed design / review draft  
**Implementation status:** PLANNED — no public scoring service, token, wallet, or automated employment matching is implemented by this document.

> Make useful contributions visible. Keep people free.

## 1. Purpose and terminology

This proposal connects the existing cooperative AI economy (Issue #98), public onboarding (Issue #127), Collective Improvement Network (Issue #58), Learning Quests, and Social Intelligence guidance.

**Karma** is used only as an optional game metaphor for reflected contribution, learning, and cooperation. It is not a claim about cosmic justice, religious truth, moral worth, personality, intelligence, health, desirability, or a person's overall value.

The system must not collapse every dimension into one global score. It should show specific achievements and evidence, with user-controlled visibility.

## 2. Five separate ledgers — never silently merge them

| Ledger | What it records | Default visibility |
|---|---|---|
| Resource ledger | Actual / estimated / simulated compute, tokens, tool calls and time; each with a unit and source | Private |
| Contribution ledger | Reviewable artifacts: tests, code, documentation, research, useful issue reports, accessibility fixes | Private until the contributor publishes an artifact |
| Capability passport | Skills a person chooses to declare, plus assessed evidence and completed learning quests | Private; share selected credentials by choice |
| Collaboration record | Scoped, voluntary acknowledgements for a specific shared task or deliverable | Private; public only with all relevant parties' consent |
| Personal reflection journal | The user's own feelings, needs, boundaries, social goals and reflections on interactions | Private, user-controlled |

A record in one ledger must not automatically change another. For example, compute use is not proof of contribution quality; a social interaction is not proof of a professional skill; and a personal journal entry must never become public reputation data.

## 3. What can earn contribution XP

Reward observable and reproducible outputs, not activity volume.

Illustrative starting schedule (MODEL; values must be tuned with participant feedback):

| Verified contribution | Example XP |
|---|---:|
| Clear issue report with reproduction steps or a sourced research question | 5 |
| Traceable source synthesis with uncertainty and limitations | 10 |
| Reproducible test, dataset fixture, or worked example | 15 |
| Accepted documentation or accessibility improvement | 15 |
| Reviewed code / model improvement with passing relevant tests | 20 |
| Independently reproduced result or useful counterexample | 20 |
| Maintainer-accepted release-quality contribution | 25 |

Rules:
- Award points only against published acceptance criteria and an evidence reference.
- Make point calculations deterministic, versioned, and auditable.
- Allow shared/team XP when work was genuinely collaborative.
- Do not award points for message count, token consumption, online hours, likes, popularity, sexual or romantic activity, intimate disclosures, or agreement with an AI.
- No negative XP for asking for help, uncertainty, missed days, rest, an unfinished quest, declining a request, or withdrawing consent.
- Correct mistaken awards with an audit entry and explanation; never silently erase history.
- XP is not salary, provider quota, cryptocurrency, investment, or a promise of future employment.

## 4. Skill recognition and opportunity matching

A capability passport should describe specific skills, not rank people. A skill record may include:
- skill ID and level descriptor;
- whether it is self-declared, demonstrated, peer-reviewed, or externally certified;
- links to work samples and tests;
- assessment criteria, assessor, date, and expiry/review date where relevant;
- limitations and what has not been assessed.

Use established portable credential formats rather than inventing a proprietary badge format. Open Badges 3.0 aligns achievement credentials with the W3C Verifiable Credentials Data Model 2.0. Sharing remains optional and user-controlled.

Potential later feature: a contributor may opt in to receive suggestions for suitable quests, collaborators, learning paths, or paid work opportunities based on declared interests and demonstrated skills. These are recommendations, not hiring decisions or guarantees. A human must make consequential employment, income, access, or eligibility decisions.

## 5. Social and relationship information: strict privacy boundary

The public Karma system must not score named family members, friends, romantic partners, colleagues, or other people based on one person's account of an interaction.

In particular:
- No public negative reputation score for not replying, needing distance, declining a request, or choosing not to participate.
- No inference that silence proves hostility, manipulation, or intent.
- No scoring of sexual activity, intimacy, attractiveness, relationship status, health, diagnosis, addiction, or other sensitive personal information.
- No contact pressure, retaliation, automated shaming, or AI-generated punishment.
- A user's own private journal may record: observable event, interpretation, feeling, need, request, uncertainty, and next step. It must distinguish observation from inference.
- A neutral coordination state such as `PENDING`, `PAUSE_REQUESTED`, `DECLINED`, or `RESOLVED` is preferable to a character judgment.
- Interpersonal feedback is shared only when the author chooses to share it and the subject has a fair opportunity to respond, correct, or contest it.

A personal boundary is valid without assigning another person a moral score. A participant may reduce their own investment in a relationship without turning that decision into a public penalty.

## 6. AI communication agents

An AI agent may help a participant:
- summarize their own notes;
- separate facts, interpretations, feelings, and requests;
- draft a message for the user to review;
- suggest a pause, clarification question, or mutually acceptable next step.

An agent must not impersonate a person, send messages without explicit authorization, infer consent from silence, negotiate on behalf of another person without their opt-in, or disclose private context. A shared mediation agent requires informed opt-in from every participant, visible attribution, and a way to stop the process.

The machine-readable coordination contract is [communication-coordination.schema.json](../matrixgame-protocol/communication-coordination.schema.json), with a private request example in [communication-coordination.example.json](../matrixgame-protocol/communication-coordination.example.json). The interaction and subscription safeguard is specified in [Interaction, Motivation & Choice Guard v0.1](INTERACTION_MOTIVATION_CHOICE_GUARD_V0_1.md), with a local deterministic JS prototype and tests. It records coordination metadata only. It has no response-speed score, no non-response penalty, and no capability to compel a reply. Agent delegation is scoped, time-limited, revocable, off by default, and requires human review before sending a message.

## 7. Currency and resource exchange: staged approach

**MVP:** non-transferable, non-redeemable game XP and simulated credits only. Label every value as `REAL`, `ESTIMATE`, or `GAME`; include unit, source, timestamp, and calculation version. Never imply that simulated credits represent provider compute, money, or a claim on another person's labour.

**Later research only:** transferable tokens, blockchain, cash conversion, marketplaces, or exchangeable compute credits require separate threat modelling, governance, accessibility testing, security review, and jurisdiction-specific legal assessment before any pilot. Do not introduce speculation, pay-to-win, hidden fees, artificial scarcity, or financialized pressure into the learning loop.

## 8. Proposed event record

Illustrative YAML, not yet a validated schema:

```yaml
id: "karma.event.0001"
schema_version: "0.1.0"
actor:
  local_subject_id: "user-controlled-pseudonymous-id"
scope: "contribution"
event_type: "reproducible_test"
artifact:
  uri: "https://github.com/example/project/pull/42"
  commit: "optional-commit-sha"
evidence:
  status: "HUMAN_REVIEWED"
  criteria:
    - "test is reproducible"
    - "environment and result are recorded"
reward:
  ledger: "contribution_xp"
  amount: 15
  unit: "XP"
  ruleset: "matrixgame-karma-0.1.0"
  value_class: "GAME"
visibility: "PRIVATE"
created_at: "YYYY-MM-DDThh:mm:ssZ"
appeal:
  status: "OPEN"
  correction_history: []
```

The public event must omit private journal content and personal identifiers. Prefer artifact-level evidence and pseudonymous subject references. The machine-readable award record is defined in [contribution-karma-event.schema.json](../matrixgame-protocol/contribution-karma-event.schema.json); the learning-goal contract is [motivation-quest.schema.json](../matrixgame-protocol/motivation-quest.schema.json).

## 9. Governance and safeguards

- Opt in explicitly; participation and public sharing are separately optional.
- Private by default; collect the minimum data needed for the chosen purpose.
- Provide export, correction, withdrawal, and deletion paths where legally and technically possible.
- Publish scoring criteria and ruleset versions before awarding points.
- Offer human review and a contest/correction process.
- Audit for bias, accessibility barriers, collusion, retaliation, brigading, gaming, and disproportionate burdens on newcomers.
- Do not use the score as an automated basis for employment, credit, housing, healthcare, benefits, or other consequential access.
- Do not infer sensitive traits or use health, addiction, sex-life, or relationship information to rank contributors.
- Preserve the existing Matrixgame distinction between FACT, MODEL, HYPOTHESIS, OPEN, and FICTION, and between PLANNED, PROTOTYPE, IMPLEMENTED, TESTED, and VERIFIED.

This is a product-design proposal, not a legal compliance assessment. Any real deployment that processes personal data or affects opportunities needs a proper data-protection and legal review.

## 10. First quests

### KARMA-001 — Build a private skill passport
Choose up to five skills to develop. For each, record a self-assessed starting point and one small work sample or learning task. Do not publish the profile by default.

**Done when:** the participant can export their own record and choose exactly which evidence, if any, to share.

### KARMA-002 — Turn one contribution into verified evidence
Select a small existing Matrixgame task. Define acceptance criteria, add a reproducible artifact, request a review, and record the result.

**Done when:** the XP event links to the artifact, ruleset version, and review status.

### KARMA-003 — Practice reciprocal communication
Use a private rehearsal to separate observation, interpretation, feeling, need, and request. Draft one respectful clarification or appreciation message. Sending it remains the user's choice.

**Done when:** the participant can pause or stop without losing points.

### KARMA-004 — Create a safe social participation quest
Choose one voluntary low-pressure activity (for example a self-help meeting, hobby group, family coffee, or technical meetup). Track only the participant's own preparation and reflection, privately.

**Done when:** the participant can record attendance or choose not to attend without penalty or public disclosure.

### KARMA-005 — Prototype a work-opportunity pathway
Map a real task to its expected skills, effort, safety requirements, payment agreement, and completion evidence. Match opportunities to a person's opt-in skill passport with human review.

**Done when:** no work begins before scope, safety, hours, payment, and responsibility are clear; recommendations remain non-binding.

## 11. Implementation sequence

1. **Documentation only:** review this design alongside Issues #98, #127, and #58.
2. **Local deterministic ledger:** implement event validation and XP calculation with unit tests; no account-wide or public score.
3. **Private UI:** show separate ledgers, provenance, ruleset version, export and deletion controls.
4. **Portable achievements:** evaluate Open Badges 3.0 / W3C VC interoperability for selected skill credentials.
5. **Opportunity suggestions:** only after consent, fairness, accessibility, and human-review requirements are tested.
6. **Tokenization:** out of scope until separate approval and legal/security assessment.

### Initial acceptance criteria

- [ ] Resource values are always labelled REAL / ESTIMATE / GAME.
- [ ] A contribution award always points to explicit criteria and evidence.
- [ ] Identical event sequences under the same ruleset produce identical XP totals.
- [ ] Private journal data never appears in public exports or credentials.
- [ ] No person-level global reputation score is calculated or displayed.
- [ ] No penalty is applied for silence, pause, refusal, rest, or withdrawal.
- [ ] Users can inspect the reason for an award and request correction.
- [ ] No real-money, crypto, employment, provider-quota, or compute-capacity claim is implied.
- [ ] Existing game simulation state, controls, and physics are unaffected.

## 12. Meta-development metrics: keep different scales separate

A future Matrixgame dashboard may connect individual learning, collective capability, planetary habitability, and long-term civilization scenarios. These are different measurement levels and must not be collapsed into a single Karma score.

- **Kardashev-type energy scale:** a descriptive astrophysical model of the power a civilization can harness or produce. Published extensions express a continuous value from power in watts, for example `K_P = log10(P / 10^6) / 10`. It can inform energy and space-infrastructure scenarios, but does not measure ethics, happiness, ecological health, equality, or the quality of relationships. Pair it with separate indicators such as ecological integrity, renewability, waste heat, life-support resilience, distribution, and human wellbeing. Reference: [Gray, The Extended Kardashev Scale (2020)](https://iopscience.iop.org/article/10.3847/1538-3881/ab792b).
- **Gaia / Earth-system models:** model specific feedbacks among atmosphere, oceans, geology, organisms, and energy flows. A model's causal links are hypotheses or measured relationships with stated scope; they do not prove a planet-wide intention or a supernatural reward system.
- **Hawkins-style consciousness maps:** may be discussed as a spiritual or cultural framework for personal reflection, but the project should not present the numerical scale as an independently validated psychometric instrument. It must not be used to rank people, allocate work, or infer someone's mental state.
- **Human and social development:** use separate, opt-in and ethically reviewed indicators, ideally at aggregate or self-report level. No individual moral score.

Any composite index must publish definitions, units, data provenance, uncertainty, normalization, weights, sensitivity analysis, and known omissions. A dashboard should show the dimensions separately before offering any optional composite view.

## 13. References and existing Matrixgame documents

- [Cooperative AI Economy — Issue #98](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/98) — resource / token / time / quest points.
- [Public Matrixgame onboarding — Issue #127](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/127).
- [Collective AI & Human Contributions — Issue #58](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/58).
- [Learning Quests and Responsible Gamification](LEARNING_QUESTS_AND_GAMIFICATION.md).
- [Collective Improvement Network](COLLECTIVE_IMPROVEMENT_NETWORK.md).
- [Social Intelligence: Consent & Cooperation](social-intelligence/README.md).
- [W3C Verifiable Credentials Data Model 2.0](https://www.w3.org/TR/vc-data-model/).
- [1EdTech Open Badges 3.0](https://www.1edtech.org/standards/open-badges).
- [GDPR, Article 22 — automated individual decision-making and profiling](https://eur-lex.europa.eu/eli/reg/2016/679/2016-05-04/eng).
