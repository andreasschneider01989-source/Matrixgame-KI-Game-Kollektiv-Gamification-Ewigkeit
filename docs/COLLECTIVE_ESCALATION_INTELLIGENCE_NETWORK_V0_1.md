# Matrixgame — Collective Escalation & Intelligence Network v0.1

**Version:** 0.1.0  
**Status:** architecture proposal + dependency-free routing prototypes  
**Maturity:** MODEL / PROTOTYPE  
**Primary implementation:** Java 21 Matrix Core; Python reference and tribunal-process simulation  
**Not implemented:** hosted agent network, platform account integrations, autonomous messaging, real court access, hiring decisions or a continuously running background service.

> Route the problem to the right capability, preserve the person's choices, and return every verified solution to shared knowledge.

## 1. Purpose

This architecture combines five existing Matrixgame themes:
- Interaction, Motivation & Choice Guard;
- consent-based Communication Coordination;
- evidence-linked Karma and Contribution records;
- LUMINI / Career Scenario Lab and open-source contribution quests;
- the Matrix Core experiment loop: hypothesis → experiment → evidence → review → revision.

The aim is to reduce repeated explanations, lost requests, poor routing, inaccessible escalation paths, and unnecessary administrative work. The network should help people find the most competent and impartial next reviewer without treating hierarchy as a measure of human worth.

It is a proposal for a voluntary, permissioned network—not a claim that all internet services already expose APIs or that one agent can access every account.

## 2. Two distinct paths: service escalation and independent appeal

A business hierarchy and an appeal procedure are related but not identical.

### Service escalation ladder

| Tier | Role | Typical responsibility |
|---|---|---|
| 0 — PERSONAL_AGENT | Personal intake assistant | Understand request, summarize, collect missing context, draft |
| 1 — FRONTLINE | First-line support / employee | Resolve routine, documented cases |
| 2 — SPECIALIST | Domain expert | Diagnose technical, legal, education, account or safety-specific questions |
| 3 — TEAM_LEAD | Team lead / supervisor | Coordinate complex cases, allocate resources, review hand-offs |
| 4 — EXECUTIVE_REVIEW | Responsible management | Policy, cross-team or resource decisions |
| 5 — INDEPENDENT_REVIEW | Ombud / independent panel | Impartial reassessment, conflict-of-interest review |
| 6 — EXTERNAL_REVIEW | External dispute body / regulator / court | Independent procedure under the relevant rules and jurisdiction |

The normal path advances one tier at a time after an explicit unresolved or partial outcome. However, the system may bypass generic tiers when impact, complexity, safety or rights implications require a qualified specialist immediately.

### Independent appeal path

An appeal must not be treated as a request to speak to a more senior manager. It asks for a review that is procedurally independent of the original decision where possible.

- Identify the decision, decision-maker, reasons and evidence.
- Check whether the reviewer has a conflict of interest.
- Preserve the original decision and its evidence; do not overwrite history.
- Explain the available internal, independent and formal routes.
- Display real-world deadlines only from a reliable source and with jurisdiction/date.
- Never file a complaint, appeal or court document without the person's review and explicit approval.

At the external boundary, the agent must stop escalating automatically. It can explain known routes and help assemble a document bundle, but the person chooses whether and how to proceed.

## 3. Routing policy: capabilities and hard constraints, not a single score

Routing uses separate dimensions:
- impact (1–5);
- complexity (1–5);
- uncertainty / evidence gap (1–5);
- safety-critical flag;
- possible rights impact;
- conflict-of-interest flag;
- domain and required expertise;
- participant's explicit request for independent review.

Do not collapse these into a universal “case score”. Hard gates take precedence:

1. **Immediate safety concern:** route directly to an appropriately qualified human responder; agent only organizes information.
2. **Potential legal or fundamental-rights impact:** bypass generic advice and direct to a qualified human specialist; preserve deadlines and applicable procedures.
3. **Conflict of interest:** route to an independent reviewer.
4. **High impact + high complexity:** use specialist triage rather than repeated frontline transfers.
5. **Ordinary low-impact request:** personal agent → frontline → specialist as needed.

