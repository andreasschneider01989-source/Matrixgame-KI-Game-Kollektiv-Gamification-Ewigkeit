# Matrixgame Late-Game Combat and Research Model

Date: 2026-12-21
Status: isolated reference module; not yet wired into MatrixgameInfinityCanvas2 0.4.5.

## Problem found in the 0.4.5 combat rules

The existing tower formulas are:

- range = 130 + 0.5 * structureMass
- damagePerTick = 0.035 * structureMass

A 36 ME tower therefore has 148 game-unit range and deals 1.26 HP per tick to every hostile unit in its radius. A base 18 ME soldier has 72 HP and only attacks a building inside 28 units, with base damage 0.9 HP per tick before research. The current movement update approaches a 1.6 speed asymptote under the simplified no-gravity calculation. In a discrete simulation of that movement rule, entering melee range from the edge of a 36 ME tower's range takes about 88 ticks. With 1.26 damage/tick and 0.05 healing/tick, the soldier's simple survival estimate is about 59.5 ticks. This excludes overlapping tower coverage and is therefore a conservative baseline for the defender.

The current towerPass is effectively unlimited area damage: no target cap, firing interval, projectile, line-of-sight, or per-shot energy/munitions model. The AI sends soldiers to enemy buildings but has no doctrine for screening, siege standoff, or advancing defensive structures. It also places towers near the home base using a Gaussian offset rather than deliberately moving a defensive line toward contested resources or enemy territory.

## Proposed tactical progression

1. **Hold and screen:** soldiers guard the front and protect builders/siege units. If tower coverage blocks the route and no siege technology exists, the AI researches instead of repeatedly ordering melee assaults.
2. **Forward territory:** builders establish outposts/tower positions along the home-to-enemy axis and around contested resource fields. Placement must remain constrained by available materials, construction time, and targetable construction-site HP.
3. **Siege research:** a specialist siege role uses finite-flight physical projectiles and stands outside the current tower range. Research increases muzzle speed and finite flight time, rather than granting arbitrary infinite range.
4. **Combined arms:** soldiers screen, siege units engage towers and production infrastructure, scouts provide information, and builders extend the protected front.
5. **Counterplay:** later anti-air / interceptor structures can intercept finite-flight missiles. A laser has a finite energy cost and finite intercept time; it does not create energy or delete projectile mass.

## Numeric model boundaries

- Distances are current Matrixgame world units; time is ticks; mass uses the game's mass units (ME); HP is game health. These are not SI-calibrated quantities.
- Projectile kinetic energy is calculated as 0.5 * m * v^2 in game energy units.
- Conversion from kinetic energy to HP damage is an explicit game-tuning coefficient, not a physical law.
- Launching a projectile transfers mass from ammunition stock to in-flight mass. Impact/interception moves it to debris. Salvage moves a bounded amount back into stock. The ledger enforces conservation.
- The current energyBudget is still a game budget, not full physical energy conservation. Projectile launch and laser interception must debit that budget in the runtime adapter.
- No real material properties, explosive yields, or empirical military performance are claimed.

## Reference APIs

BattleDoctrineCore provides:

- current-tower baseline calculation;
- approximate current movement-based melee approach time and survival estimate;
- explainable doctrine choice (DEFEND_HOME, HOLD_FRONT, RESEARCH_SIEGE, BUILD_SIEGE_FORCE, SIEGE_TOWERS, ADVANCE);
- forward-outpost geometry;
- five siege-research tiers with finite projectile flight time;
- projectile trajectory and kinetic-energy calculation;
- stock / in-flight / debris mass ledger;
- finite-energy laser-interception estimate.

## Required adapter changes in MatrixgameInfinityCanvas2

1. Add explicit tech levels and a material-processing / ammunition stock to TeamState.
2. Add a SIEGE or ARTILLERIST role, plus weapon cooldown and projectile list to World.
3. In teamThink, assess local tower coverage, force ratio and supply; call the doctrine selector; assign screening, siege, and builder tasks separately.
4. Change siege movement to hold a weapon standoff distance instead of moving to 24 units from a building.
5. Replace the tower's all-hostiles-per-tick area damage with a capped targeting/fire model. A first conservative increment is one target per tower and a finite firing interval; later add finite-speed projectiles and interceptors.
6. Place forward towers using contested resource/front geometry, with spacing and bounds checks.
7. On launch, debit ammunition mass and game energy. On impact/interception, transfer projectile mass to debris; allow salvage only through an explicit recovery action.
8. Add deterministic tests for front screening, tower approach feasibility, siege range, finite projectile flight, energy debit, and exact projectile mass partition.
9. Run headless seeds with two and six civilizations; report match duration, eliminations, tower density, unit losses, siege production, mass drift and energy-budget drift.

## Success criteria

- No repeated melee orders into a tower-covered corridor when no siege force exists.
- Under a stable economy, AI can research, produce siege units, construct forward defenses, and eventually overcome a static tower line.
- A defending AI can counter with soldiers and later interceptor technology.
- Every projectile has finite range, flight time and mass; all mass transitions are audited.
- Match outcomes remain seed-reproducible, and the test suite covers at least one successful late-game tower breakthrough and one successful defensive hold.
