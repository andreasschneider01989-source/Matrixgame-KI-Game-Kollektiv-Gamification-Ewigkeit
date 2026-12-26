# Collective RTS Selection & Input Core

**Module version:** 0.6.0  
**Related playable builds:** Matrixgame Collective RTS Lab v0.5 and v0.6  
**Tracking:** [Issue #310](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/310)

## Selection contract

- In RTS mode, dragging from open ground or a friendly object starts a selection rectangle.
- Rectangle selection includes living friendly units whose centers fall inside the rectangle.
- Ctrl, Meta, or Shift adds the rectangle's units to the existing selection.
- Double-clicking a friendly unit within 420 ms and 26 CSS pixels of the prior click selects all living friendly units of the same exact role.
- Enemy-origin drags remain manual aim/fire gestures. Empty-ground dragging in Micro mode remains available for manual aiming.
- Enemy units are never selectable by ordinary left-click. Hostile targets are engaged by manual fire or right-click attack orders.

## Combat focus lock

When a manually controlled combat pilot (Guard, Ranger, or Scout) is active:

- Left-click/hold on an enemy or open aim point controls aim and primary fire only.
- Clicking/dragging across other units does not change the selection.
- Clicking a different friendly Unit deliberately switches the pilot.
- Clicking a friendly building does not steal the active combat pilot.
- **Escape** stops active pointer fire, cancels an active build placement, or (when no build placement is active) clears selection and pilot focus.

A click is resolved using the object captured at pointer-down. The pointer-up position remains the current aim/movement position and cannot retroactively select an object underneath the cursor. This avoids accidental selection changes when a player holds the left button to aim/fire and releases over another unit.

## Reusable helpers

- `selection-core.mjs`: rectangle normalization, friendly-unit filtering, role selection, additive Set merging, double-click recognition, marquee-origin policy, and active-pilot selection.
- `input-policy.mjs`: pointer-down-origin selection resolution, pilot-focus preservation, manual-fire eligibility, and marquee policy.

The modules accept plain data records and have no Canvas or DOM dependency. The standalone HTML keeps its event adapter inline so it remains a single file that can be launched locally; the portable modules define reusable policy contracts for Canvas, DOM, or JavaFX adapters.

## Verification

Run the pure module suites with:

    node --test matrixgame-core/collective-rts/selection/selection-core.test.mjs
    node --test matrixgame-core/collective-rts/selection/input-policy.test.mjs

The selection core has 7 tests; the input policy has 9 tests. The standalone v0.6 event adapter passed 12/12 custom Node VM checks, covering hostile-click focus preservation, releasing an aim gesture over a friendly unit, friendly-unit pilot switching, friendly-building focus preservation, Escape behavior, rectangle/additive selection, double-click selection, enemy left-click rejection, Micro aiming, and API version consistency.

A full visual desktop-browser test was not performed in this environment.

## Next UI refinement

Production/build controls should be generated from the selected object's capabilities instead of showing every action everywhere. The action validator remains authoritative; hidden buttons are not a permission check.
