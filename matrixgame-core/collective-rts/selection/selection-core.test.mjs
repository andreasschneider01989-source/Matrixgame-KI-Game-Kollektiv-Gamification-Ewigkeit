import test from 'node:test';
import assert from 'node:assert/strict';
import {
  normalizeSelectionRect,
  unitsInsideSelectionRect,
  unitsByRole,
  mergeUnitSelection,
  isSameUnitDoubleClick,
  canStartSelectionMarquee,
  chooseSelectionPilot,
} from './selection-core.mjs';

const sample = [
  { id: 1, faction: 'blue', role: 'Guard', x: 10, y: 20, alive: true },
  { id: 2, faction: 'blue', role: 'Builder', x: 40, y: 45, alive: true },
  { id: 3, faction: 'red', role: 'Guard', x: 12, y: 21, alive: true },
  { id: 4, faction: 'blue', role: 'Guard', x: 12, y: 22, alive: false },
  { id: 5, faction: 'blue', role: 'Guard', x: 90, y: 90, alive: true },
];

test('normalizes rectangles regardless of drag direction', () => {
  assert.deepEqual(normalizeSelectionRect({ x: 50, y: 60 }, { x: 10, y: 20 }), {
    left: 10, top: 20, right: 50, bottom: 60,
  });
});

test('rectangle selection includes only living friendly units inside bounds', () => {
  assert.deepEqual(unitsInsideSelectionRect(sample, { x: 8, y: 18 }, { x: 45, y: 48 }).map((u) => u.id), [1, 2]);
});

test('type selection includes every living friendly unit of the exact role', () => {
  assert.deepEqual(unitsByRole(sample, 'Guard').map((u) => u.id), [1, 5]);
});

test('additive selection merges IDs without duplicates', () => {
  assert.deepEqual([...mergeUnitSelection(new Set([1, 2]), [{ id: 2 }, { id: 3 }], { additive: true })], [1, 2, 3]);
  assert.deepEqual([...mergeUnitSelection(new Set([1, 2]), [{ id: 3 }])], [3]);
});

test('double-click requires same unit, role, timing, and screen proximity', () => {
  const previous = { id: 7, role: 'Guard', x: 100, y: 100, time: 1000 };
  assert.equal(isSameUnitDoubleClick(previous, { id: 7, role: 'Guard', x: 118, y: 110 }, 1300), true);
  assert.equal(isSameUnitDoubleClick(previous, { id: 8, role: 'Guard', x: 100, y: 100 }, 1300), false);
  assert.equal(isSameUnitDoubleClick(previous, { id: 7, role: 'Builder', x: 100, y: 100 }, 1300), false);
  assert.equal(isSameUnitDoubleClick(previous, { id: 7, role: 'Guard', x: 140, y: 100 }, 1300), false);
  assert.equal(isSameUnitDoubleClick(previous, { id: 7, role: 'Guard', x: 100, y: 100 }, 1500), false);
});

test('marquee policy distinguishes RTS ground, enemy targets, and Micro mode', () => {
  assert.equal(canStartSelectionMarquee({ mode: 'rts', hitObject: null }), true);
  assert.equal(canStartSelectionMarquee({ mode: 'rts', hitObject: { faction: 'blue' } }), true);
  assert.equal(canStartSelectionMarquee({ mode: 'rts', hitObject: { faction: 'red' } }), false);
  assert.equal(canStartSelectionMarquee({ mode: 'rts', hitObject: { faction: 'red' }, ctrlKey: true }), true);
  assert.equal(canStartSelectionMarquee({ mode: 'micro', hitObject: null }), false);
});

test('pilot selection prefers combat units but falls back to first unit', () => {
  assert.equal(chooseSelectionPilot(sample.slice(0, 2), (u) => u.role === 'Guard').id, 1);
  assert.equal(chooseSelectionPilot(sample.slice(1, 2), () => false).id, 2);
  assert.equal(chooseSelectionPilot([], () => true), null);
});
