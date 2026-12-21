# Matrixgame Combined-Arms Learning Quests

Date: 2026-12-21  
Status: executable reference progression; UI/runtime adapter not yet connected.

## Mission sequence

| Mission | Objective | Evidence metric | Threshold | XP |
|---|---|---|---:|---:|
| Die Front verstehen | Inspect an enemy tower and its range | Tower-line inspections | 1 | 10 |
| Nachschub sichern | Deliver resources to a depot | Delivered mass | 40 ME | 20 |
| Einen Brückenkopf bauen | Build a forward outpost | Outposts built | 1 | 30 |
| Die Bauarbeiter abschirmen | Protect builders with a soldier screen | Screened ticks | 80 | 35 |
| Belagerung erforschen | Reach siege research level 1 | Siege research level | 1 | 50 |
| Die Turmlinie durchbrechen | Destroy an enemy tower | Enemy towers destroyed | 1 | 100 |
| Abwehrsystem testen | Intercept a hostile projectile | Projectiles intercepted | 1 | 80 |

Total available reward: 325 XP. The first six missions form the main line. The final interception mission branches from siege research, so a player can test defense technology before or after destroying the tower line.

## Implementation

CombatQuestCore provides an immutable quest definition list and a Progress state tracker. It supports cumulative event metrics, monotonic state metrics, prerequisite unlocking, idempotent completion, a single next-objective hint, and a simple XP/level progression.

Progress metrics are deliberately explicit. Event counts such as delivered mass and screened ticks use addMetric; state values such as the highest research tier use setMetricAtLeast. A quest completes only when both its prerequisites and its measured threshold are satisfied.

## Runtime event mapping still required

- TOWER_LINE_INSPECTIONS: record when the player opens a tower's Inspector.
- RESOURCE_MASS_DELIVERED: increment from the existing depositCargo transfer.
- FRONTIER_OUTPOSTS_BUILT: record a completed defensive structure at a validated forward position.
- SCREENED_TICKS: count ticks where assigned soldiers protect builders at the front.
- SIEGE_RESEARCH_LEVEL: update when a research/processing building advances the technology tier.
- ENEMY_TOWERS_DESTROYED: record once when a hostile tower is destroyed.
- PROJECTILES_INTERCEPTED: record once on an explicit projectile terminal state INTERCEPTED.

These event mappings must be added by the future 0.4.5 adapter. The reference tracker does not fabricate progress from inferred intent.

## Player-facing interface

The Inspector can show: current mission title, measurable objective, progress/threshold, prerequisite status, XP reward and the hint returned by currentHint(). Completion events should identify which measured condition was satisfied. Keep manual player orders available; quests teach mechanics and do not silently take control away.

## Limits

XP and levels are game feedback only, not a measure of human value. All thresholds are gameplay tuning parameters, not scientific constants. The model stores no personal data and has no real-world action interface.
