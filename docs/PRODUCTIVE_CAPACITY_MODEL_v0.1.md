# Productive Capacity Model v0.1

**Status:** additive deterministic prototype; CI validation pending  
**Related work:** Issue [#224 — Productive Capacity and Research Portfolio Optimizer](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/224)

## Purpose

Represent prosperity through real production capabilities and the delivery of useful output. Money may coordinate investment and allocation, but it does not directly create energy, materials, skilled labour, machine time, scientific knowledge or ecological capacity.

## Implemented in v0.1

The module matrixgame_science.productive_capacity defines immutable input and result records:

- ResourceAvailability: available energy (kWh), virgin and recycled materials (kg), skilled hours, machine hours and an explicit emissions budget (kg).
- ProductionRecipe: per-unit requirements and a declared recycled-material share.
- plan_production(...): calculates each resource-specific output limit and selects the tightest constraints.
- ProductionPlan: separates theoretical capacity, demand-limited production, delivered output, access shortfall, unmet production demand, consumed resources and remaining stocks.

For resource i, the resource-limited output is:

\[
q_i = \frac{R_i}{r_i}
\]

where R_i is the available stock and r_i the per-unit requirement. For virgin and recycled material the recipe's declared shares are applied separately. The capacity is:

\[
q_{capacity} = \min_i(q_i)
\]

and production is:

\[
q_{produced} = \min(q_{demand}, q_{capacity})
\]

The binding constraint list preserves ties, rather than hiding them behind one bottleneck label.

The access fraction is a scenario input applied after production:

\[
q_{delivered} = q_{produced} \cdot a,\quad 0 \leq a \leq 1
\]

This is an illustrative access parameter, not a measured inequality or fairness index.

## Example

A synthetic recipe requiring 10 kWh, 2 kg of material (25% recycled), 5 skilled hours, 2 machine hours and 1 kg of emissions budget per unit is applied to an explicitly supplied resource scenario. If 500 kWh and 250 skilled hours are available, energy and skilled labour each cap production at 50 units. The planner reports both simultaneous bottlenecks.

All figures in this example are synthetic scenario inputs, not real-world observations.

## Exclusions and limits

- No prices, currency, household income, market-clearing process or budget allocation is simulated.
- No live economic dataset is loaded.
- Emissions budget is only one explicit environmental constraint; it is not a complete ecological model of water, biodiversity, land use, toxicity or lifecycle impacts.
- Access fraction is a scenario assumption, not a validated social outcome.
- This is a one-period deterministic bottleneck calculator, not yet a dynamic stock-flow simulator or an optimizer of public research budgets.
- Passing tests verifies software behavior against its contract, not the empirical validity of selected coefficients or policy conclusions.

## Planned next increments

1. Add time-indexed stock flows, investment, depreciation, maintenance and recycling loops.
2. Add named research portfolios with separate objectives for fundamental science, applied engineering, education/psychology, infrastructure and ecological resilience.
3. Compare non-dominated alternatives with Pareto analysis and sensitivity ranges; do not impose one universal value weight.
4. Add sourced benchmark datasets and uncertainty/provenance through the existing evidence and material-catalog architecture.
5. Expose read-only scenario traces through the Forecast Ledger and Infinity Canvas after their contracts are integrated and reviewed.
