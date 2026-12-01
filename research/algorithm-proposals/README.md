# LIFE Quest 017 — Algorithm Proposal Objects

## Purpose
Provide a strict, versioned data contract for candidate strategy ideas and agent-to-agent critique. This quest makes proposals inspectable and reproducible; it does not execute them or establish that a proposed strategy performs well.

## Proposal contract
Each `algorithm-proposal.v1` object records:
- objective and falsifiable hypothesis;
- method summary and readable pseudocode;
- required Quest 016 observation channels;
- input contract, complexity and known failure modes;
- candidate patch text (inert data only);
- provenance (agent/run/scenario/seed);
- reproduction commands and test-case references.

The validator rejects unknown fields, missing values, unsupported or duplicate observation channels, malformed provenance and unsupported schema versions.

## Critique contract
Each `algorithm-critique.v1` object references a proposal and records:
- verdict: `ACCEPT`, `REVISE`, `REJECT` or `UNCERTAIN`;
- rationale and evidence;
- whether reproduction was performed, with command and result reference.

A verdict is an agent/reviewer statement, not an automatic merge or trust decision. The fixture intentionally uses `REVISE` and `UNCERTAIN` because no strategy benchmark has been run.

## Run
```bash
node --test research/algorithm-proposals/algorithm-proposals.test.mjs
node research/algorithm-proposals/run-proposal-validation.mjs
```

The CLI emits deterministic JSON. Repeating the same command against the same fixture should produce byte-identical output.

## Safety and evidence boundary
- Proposals and candidate patches are inert JSON/text.
- No `eval`, dynamic import, subprocess, network access, filesystem writes or generated-code execution is present.
- The validator checks structure and references, not semantic truth or strategy quality.
- The fixture is synthetic. No real-world, ecological or human-behavior conclusion follows.
- Quest 018 is required before any generated code can be executed, and it must use isolation, resource limits, static/dependency checks, tests, baseline comparison and explicit human approval.
- Additive exploratory work only; LIFE Quest 013–016 baselines are unchanged.