The router does not determine truth, culpability, legal merit, eligibility, or a person's character. It recommends a workflow and explains why.

A conceptual routing problem is: choose a suitable next reviewer subject to expertise, independence, consent, safety and rights constraints; then minimize avoidable hand-offs and missing context. This is a constrained multi-objective problem, not an instruction to maximize speed at the expense of fairness.

## 4. Agent roles and delegation

| Agent | May do | Must not do |
|---|---|---|
| Intake Agent | Summarize user-supplied request; identify missing fields | Infer motive, diagnosis or consent |
| Context Agent | Retrieve allowed project context and public references | Copy private conversations into public records |
| Domain Specialist Agent | Explain public documentation; compare options; reproduce a technical issue | Present an unverified answer as a binding decision |
| Counterargument / Red-Team Agent | Find counterexamples, missing evidence and alternative interpretations | Harass, pressure or impersonate a party |
| Mediation Assistant | Draft neutral summaries and options | Mediate without every person's opt-in |
| Escalation Router | Recommend next route based on explicit case signals | Decide the underlying dispute |
| Evidence Steward | Preserve provenance, versions and review status | Alter or silently erase prior evidence |
| Opportunity Curator | Match opt-in skills to public quests and real opportunities | Promise a job, payment, acceptance or reward |
| Human Reviewer | Make the decision within their real authority | Delegate accountability to an opaque model |

Permissions follow least privilege:
- account owner grants each agent a named resource scope;
- grants expire and can be revoked;
- default access is off;
- public research, private content reading and external actions are distinct scopes;
- consequential actions require explicit, per-action human approval;
- no agent may enter payment details, pay, subscribe, delete/publish account content, file formal appeals or make binding decisions through this prototype;
- sending a message requires an explicit approval of the specific draft and recipient;
- all participants must separately opt in to shared mediation.

No agent should run continuously merely because its specification exists. Background operation requires an explicitly deployed service, authenticated access, logs, rate limits, and user-visible pause/revoke controls.

## 5. Idea-to-opportunity pipeline

A proposal may travel upward to a maintainer, product owner, research lead or company contact—but “escalated” does not mean “accepted” or “rewarded”.

1. **Intake:** preserve the contributor's original idea and chosen attribution.
2. **Triage:** classify domain, duplicates, privacy, safety, urgency and permissions.
3. **Evidence pack:** cite sources, reproduce the issue, identify uncertainty and likely impact.
4. **Domain review:** ask maintainers or qualified specialists to assess feasibility.
5. **Decision:** accept, request changes, defer, reject with reasons, or route to a pilot.
6. **Pilot:** define scope, owner, risks, budget, acceptance criteria and rollback.
7. **Independent evaluation:** compare outcome with the baseline and record negative results.
8. **Recognition:** offer attribution, contribution XP, a paid task or a recruitment conversation only where a human organization explicitly confirms it.

The agent may prepare an evidence-linked portfolio and suggest public channels—GitHub Issues/Discussions, developer forums, official feedback portals or published calls. It must not spam executives or assume that a top-level contact exists. Employment, payment and prizes are never promised by a Karma score.

## 6. Platform integration: capability discovery, not universal access

A connector must publish a manifest containing:
- platform and API version;
- account types supported;
- read/write capabilities;
- required OAuth scopes and consent;
- quotas / rate limits;
- data not exposed by the API;
- retention and deletion behavior;
- actions requiring per-action approval.

### YouTube

The official YouTube Data API provides **commentThreads.list** for comment threads associated with a video or channel. A thread response may contain only a subset of replies; retrieving all replies requires **comments.list**. Public post-comment retrieval is still limited to selected launch partners, with broader general availability described as planned for 2027 in the current API documentation. This means a universal inbox containing every notification, like, recommendation and reply cannot be assumed.

