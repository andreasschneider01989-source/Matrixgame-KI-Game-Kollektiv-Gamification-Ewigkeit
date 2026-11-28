# MACHX SECOND EARTH — QUEST 008.1: GROUNDED STACK CONTACT FIX

**Status:** implementation patch on top of Quest 008; pending CI validation and review.

## Defect reproduced

The original step order resolved ground contacts and then vertical box contacts. The box positional correction could push a lower, ground-supported crate below the ground plane. The pair impulse could also leave the lower crate with downward velocity. The original five Quest 008 tests did not cover this coupled invariant.

## Change

- A body resting on the ground is treated as an immovable support on the vertical contact axis.
- The vertical box solver transfers positional correction and collision impulse to the other body.
- Ground contacts are resolved again after box contacts as a final non-penetration safeguard.
- A regression test runs the existing two-crate reference experiment for 240 fixed steps and checks ground clearance, stable support height, and zero vertical drift for both crates.

## Acceptance checks

- Lower crate bottom is not below the ground plane beyond numerical tolerance.
- Lower crate remains at its support height and has no downward velocity.
- Upper crate remains separated from the lower crate and settles without vertical drift.
- Existing Quest 008, Quest 006/007 and valley pilot tests remain green.

## Scope limits

This is still a small deterministic vertical-contact reference model, not a general-purpose physics engine. It does not resolve lateral contacts, rotation, friction, slopes, continuous collision detection, or general 3D contact manifolds. When both overlapping bodies are ground-constrained, the simplified vertical solver skips that contact rather than pretending to solve a lateral collision.

## Reproducibility

Fixed-step SI model, deterministic body ordering, no random input. The reference experiment uses fixed initial conditions.
