# Collective RTS Selection & Group Control Core

Module version: 0.8.0  
Playable builds: games/collective-rts/matrixgame_collective_rts_lab_v0_7.html and games/collective-rts/matrixgame_collective_rts_lab_v0_8.html  
Adapter test: games/collective-rts/tests/adapter-v0.8.cjs  
Tracking: Issue #310.

## Selection and pilot contract

- Left-click on a living friendly Unit selects it and makes it the active pilot.
- Left-click on a friendly building, including HQ, selects the building and releases the previous pilot.
- Enemy and open-ground clicks do not select enemies and do not clear selection; Escape is explicit deselection.
- An active combat pilot owns ordinary aim/fire pointer gestures. Shift/Ctrl/Meta + drag opts into additive marquee selection.
- Without an active combat pilot, RTS rectangle selection remains available. Double-click selects all living friendly Units of the same role.

## Group control contract (v0.8)

- A short left-click while a combat group is selected fires one coordinated volley from every selected, living, fire-capable unit that is off cooldown, in the current pointer direction.
- Holding left mouse continues firing each selected combat unit at its own weapon cooldown. Weapon cadence remains per-unit; the group does not bypass cooldowns.
- WASD translates every selected friendly Unit together. The group uses a shared movement speed based on its slowest selected Unit to reduce formation stretching.
- Right-click remains the RTS command channel and applies move, attack-Unit, attack-building, or resource-harvest orders to the selection.
- Group Space does not make every member waste a melee swing: only the active pilot performs the manual melee action.
- Right-click attack orders continue to trigger autonomous combat behavior, including the Guard's close-range melee.
- Manual movement/fire override clears stale autonomous orders for the controlled group and persists until a new RTS order, pilot switch, or AI profile.

## Melee animation

Manual Space attacks and autonomous melee attacks share the same visible swing state. The Canvas renderer draws a moving blade and curved trail while the swing timer is active. The WorldSnapshot exposes swingRemaining and swingDuration for replay and UI inspection.

## Reusable architecture

- selection-core.mjs: rectangle normalization, friendly-unit filtering, type selection, additive Set merging, double-click recognition, and pilot choice.
- input-policy.mjs: pointer-origin selection, combat-fire eligibility, marquee arbitration, and manual-override lifecycle.
- The standalone HTML keeps an inline adapter so it remains a portable one-file browser build. The checked VM adapter suite tests the actual HTML runtime. The small policy modules are renderer-independent contracts for later reuse by Canvas, DOM, JavaFX, or a multiplayer client.

## Verification

Run the following from the repository root:

    node --check games/collective-rts/tests/adapter-v0.8.cjs
    node games/collective-rts/tests/adapter-v0.8.cjs
    node --test matrixgame-core/collective-rts/selection/selection-core.test.mjs
    node --test matrixgame-core/collective-rts/selection/input-policy.test.mjs

The v0.8 standalone adapter has 17 passing checks, covering single-pilot continuity, fire-release over a friendly Unit, group volley on click, repeat group fire with per-unit cooldown, WASD group translation, manual-override state, right-click ground/Unit/building orders, single-pilot Space melee and swing state, Escape, rectangle selection, double-click type selection, and API/snapshot version coherence. JavaScript syntax validation passed.

A full visual desktop-browser test was not performed in this environment.

## Source and build strategy

Keep the HTML as the portable browser-playtest artifact. Continue separating renderer-independent selection and input rules into tested modules; next extract World, Unit, Combat, Production, UI, and Render modules behind versioned WorldSnapshot, ActionProposal, and ActionReceipt contracts. Build the distributable single HTML from those sources once a reproducible bundle pipeline exists. A full Java rewrite is deferred; Java/JavaFX should consume the same language-neutral contracts and conformance tests rather than duplicating game rules. Multiplayer would need an authoritative world engine and validated action pipeline; it is not implemented in this prototype.