Sources:
- https://developers.google.com/youtube/data/reference/rest/v3/commentThreads/list
- https://developers.google.com/youtube/data/guides/implementation/comments

### Instagram

Meta's documented comment-management path is scoped to Instagram Professional Accounts, a linked Facebook Page, a Meta App and the permissions required for the selected endpoints. Comment webhooks also require the relevant app permissions and subscription setup. This is not a general API for reading every personal Instagram interaction.

Sources:
- https://developers.facebook.com/docs/business-sdk/common-scenarios/instagram-management
- https://developers.facebook.com/docs/graph-api/webhooks/getting-started/webhooks-for-instagram/

### Unified local interaction inbox

Normalize only events actually provided by an authorized connector or deliberately imported by the user:

| Event type | Example |
|---|---|
| HUMAN_COMMENT | New comment from a person |
| HUMAN_REPLY | Reply to the user's comment |
| MENTION | User was mentioned |
| REACTION | Like / reaction when API exposes it |
| PLATFORM_RECOMMENDATION | Suggested video or account |
| SYSTEM_NOTICE | Security or account notice |
| UNKNOWN | Source does not reveal the event type |

The UI should separate human-to-human communication from recommendations and system notices. It should not label an event as a human message if the source cannot establish that fact. Local filters can group by type, person, project, urgency or “needs my response”; the user controls the classification and can correct mistakes.

For compromised accounts, use the platform's official security and recovery procedure. Do not put passwords, recovery codes, tokens or private account evidence in a public GitHub issue.

## 7. Legal and procedural review

The EU Digital Services Act provides a concrete example for certain platform decisions:
- Article 20 requires covered online platforms to provide an effective, user-friendly internal complaint system for specified decisions, including content restrictions and account suspension/termination, for at least six months after the user is informed of the decision.
- Article 20(6) requires those complaint decisions to be supervised by appropriately qualified staff and not taken solely by automated means.
- Article 21 provides access to certified out-of-court dispute settlement for covered decisions, without removing the right to bring a matter before a court under applicable law.

This does not make every disagreement with a platform eligible for DSA appeal; scope and facts matter.

Official source: https://eur-lex.europa.eu/eli/reg/2022/2065

For high-risk AI systems, Article 14 of the EU AI Act sets requirements for effective human oversight proportionate to risk and context. This prototype adopts the design principle of human oversight more broadly; it does not claim that every Matrixgame module is legally classified as high-risk.

Official source: https://eur-lex.europa.eu/eli/reg/2024/1689

## 8. Simulated tribunal and adversarial learning lab

A gamified review is a teaching and process-testing environment, not a real court and not a prediction of a judge's ruling.

Suggested roles:
- applicant / claimant;
- respondent;
- evidence clerk;
- source researcher;
- counterargument agent for each side;
- procedural-fairness auditor;
- neutral facilitator;
- human reviewer for any real-world consequence.

A simulation round:
1. State the question and what remedy is requested.
2. Record both positions in their own words.
3. List evidence with source, date, provenance and uncertainty.
4. Identify agreed facts and disputed claims.
5. Let each side respond to material evidence.
6. Check conflicts of interest and procedural fairness.
7. Generate possible outcomes: more evidence needed, correction, reconsideration, mediation, referral or no change.
8. Produce reasons, limitations and a next-step map.

The first Python simulation intentionally returns only:
- **RECUSAL_REQUIRED** when a reviewer reports a conflict;
- **INSUFFICIENT_RECORD** when basic procedural elements are missing;
- **REMANDED** for independent human merits review when the checklist is complete.

It does not issue guilt, liability, won or lost findings. Rewards should recognize accurate sourcing, fair summaries, relevant counterexamples, correction and procedural completeness—not victory, punishment or domination.

