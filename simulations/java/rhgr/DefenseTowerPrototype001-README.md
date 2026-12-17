# Defense Tower Prototype 001

This is an isolated rules prototype. It is intentionally not wired into the v0.12.0 GameWorld yet.

## Build and test (Java 17+)

From the repository root:

```powershell
javac -encoding UTF-8 -d out simulations/java/rhgr/DefenseTowerPrototype.java
java -Djava.awt.headless=true -cp out rhgr.DefenseTowerPrototype --self-test
```

## Current model
- Build cost: 12 resource units
- Maximum HP: 100
- Range: Manhattan distance 5
- Damage: 12 per shot
- Cooldown: 2 ticks
- Target selection: nearest valid enemy, then lexicographically smallest stable ID
- Friendly fire: disabled
- Dead targets and destroyed towers: ignored

These are GAME prototype parameters, not balanced final values.

## Verified behavior
The self-test covers build-cost threshold, no-target behavior, team filtering, range, damage, cooldown, lethal damage, destroyed tower behavior and deterministic tie-breaking.

## Integration boundary
The prototype mutates only its own Target objects. It does not mutate the main GameWorld, WorldSnapshot, renderer, or the archived baseline. Integration must later route effects through the canonical world tick/resolver and add regression tests there.

## Next steps
1. Run this self-test in the project build environment.
2. Review prototype parameters and semantics.
3. Inspect the main GameWorld construction and interaction resolution path.
4. Implement a small adapter into the main simulation on a separate branch.
5. Compare base survival with and without towers over fixed seeds.
