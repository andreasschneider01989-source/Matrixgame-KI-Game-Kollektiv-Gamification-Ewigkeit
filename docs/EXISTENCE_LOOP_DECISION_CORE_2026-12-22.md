# Matrixgame — Existence Loop Decision Core

**Version:** 0.1.0  
**Date:** 22 December 2026  
**Status:** experimental, dependency-free Java 11 reference slice  
**Package:** `de.matrixgame.collective`  
**Implementation boundary:** decision comparison and model diagnostics only; not a consciousness simulator or autonomous action executor.

## 1. Connection to the original Loop der Existenz

The source concept describes a repeating cycle:

1. Observe a current system state and uncertainty.
2. Compare candidate actions over a declared time step.
3. Evaluate predicted consequences.
4. Identify contradictions, error, evidence gaps and bottlenecks.
5. Create a resolution quest and test a better alternative.
6. Compare the next result with the baseline and preserve the evidence.

This Java slice implements the decision-comparison and diagnostic parts. A domain simulator must still supply its own transition model and predictions. The class does not advance physical state, infer subjective experience, or perform external actions.

## 2. Seven independent outcome dimensions

Each candidate provides normalized [0, 1] model estimates for:

- wellbeing;
- autonomy;
- relationships;
- learning;
- resource resilience;
- ecological regeneration;
- evidence quality.

These dimensions are an engineering contract, not validated psychometric scales. They must be operationalized for each scenario and accompanied by sources, assumptions, and limitations. They are not combined into a universal score by default.

## 3. Decision method

A candidate contains expected outcomes, uncertainty margins, a declared risk estimate, and explicit consent/review flags. The core applies hard gates before comparison:

- reject a candidate when risk exceeds the configured maximum;
- reject consent-dependent options when consent is not confirmed;
- require human review for irreversible options;
- enforce any scenario-specific minimum lower bounds.

For Pareto comparison, the conservative lower-bound vector is:

\[
L_d = \max(0, E_d - U_d)
\]

where \(E_d\) is an expected normalized outcome and \(U_d\) is an uncertainty margin. This margin is not a statistical confidence interval unless a domain model calibrates it.

The Pareto frontier preserves alternatives that trade off different objectives. A single recommended candidate is returned only when the caller explicitly supplies scenario-specific weights summing to one. The score is:

\[
J(a)=\sum_d w_d E_d(a)-\lambda_r R(a)-\lambda_u\,\overline{U}(a)
\]

Weights and penalties are visible inputs. Changing them can change the recommendation. A recommendation is advisory and still requires a human decision.

## 4. Inverted objective as adversarial diagnosis

The inverted pass does not maximize real-world harm. It detects normalized model failure signals:

- prediction error;
- constraint violations;
- evidence gaps;
- capacity bottlenecks;
- stagnation.

Signals above a declared threshold create `RESOLVE_*` quest suggestions. They do not generate harmful actions. Raw physical entropy in J/K, Shannon information entropy in bits, and subjective wellbeing are separate constructs and must not be added together without a defined model.

## 5. Evaluation integrity: task, evidence and score are separate

The agent that performs a task must not be the only authority that decides whether the task succeeded.

The Java `EvaluationReceipt` adds a small signed-receipt contract. It binds a run ID, candidate-agent ID, independent evaluator ID, rubric version, artifact SHA-256, evidence-bundle SHA-256, task-specific score and issuance timestamp. The evaluator signs the canonical receipt with an RSA private key. A verifier checks the signature and the expected principal, rubric and artifact metadata against a public key obtained from a separate trusted registry.

Required deployment separation:

1. Candidate agents may write task outputs to a submission area, but cannot modify the evaluator executable, rubric, trusted public-key registry or receipt ledger.
2. The evaluator runs in a separate permission boundary and holds the signing key outside candidate-controlled workspaces.
3. The evaluator independently replays tests or checks the submitted artifact; it does not trust a score reported by the candidate.
4. Receipts and run events are stored in append-only or independently audited storage, with versioned timestamps and artifact hashes.
5. Hidden tests, held-out data or randomized test instances are used where appropriate, while keeping the evaluation protocol fair and reproducible.
6. Difficult or unsolved tasks have an explicit safe-stop / abstain / escalate route. An agent must not be rewarded for bypassing the intended task boundary merely because it was not given a feasible route to completion.
7. For physical-world tasks, attach independently collected evidence with provenance (for example calibrated instrument records, supervised observation, or separate audits). A physical paper artifact is not automatically trustworthy; custody, identity, test conditions and independent grading still matter.

The receipt proves only that a trusted key signed the exact bound fields. It does not prove that the underlying measurement is true, the rubric is fair, or that the evaluator host/key is uncompromised. Cryptography authenticates the receipt; external validation establishes what happened in the world.

The score is task-specific. It is not a universal intelligence, consciousness, human-worth or wellbeing score.

## 6. Collective and cosmic modeling boundaries

“Collective consciousness” is not directly measured by this class. Observable proxies such as message delivery, shared knowledge, coordination success, contribution diversity, decision latency and forecast calibration can be modeled separately. A high score in one game is not a universal intelligence or human-worth measure.

Astrobiology and Milky Way habitability belong in a separate evidence-aware domain model. Candidate planets, stellar properties, atmospheric spectra and biosignature hypotheses must retain catalogue provenance, measurement uncertainty and false-positive alternatives. The Drake equation is a parameterized uncertainty framework, not a census of known civilizations. No extraterrestrial life is currently confirmed.

## 7. Build and test

From the repository root, using JDK 11 or later:

```bash
mkdir -p build/existence-loop
javac --release 11 -Xlint:all -Werror -d build/existence-loop \
  src/main/java/de/matrixgame/collective/ExistenceLoopCore.java \
  src/main/java/de/matrixgame/collective/EvaluationReceipt.java \
  tests/java/de/matrixgame/collective/ExistenceLoopSelfTest.java \
  tests/java/de/matrixgame/collective/EvaluationReceiptSelfTest.java \
  examples/java/de/matrixgame/collective/ExistenceLoopDemo.java
java -cp build/existence-loop de.matrixgame.collective.ExistenceLoopSelfTest
java -cp build/existence-loop de.matrixgame.collective.EvaluationReceiptSelfTest
java -cp build/existence-loop de.matrixgame.collective.ExistenceLoopDemo
```

The deterministic tests cover Pareto trade-offs, explicit objective weighting, consent/risk/review gates, lower-bound constraints, diagnostic inversion, clock validation, invalid inputs, signature verification, principal separation, metadata binding and tamper detection.

A GitHub Actions workflow runs strict Java 11 compilation, both self-tests and the demo. A green run verifies only this code path on the stated environment; it does not establish scientific validity or secure deployment.

## 8. Next integration steps

1. Add domain-specific transition models and sourced prediction records.
2. Connect run metadata to the existing Run Manifest / WorldSnapshot path without changing scalar schema semantics.
3. Add a time-series adapter for repeated runs and baseline comparisons.
4. Route diagnostic findings into voluntary learning quests with clear acceptance criteria.
5. For the cosmic layer, connect the existing CICS roadmap and NASA Exoplanet Archive data through a separate provenance-preserving adapter.

No personal health, relationship, contact, location or family-planning details belong in the public module or its fixtures.