## 9. Metrics: inspect trade-offs, not human worth

Suggested operational measurements:
- number of hand-offs per case;
- time spent waiting for a real response, separated from processing time;
- repeat-explanation count;
- evidence completeness;
- first-contact resolution (domain-specific and not a quality proxy by itself);
- number of cases sent to the wrong specialist and rerouted;
- appeal outcomes and reasons;
- accessibility / language friction;
- user-reported clarity and ability to decline;
- cost of the agent workflow and its false-positive / false-negative rate.

Do not calculate a public responsiveness score or character score. Do not infer intent from silence. Do not optimize the system for the number of messages, escalations, clicks, conversions or hours online.

The quality of a decision is a vector: evidence quality, domain competence, impartiality, reason-giving, accessibility, reversibility and reviewability. A single scalar can hide unacceptable trade-offs.

## 10. Earth, Gaia and Kardashev-scale objectives

The network may connect verified research and engineering quests to long-range civilization goals—clean energy, circular materials, resilient habitats, biodiversity restoration, closed-loop life support and space infrastructure.

Keep these levels separate:
- individual contribution and skills;
- community and institutional outcomes;
- ecological and Earth-system indicators;
- energy and technological capacity;
- speculative space-habitat / terraforming scenarios.

A Kardashev-style energy measure describes energy use or power capacity, not happiness, fairness, ethics or individual Karma. Gaia-related models describe interacting Earth-system processes; they do not prove a global intention or a cosmic reward mechanism. Large-scale planetary or extraterrestrial interventions require independent ecological, biosafety, legal and planetary-protection assessment.

## 11. Data contracts and implementation

Files:
- **matrixgame-protocol/escalation-case.schema.json** — redacted case/routing record.
- **matrixgame-protocol/agent-grant.schema.json** — scoped, expiring, revocable agent permissions.
- **matrixgame-protocol/escalation-network.sql** — SQLite-compatible case, event, agent-grant, idea, contribution and simulated-review tables.
- **matrixgame-protocol/escalation_router.py** — Python reference router and simulated tribunal checklist.
- **matrixgame-protocol/test_escalation_router.py** — Python unit tests.
- **matrixgame-core/matrixgame-core/src/matrixgame/escalation/EscalationRouter.java** — Java 21 Matrix Core implementation.
- **matrixgame-core/matrixgame-core/test/matrixgame/escalation/EscalationRouterSelfCheck.java** — dependency-free Java checks.

### Core variables

| Name | Type | Meaning |
|---|---|---|
| case_id | String | Stable case identifier |
| domain | Enum | GENERAL / TECHNICAL / PLATFORM_ACCOUNT / EDUCATION / EMPLOYMENT / CONSUMER / LEGAL / HEALTH / SAFETY / RESEARCH |
| impact_level | Integer 1–5 | Impact estimate, not legal severity |
| complexity_level | Integer 1–5 | Problem complexity |
| uncertainty_level | Integer 1–5 | Evidence / context uncertainty |
| safety_critical | Boolean | Hard-gate signal requiring human specialist review |
| rights_impact | Boolean | Potential rights impact requiring qualified human review |
| conflict_of_interest | Boolean | Independent reviewer preferred |
| current_tier | Enum | Current review tier |
| outcome | Enum | Explicit review outcome |
| evidence_references | String[] | Source pointers, not copied secrets |
| human_decision_required | Boolean | Always true for consequential decisions |
| agent_grant | Scoped record | Resource, capability, expiry and revocation |

### Java use

~~~java
var signal = new EscalationRouter.CaseSignal(
    "case-001", EscalationRouter.Domain.PLATFORM_ACCOUNT,
    2, 2, 3, false, false, false, List.of("source://user-selected")
);
var route = EscalationRouter.initialRoute(signal);
System.out.println(route.targetTier());
~~~

Compile the Matrix Core with Java 21 and run **bash test.sh** (or **./test.ps1** on Windows PowerShell).

