import test from 'node:test';
import assert from 'node:assert/strict';
import {
  resolveLeftClickSelection,
  shouldFireManualPrimary,
  canStartRtsMarquee,
  nextManualOverrideState,
} from './input-policy.mjs';

const guard = { id: 11, faction: 'blue', role: 'Guard', alive: true };
const enemy = { id: 91, faction: 'red', role: 'Guard', alive: true };
const builder = { id: 12, faction: 'blue', role: 'Builder', alive: true };
const hq = { id: 2, faction: 'blue', kind: 'HQ', hp: 500 };

test('friendly unit click selects or switches the pilot', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: builder }),
    { type: 'select-unit', id: 12, role: 'Builder' });
});

test('own HQ/buildings remain selectable with an active combat pilot', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: hq }),
    { type: 'select-building', id: 2, kind: 'HQ' });
});

test('enemy and ground clicks are no-ops, never deselection', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: enemy }), { type: 'no-op' });
  assert.deepEqual(resolveLeftClickSelection({ originObject: null }), { type: 'no-op' });
});

test('manual fire is enabled only for a valid manual combat pilot', () => {
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: enemy }), true);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: null }), true);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: builder }), false);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: enemy, additiveSelection: true }), false);
  assert.equal(shouldFireManualPrimary({ pilot: guard, controllerMode: 'ai', originObject: enemy }), false);
  assert.equal(shouldFireManualPrimary({ pilot: builder, originObject: enemy }), false);
});

test('active combat pilot reserves ordinary drag for aim/fire', () => {
  assert.equal(canStartRtsMarquee({ mode: 'rts', combatPilotActive: true }), false);
  assert.equal(canStartRtsMarquee({ mode: 'rts', combatPilotActive: true, originObject: enemy }), false);
  assert.equal(canStartRtsMarquee({ mode: 'rts', combatPilotActive: true, additiveSelection: true }), true);
});

test('RTS group selection remains available without a combat pilot', () => {
  assert.equal(canStartRtsMarquee({ mode: 'rts' }), true);
  assert.equal(canStartRtsMarquee({ mode: 'rts', originObject: builder }), true);
  assert.equal(canStartRtsMarquee({ mode: 'rts', originObject: enemy }), false);
  assert.equal(canStartRtsMarquee({ mode: 'micro' }), false);
});

test('manual override persists after input release', () => {
  assert.equal(nextManualOverrideState({ directInput: true }), true);
  assert.equal(nextManualOverrideState({ wasActive: true, directInput: false }), true);
});

test('manual override releases only on explicit handoff conditions', () => {
  assert.equal(nextManualOverrideState({ wasActive: true, explicitRtsOrder: true }), false);
  assert.equal(nextManualOverrideState({ wasActive: true, pilotSwitch: true }), false);
  assert.equal(nextManualOverrideState({ wasActive: true, controllerMode: 'ai' }), false);
  assert.equal(nextManualOverrideState({ wasActive: true, hasActivePilot: false }), false);
});
