# Matrixgame — Cross-disciplinary model architecture

**Version:** 0.2.0  
**Date:** 5 December 2026  
**Status:** Architecture plus dependency-free Python MVP and reproducible stochastic design

## 1. The development chain

~~~text
LANGUAGE + LOGIC + MATHEMATICS
              |
              v
           PHYSICS
              |
              v
   CHEMISTRY / BIOCHEMISTRY
              |
              v
      BIOLOGY + EVOLUTION
              |
              v
 NEUROSCIENCE + COGNITION + PSYCHOLOGY
              |
              v
 COLLECTIVE DECISIONS + GAME DESIGN
              |
              v
MEASUREMENT -> STOCHASTIC EXPERIMENT -> REVIEW -> REVISION
              |
              v
DIGITAL TWIN -> SAFETY REVIEW -> HUMAN-APPROVED MATERIAL ACTION
~~~

This is a didactic dependency map, not a claim that science is strictly one-way or reducible to one foundational equation. Feedback, emergence, environment and cross-level explanations remain possible.

## 2. Layer contracts and implementation status

| Layer | Contribution | Python MVP | Status |
|---|---|---|---|
| Language, logic, provenance | Concepts, claims, assumptions, sources and evidence labels | ModelClaim, ParameterBinding, EvidenceStatus | Data structures; no NLP compiler |
| Mathematics | Equations, probability, optimization and dimensions | Shannon entropy, softmax, SI dimensional algebra | Implemented; unit tests |
| Stochastic design | Seeded Monte Carlo, quantiles, standard error and Latin-hypercube parameter design | matrixgame_science.stochastic | Implemented; unit tests |
| Physics | Motion, force, energy and spatial relations | Newtonian point-source acceleration, kinetic energy, kinematics | Implemented; unit tests |
| Spatial topology | Explicit local adjacency on finite 3D grids | orthogonal_neighbors_3d; orthogonal_direction_count | Implemented; unit tests |
| Chemistry / biochemistry | Concentration and enzyme kinetics | Michaelis–Menten rate | Implemented; unit tests |
| Biology / evolution | Population shares and differential reproduction | Discrete replicator step | Implemented; unit tests |
| Neuroscience / cognition | Simplified signal-processing abstraction | Sigmoid artificial neuron | Implemented; unit tests |
| Psychology / decisions | Utility, context and modeled choice | Softmax choice with explicit context shifts | Implemented; unit tests |
| Collective game | Multi-objective comparison | Pareto frontier | Implemented; unit tests |

## 3. Selected formula translations

- Relative position: r = position_target - position_origin.
- Newtonian point-source acceleration: a = G*M*(r_source-r_target)/|r_source-r_target|^3.
- Kinetic energy: E_k = 1/2*m*v^2.
- Constant acceleration: x_next = x + v*dt + 1/2*a*dt^2; v_next = v + a*dt.
- Shannon entropy: H = -sum(p_i*log2(p_i)).
- Michaelis–Menten: v = Vmax*[S]/(Km+[S]).
- Discrete proportional-fitness update: x_i' = x_i*f_i/sum_j(x_j*f_j).
- Artificial neuron: y = sigmoid(w dot x + b).
- Softmax decision: P(a_i) = exp(u_i/T)/sum_j exp(u_j/T).
- Pareto dominance: one option is dominated if another is at least as good on all maximized objectives and strictly better on one.

## 4. Stochastic experiment contract

The new stochastic module exposes:
- monte_carlo(sampler, sample_count, seed) with an isolated random.Random generator.
- latin_hypercube(sample_count, bounds, seed) for stratified, reproducible input designs.
- summarize_samples(values) for sample mean, unbiased variance, standard error, extrema and interpolated quantiles.

Every experiment should record:
- model version and code commit;
- seed and sampling design;
- input distributions and their evidence status;
- sample count and output quantiles;
- assumptions, omissions and validity domain;
- source data and hashes where applicable;
- held-out comparison or empirical calibration before predictive claims.

A seed makes a run reproducible, not true. A scenario quantile range is not automatically an empirical confidence interval.

## 5. Spatial-neighbour convention

The historical 2*n direction formula is implemented as an axis-aligned grid convention. In three dimensions, an interior lattice point has at most six orthogonal neighbours. Boundary points have fewer. This is a deterministic graph-topology helper; it is not a definition of thermodynamic entropy, a claim about all physical interactions, or evidence that natural systems interact only along coordinate axes.

## 6. Cross-layer composition

Do not pass arbitrary numbers between domains. Every interface must define variable names, units, conversion rules, assumptions, validity range, evidence status and uncertainty.

For example, an enzyme model requires substrate concentration and Michaelis constant in the same concentration unit, plus a maximum reaction rate. A gravitational acceleration in m/s² is not a concentration. A biochemical bridge needs measured variables and a scientifically specified conversion.

## 6. Two-world bridge as a game model

The Anna / Old Worlds / New Worlds narrative is translated into a paired scenario experiment, not a factual model of consciousness or societies:
- one group contributes ecological and experiential knowledge;
- another contributes computing, formal methods and infrastructure;
- a bridge protocol models understandable teaching, trust-building, local adaptation and source transparency;
- a baseline is compared with the bridge across the same sampled input scenarios.

The demo outputs shared knowledge, cooperation and ecosystem-resilience scores. Their coefficients are illustrative GAME parameters. The result is useful for testing code paths and exploring assumptions, not for forecasting real communities or proving that the intervention works.

See [Two Worlds, Lumini Bridge and Stochastic Quests](TWO_WORLDS_LUMINI_BRIDGE_AND_STOCHASTIC_QUESTS.md).

## 7. Privacy and agency

Personal health, financial, family or other sensitive context remains outside public model inputs and repository logs. Quests are voluntary, reversible and optional. A model does not diagnose a person, determine their will, or authorize consequential real-world actions.

## 9. Roadmap

**0.1:** dependency-free package, evidence/provenance types, dimensions, selected physics/chemistry/biology/neuroscience/psychology/collective functions, tests and demo.

**0.2:** seeded Monte Carlo, quantiles, Latin-hypercube designs and paired two-world scenario demo.

**0.3:** run manifests, unit-aware model interfaces, formula registry and registered-function-only LUMINI adapter.

**Later:** sourced chemistry, systems biology, ecology and neuroscience models; comparison with measured datasets; sensitivity analysis; digital twins and carefully reviewed material prototypes.

**Success criterion:** another contributor can understand a variable, run the tests, reproduce the demo, distinguish evidence from hypothesis, and add a formula without breaking existing behavior.

*Ideas sammeln. Modelle bauen. Experimente testen. Erkenntnisse teilen. Gemeinsam verbessern.*