### Python use

~~~python
from escalation_router import CaseSignal, Domain, EscalationRouter

signal = CaseSignal("case-001", Domain.EDUCATION, 3, 3, 2)
decision = EscalationRouter.initial_route(signal)
print(decision.target_tier)
~~~

Run the reference checks with **python -m unittest -v test_escalation_router.py** from **matrixgame-protocol/**.

## 12. Initial quests

### ESC-001 — Run a support escalation simulation
Create 10 synthetic cases: five routine, three complex, one rights-impact case and one conflict-of-interest case. Check that the router's first tier matches the declared rule and that the reasons remain visible.

### ESC-002 — Verify independent review
Generate cases with and without a conflict-of-interest flag. Confirm that the conflicted reviewer never determines the final result and that unresolved external cases stop at the configured boundary.

### ESC-003 — Simulated tribunal lab
Create two-sided fictional case bundles with evidence references. Test missing evidence, missing response opportunity, reviewer conflict and a complete procedural record. Ensure the simulation never presents itself as a real ruling.

### ESC-004 — YouTube comment inbox adapter
Use a user-authorized test channel or public sample video. Compare **commentThreads.list** with **comments.list**; record incomplete replies and quota limits. Categorize event types only where the API supplies enough information.

### ESC-005 — Instagram connector capability manifest
Document Professional Account prerequisites, linked Page, app permissions, webhooks, read/write boundaries and what cannot be retrieved. No personal account scraping.

### ESC-006 — Idea to verified contribution
Convert one Matrixgame improvement into an evidence pack, independent review, small pilot and attribution record. Any paid work or hiring conversation must be explicitly confirmed by a real organization.

### ESC-007 — Review the reviewer
Use synthetic cases to audit routing bias, false urgency, over-escalation, under-escalation, accessibility, and whether a participant can decline, pause or request another reviewer.

## 13. Acceptance criteria

- [ ] Every case has a domain, evidence references, uncertainty and current tier.
- [ ] High-impact / safety / rights cases can bypass generic triage.
- [ ] An explicit appeal request can reach independent review without requiring approval from the original reviewer.
- [ ] Conflict-of-interest cases are routed away from the conflicted reviewer.
- [ ] Silence and elapsed time alone never change case status.
- [ ] External review is a finite endpoint; legal deadlines are not invented.
- [ ] Agent grants are scoped, expiring and revocable.
- [ ] No agent makes a binding decision, pays, subscribes, files a formal appeal or changes an account.
- [ ] Any message sent by an agent requires explicit approval of that exact message.
- [ ] Simulated tribunal outputs are procedural learning results, never real legal findings.
- [ ] Platform adapters state real API limits and authorization scopes.
- [ ] Ideas are not promised jobs, awards or payment; human organizations confirm real opportunities.
- [ ] Private source text and sensitive data are absent from public records.

## 14. Related Matrixgame work

- [Choice Guard and Motivation Protocol](INTERACTION_MOTIVATION_CHOICE_GUARD_V0_1.md)
- [Opt-in Contribution & Social Karma Ledger](OPT_IN_CONTRIBUTION_AND_SOCIAL_KARMA_LEDGER_V0_1.md)
- [Collective Improvement Network](COLLECTIVE_IMPROVEMENT_NETWORK.md)
- [Collective AI Accessibility](COLLECTIVE_AI_ACCESSIBILITY_AND_GLOBAL_PARTICIPATION.md)
- [Social Intelligence / Consent & Cooperation](social-intelligence/README.md)
- [LUMINI Career Scenario Lab — Issue #22](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/22)
- [Interaction friction budget — Issue #223](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/223)

**Completion statement:** The first Java and Python routing prototypes and their self-checks exist. This is not a hosted agent network, platform connector, automated appeals service, employment marketplace or universal collective intelligence service. Each of those requires separate implementation, authorization, review and testing.
