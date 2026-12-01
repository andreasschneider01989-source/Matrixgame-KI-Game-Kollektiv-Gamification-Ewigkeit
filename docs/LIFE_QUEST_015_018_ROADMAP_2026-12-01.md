# LIFE Quest 015–018 — Collective Agent Evolution Roadmap

Date: 2026-12-01  
Status: exploratory architecture savepoint; no stable code changed.

## Why this roadmap exists

The LIFE Quest survival experiments are a practical, deterministic foundation for the wider MACH-XM and Collective AI Games vision. The next social-strategy experiment should remain focused, while the larger ideas are preserved as explicit follow-up work rather than forgotten or mixed into one oversized implementation.

## Stable architecture contract

`WorldState → ObservationEnvelope → PolicyProposal → Resolver → Metrics → VersionedResult`

- The world state is authoritative and owned by the simulation.
- Each agent receives only an explicit observation envelope.
- Policies are pure proposal functions; they do not mutate the world.
- The resolver validates and applies actions.
- Metrics and result artifacts preserve enough provenance for replay.
- Stable and exploratory work remain separate; existing baselines are not overwritten.

## Perception Matrix (planned LIFE Quest 016)

Perception is a capability profile, not a hard-coded assumption. Candidate channels:

| Channel | Meaning | Default |
|---|---|---|
| LOCAL_RADIUS | Nearby terrain/resources within a configured radius | enabled |
| MAP_KNOWLEDGE | Complete static map layout | disabled |
| LIVE_WORLD | Filtered dynamic world facts | disabled |
| COMMUNICATION | Explicit messages received from other agents | disabled |

Every experiment declares its profile. Tests must demonstrate that disabled channels do not leak information. The same world and seed can be evaluated under multiple profiles to quantify information advantage, efficiency and robustness.

## Algorithm Discovery & Communication (planned LIFE Quest 017)

Agents may formulate strategy proposals in a structured, inspectable format:

- objective and hypothesis;
- mathematical description and pseudocode;
- required observation channels;
- implementation or code-patch proposal;
- expected complexity and known failure modes;
- provenance, parent version and reproducible test cases.

Proposals are messages/data first. Agents can critique, reproduce and compare them. A proposal is not trusted merely because an agent produced it.

## Sandboxed Code Proposal Pipeline (planned LIFE Quest 018)

Generated code remains untrusted. A candidate must pass schema validation, static checks, dependency allow-listing, isolated no-network execution, unit/property/regression tests and baseline comparisons. Accepted candidates are stored as reviewable patches. Explicit human approval is required before stable code changes.

No agent receives credentials, unrestricted filesystem access, network access or automatic repository-write permissions through the experiment runtime.

## Immediate sequence

1. Complete LIFE Quest 015 (#153): repeated social interaction, deterministic turn order, explicit payoff rules and cooperation metrics.
2. LIFE Quest 016: add configurable perception profiles, including full-map access as an optional experimental condition.
3. LIFE Quest 017: add algorithm proposal objects and agent-to-agent critique/communication.
4. LIFE Quest 018: validate candidate code in a sandbox and require human approval for stable integration.

## Evidence and safety boundaries

This is a synthetic game-theory and software architecture experiment. It does not establish general intelligence, self-awareness, real-world ecological validity or reliable autonomous programming. Algorithm proposals and generated code are untrusted until independently evaluated.

## Safe-point rules

- Additive changes only; do not delete or overwrite prior experiment baselines.
- Keep one experiment version and one result artifact per defined run.
- Record branch, commit, test command, result and known limitations.
- Do not merge automatically.
