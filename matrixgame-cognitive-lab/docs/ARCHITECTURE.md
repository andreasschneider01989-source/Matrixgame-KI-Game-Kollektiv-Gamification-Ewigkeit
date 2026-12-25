# Cognitive Lab architecture v0.1

## Common task contract (planned)
\`\`\`
TaskDefinition: id, version, instructions, input schema, constraints, evidence context
Solver: propose candidate -> validate partial state -> revise / backtrack
Evaluation: correctness, constraint violations, explanation, elapsed time
Session: task version + seed + attempts + hints + score + timestamps
Experiment: prediction + assumptions + observed output + residual + verdict
\`\`\`
The first prototype implements the domain algorithms and an experiment record. A generic task registry and plugin API remain future work.

## Constraint-solving pattern
1. Define variables and domains.
2. Define constraints that can evaluate partial and complete assignments.
3. Propagate forced values.
4. Select the most constrained unresolved variable (MRV).
5. Branch and backtrack on contradiction.
6. Independently validate the final assignment against every constraint.

Sudoku is a finite-domain CSP. Linear systems use algebraic structure (rank and row reduction), not brute-force enumeration. Boolean equivalence uses finite truth-table enumeration. These domains share the idea of constraints but should not be forced into one inefficient algorithm.

## I/O and scientific feedback
\`\`\`
INPUT + CONTEXT + ASSUMPTIONS
            |
            v
       OPERATION / MODEL
            |
            v
      PREDICTED OUTPUT
            |
     compare with observation
            |
            v
 residual + uncertainty + verdict
            |
            v
 revise model / run control / repeat
\`\`\`
A small residual does not prove a model true. Tolerance, measurement uncertainty, model scope, controls and reproducibility matter. Agreement between two derivations is not independent confirmation if they share assumptions or sources.

## Multi-scale adapters
| Scale | Example state | Validation |
|---|---|---|
| Atomic | charge, mass, energy levels | physical consistency and reference data |
| Molecular | structure, concentration, binding state | defined conditions and validated parameters |
| Protein / biochemical | concentration, reaction rate, affinity | kinetic assumptions and experimental datasets |
| Cellular | cell state, signals, resources | perturbation, replication and system boundaries |
| Neural | activity, connectivity, time scales | valid neural measurements and declared abstraction |
| Immune | cell populations, cytokine/signalling state | population/time context and validated mechanisms |
| Organism / ageing | longitudinal traits, damage/repair proxies | longitudinal data, confounders and uncertainty |
| Decision / collective | options, utilities, beliefs, actions | behavioral/experimental outcomes and alternatives |

The layers are related, but no universal conversion factor is assumed. The software interface is reusable; the science remains domain-specific.

## Goal planning (future)
Represent a goal as a dependency graph. Each milestone records prerequisites, person-hours, calendar time, resources, costs, risks, estimated probability range, evidence basis and review date. The critical path estimates earliest completion. Total success probability must account for conditional dependencies; simple multiplication requires an explicit independence assumption. Re-estimate after observed outcomes.

## Quality gates
- Unit tests and edge cases for every solver.
- Independent final constraint validation.
- Negative controls and contradictory examples.
- Deterministic runs or recorded random seeds.
- Append-only, privacy-safe JSONL experiment events.
- Explicit distinction between implemented, tested, model-supported, empirically validated and speculative.
