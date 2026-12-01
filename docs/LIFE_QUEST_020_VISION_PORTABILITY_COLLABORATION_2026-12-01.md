# LIFE Quest 020 — Vision Portability, Human Collaboration & Resource Coordination

**Date:** 2026-12-01  
**Status:** exploratory architecture and first portable-package contract; no stable runtime behavior changed.

## 1. Why this capability matters

A strong vision is useful only if other people and systems can understand it, evaluate it, adapt it without losing meaning, and contribute without being forced into the original author's workflow. Matrixgame should therefore make its knowledge and project structures portable across repositories, tools, AI systems and human communities.

The goal is not to maximize contacts, activity or resource consumption. It is to reduce friction between a meaningful shared goal and a voluntary, well-informed contribution.

## 2. Capability map

### 2.1 Portable vision and knowledge packages
A package should carry:
- stable identity, semantic version and creation/update metadata;
- short human-readable purpose and intended audience;
- goals, measurable outcomes and dependencies;
- terminology and architecture contracts;
- evidence labels (FACT/MEASUREMENT, MODEL, HYPOTHESIS, FORECAST, DECISION, FICTION/GAME MODEL);
- provenance, source references and known limitations;
- license, privacy classification and export/import compatibility;
- open questions, next steps and reproducible examples.

The package must remain useful as Markdown for people and as validated JSON for software. A package should not silently convert an assumption into a fact or discard uncertainty.

### 2.2 Transformation and interoperability
Adapters may translate between repository documents, issue trackers, project plans and future tools. Every adapter must declare:
- input and output formats and versions;
- fields mapped, omitted or transformed;
- semantic-loss warnings;
- preserved IDs, provenance, licenses and evidence labels;
- deterministic round-trip tests where round trips are meaningful.

Do not promise lossless conversion when target formats cannot represent the same concepts. Report unsupported fields explicitly.

### 2.3 Human and community collaboration
Discovery should focus on public, task-relevant information: a community's published scope, contribution guide, public contact route, stated expertise and participation conditions. Record the source and last-verified date. A match is a reason to investigate, not an endorsement or a claim about a person's private traits.

Useful collaboration artifacts:
- a one-page project brief;
- a small, well-scoped issue with acceptance criteria;
- a contribution guide and local setup instructions;
- a collaboration invitation that states the purpose, expected effort, freedom to decline and contact route;
- meeting agenda, decision record and handoff packet.

No one is contacted and no public post is made automatically. A human reviews the recipient, message, context and timing before outreach.

### 2.4 Resource coordination
Represent resources explicitly rather than assuming unlimited capacity:
- time and attention;
- skills and availability voluntarily offered;
- compute, storage and software/tool access;
- funding or material resources, where explicitly authorized;
- maintenance and review capacity;
- dependencies, deadlines and opportunity costs.

A resource allocation proposal should compare alternatives, expose constraints and uncertainty, identify who benefits and who bears costs, and remain a proposal until an authorized person approves it.

### 2.5 Motivation and contribution design
Support durable motivation through:
- meaningful purpose and clear impact;
- autonomy and an easy way to decline or leave;
- achievable tasks and visible progress;
- learning value, feedback and fair attribution;
- recognition chosen by the contributor;
- realistic workload and transparent expectations.

Avoid coercive streaks, shame, hidden persuasion, manipulative reward loops or optimizing activity metrics at the expense of wellbeing and actual outcomes.

## 3. Initial data contracts

The first implementation should be small and offline:
- `VisionPackage`: portable project context and provenance;
- `CapabilityOffer`: voluntarily offered skill/resource with scope, constraints and expiry;
- `CollaborationOpportunity`: task, required capabilities, effort, dependencies and opt-in conditions;
- `ResourceAllocationProposal`: proposed assignment with alternatives, costs, benefits and approval state;
- `CommunicationPacket`: purpose, recipient context, message draft and human-approval state;
- `ContributionRecord`: artifact, contributor attribution, license, review and outcome.

The first deliverable in this branch is the `VisionPackage` contract and a synthetic example. Other objects remain planned until the package format is reviewed.

## 4. Matching and resource allocation model

A candidate match can be ranked using transparent, task-specific dimensions such as:
- capability fit;
- availability and effort fit;
- dependency readiness;
- expected contribution value;
- learning value;
- maintenance and coordination cost;
- privacy, licensing and safety constraints.

Hard constraints (consent, permissions, legal/licensing restrictions, safety and budget authorization) are gates, not weights that can be traded away for a higher score. A weighted score is only a decision aid; show its components, alternatives and uncertainty. Never infer sensitive personal traits or treat a person's silence as consent.

For multiple participants and tasks, a later optimizer may compare feasible assignments and Pareto trade-offs. It must not make commitments, contact people, spend money or allocate real resources without explicit human authorization.

## 5. Evaluation

Potential measures:
- time for a new person or agent to understand a project;
- package import/export validity and round-trip semantic preservation;
- number and severity of lossy transformations;
- time from identified need to a clearly scoped contribution opportunity;
- voluntary opt-in, decline and exit experience (without penalizing refusal);
- task completion, time-to-value and review burden;
- resource bottlenecks, unused capacity and maintenance load;
- distribution of benefits and burdens;
- privacy, licensing and safety incidents;
- contributor feedback where voluntarily provided.

Do not optimize contact count, message volume, hours contributed or retention in isolation. Those can become harmful proxies.

## 6. Governance and boundaries

- Participation is voluntary, informed and revocable.
- Publicly discoverable information is not permission for intrusive profiling.
- Store only task-relevant information and respect source terms and licenses.
- No automatic outreach, public posting, spending, hiring, scheduling or resource commitment.
- No hidden persuasion or pressure disguised as gamification.
- Contributors choose attribution and recognition preferences where feasible.
- Conflicts and dissent remain visible; no single agent unilaterally controls collective priorities.
- Preserve stable/exploratory separation, version history and rollback.

## 7. Implementation sequence

1. Define and validate a portable `VisionPackage` JSON contract.
2. Add a synthetic package and deterministic validation/round-trip tests.
3. Generate a concise Markdown handoff brief from the package.
4. Add a synthetic capability/opportunity matcher with transparent scoring and hard consent/permission gates.
5. Test missing data, conflicting constraints, uneven resource distribution and adapter loss.
6. Only later consider public community discovery; require source verification, privacy review and human approval.
7. Only later connect external project tools or communication channels, with explicit scopes and per-action approval.

## 8. Relationship to the rational strategic loop

Quest 020 operationalizes the transfer and collaboration layer around the existing loop:

`Perception → Evidence → Causal Model → Goal Graph → Plan Candidates → Evaluation → Authorized Collaboration/Resource Proposal → Measured Outcome → Reusable Learning`

Quest 019 determines why and how to plan. Quest 020 makes the resulting context portable and makes suitable voluntary collaboration and resource coordination easier. Quest 018 remains a prerequisite before any untrusted generated code is executed.

## 9. Evidence boundary

The package schema and fixture are software artifacts. They do not prove that a community is suitable, that a collaborator will participate, or that a resource allocation is optimal. Real-world matches require current source checks and human judgment. This quest aims to make collaboration more legible, fair, reversible and efficient—not automatic or coercive.

**Design principle:** make the vision easy to carry, the work easy to understand, the invitation easy to decline, and the contribution easy to reuse.
