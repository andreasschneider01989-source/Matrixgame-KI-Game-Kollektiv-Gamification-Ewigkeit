# Collective RTS Selection & Input Core

**Module version:** 0.7.0  
**Playable adapter:** `games/collective-rts/matrixgame_collective_rts_lab_v0_7.html`  
**Tracking:** [Issue #310](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/310)

## Input contract (v0.7)

- Left-click on a living friendly Unit selects it and makes it the active pilot.
- Left-click on an own building, including HQ, selects the building even if a combat pilot was active; the previous pilot is released.
- Clicking an enemy or open ground never selects an enemy and never clears the current selection.
- Escape is the explicit deselection key. It also stops pointer fire and cancels placement mode.
- With a manually controlled combat pilot active, ordinary left-click/drag on enemies or open ground is aim/fire input. It cannot start a marquee or replace the pilot.
- Shift/Ctrl/Meta + drag explicitly starts additive group selection while a combat pilot is active. Without a combat pilot, RTS drag selection works normally.
- Right-click remains the RTS command channel: move on ground, attack an enemy Unit/building, and harvest on a resource field.
- Direct WASD, primary fire, melee, or block input claims the pilot in Hybrid mode and clears the previous autonomous movement/work/attack route. The manual override persists after releasing the keys/mouse; a new RTS order, a pilot switch, or AI profile hands control back.
- Double-click on a friendly Unit selects all living friendly Units with that exact role.

Selection is resolved from the object captured at pointer-down, not the pointer-up location. Pointer-up coordinates update aim only; they cannot retroactively select something beneath the cursor.

## Reusable helpers

- `selection-core.mjs`: rectangle normalization, friendly-unit filtering, role selection, additive Set merging, double-click recognition, and active-pilot selection.
- `input-policy.mjs`: pointer intent, friendly selection, combat-fire eligibility, marquee arbitration, and manual-override lifecycle.
- The standalone HTML keeps an inline adapter so it remains one file that can be launched directly. The pure modules define portable policy contracts for Canvas, DOM, JavaFX, or another client.

## Verification

Run the pure module suites:

```sh
node --test matrixgame-core/collective-rts/selection/selection-core.test.mjs
node --test matrixgame-core/collective-rts/selection/input-policy.test.mjs
node games/collective-rts/tests/adapter-v0.7.cjs
```

The selection core has 7 tests; the v0.7 input policy suite has 8 tests. The standalone v0.7 adapter passed 16/16 custom Node VM interaction checks, including active-pilot aim drag, enemy-click fire, pointer release over a friendly Unit without retargeting, own-HQ selection while piloting, WASD takeover without resuming the stale route, explicit RTS-order handoff, Space melee, right-click attack-building orders, Escape, rectangle selection, additive rectangle selection, double-click type selection, and API/snapshot version coherence. JavaScript syntax validation passed.

A full visual desktop-browser test was not performed in this environment.

## Architecture direction

Keep the single-file HTML as the portable browser-playtest artifact, but treat the tested modules and typed contracts as the maintainable source layer. Next steps are to extract world rules, unit policies, combat, rendering, and contextual UI into ES modules; use JSON schemas and versioned `WorldSnapshot`, `ActionProposal`, and `ActionReceipt` contracts at the engine boundary; and build the single-file HTML from those sources. A Java rewrite is deferred until a module boundary has a clear language-neutral contract and shared conformance tests. Multiplayer should eventually place an authoritative world engine behind the same validated action pipeline; it is not implemented by this prototype.

## Next UI refinement

Production/build controls should be generated from the selected object's capabilities instead of showing every action everywhere. The action validator remains authoritative; hidden buttons are not a permission check.
