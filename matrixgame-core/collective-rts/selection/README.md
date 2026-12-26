# Collective RTS Selection Core

**Module version:** 0.5.0  
**Related implementation:** Matrixgame Collective RTS Lab v0.5  
**Tracking:** [Issue #310](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/310)

## Interaction contract

- In RTS mode, dragging from open ground or a friendly object starts a selection rectangle.
- Rectangle selection includes living friendly units whose centers fall inside the rectangle.
- Ctrl, Meta, or Shift adds the rectangle's units to the existing selection.
- Double-clicking a friendly unit within 420 ms and 26 CSS pixels of the prior click selects all living friendly units of the same exact role. The current small map is fully visible, so the selection spans the whole map.
- Starting a drag on an enemy keeps the manual-fire/aim gesture intact unless an additive-selection modifier is held.
- Empty-ground dragging in Micro mode remains available for manual aiming. Right-click RTS orders are unchanged.

## Reusable helpers

selection-core.mjs provides pure functions for rectangle normalization, friendly-unit filtering, role selection, additive Set merging, double-click recognition, marquee-origin policy, and active-pilot selection. The functions accept plain data records and have no Canvas or DOM dependency.

The standalone HTML v0.5 build keeps its event adapter inline so it remains a single file that can be launched locally. Its interaction rules mirror this module; the module is the portable extraction point for future Canvas/DOM/JavaFX adapters.

## Verification

Run the module tests with:

    node --test matrixgame-core/collective-rts/selection/selection-core.test.mjs

The module test suite contains 7 tests. The standalone v0.5 event adapter additionally passed 9/9 custom Node VM interaction checks: marquee from empty RTS ground, additive rectangle selection, Builder and Guard double-click selection, single-click timeout behavior, Micro-mode fire gesture, enemy-aim drag, faction-safe type selection, and version consistency.

A full visual desktop-browser test was not performed in this environment.

## Next UI refinement

Production/build controls should be generated from the selected object's capabilities instead of showing every action everywhere. Proposed policy: HQ/Depot expose Collector and Builder production; Barracks expose Guard/Ranger/Scout; Lab exposes Engineer; Builder/Engineer selections expose eligible building actions. Keep the action validator authoritative so hidden buttons are not the only permission check.
