import test from 'node:test';
import assert from 'node:assert/strict';
import { resolveLeftClickSelection, shouldFireManualPrimary, canStartRtsMarquee } from './input-policy.mjs';

const guard = { id: 11, faction: 'blue', role: 'Guard', alive: true };
const enemy = { id: 91, faction: 'red', role: 'Guard', alive: true };
const builder = { id: 12, faction: 'blue', role: 'Builder', alive: true };
const hq = { id: 2, faction: 'blue', kind: 'HQ', hp: 500 };

test('friendly unit click can deliberately switch pilot while focus is locked', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: builder, keepPilotFocus: true, hadControlledUnit: true }),
    { type: 'select-unit', id: 12, role: 'Builder' });
});

test('enemy click preserves the current combat pilot', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: enemy, keepPilotFocus: true, hadControlledUnit: true }),
    { type: 'preserve-pilot' });
});

test('empty-ground aim preserves the current combat pilot', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: null, keepPilotFocus: true, hadControlledUnit: true }),
    { type: 'preserve-pilot' });
});

test('friendly building does not steal an active combat pilot', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: hq, keepPilotFocus: true, hadControlledUnit: true }),
    { type: 'preserve-pilot' });
});

test('friendly building remains selectable after focus is released', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: hq, keepPilotFocus: false, hadControlledUnit: false }),
    { type: 'select-building', id: 2, kind: 'HQ' });
});

test('enemy objects are never selected by left click', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: enemy }), { type: 'no-op' });
});

test('empty ground deselects only when no pilot is active', () => {
  assert.deepEqual(resolveLeftClickSelection({ originObject: null, hadControlledUnit: false }), { type: 'deselect' });
  assert.deepEqual(resolveLeftClickSelection({ originObject: null, hadControlledUnit: true }), { type: 'no-op' });
});

test('manual fire is enabled only for a valid manually-controlled combat pilot', () => {
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: enemy }), true);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: null }), true);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: builder }), false);
  assert.equal(shouldFireManualPrimary({ pilot: guard, originObject: enemy, additiveSelection: true }), false);
  assert.equal(shouldFireManualPrimary({ pilot: guard, controllerMode: 'ai', originObject: enemy }), false);
  assert.equal(shouldFireManualPrimary({ pilot: builder, originObject: enemy }), false);
});

test('RTS marquee starts on friendly/empty ground, not enemy targets', () => {
  assert.equal(canStartRtsMarquee({ mode: 'rts' }), true);
  assert.equal(canStartRtsMarquee({ mode: 'rts', originObject: builder }), true);
  assert.equal(canStartRtsMarquee({ mode: 'rts', originObject: enemy }), false);
  assert.equal(canStartRtsMarquee({ mode: 'rts', originObject: enemy, additiveSelection: true }), true);
  assert.equal(canStartRtsMarquee({ mode: 'micro' }), false);
});
