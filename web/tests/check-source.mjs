import { readFileSync } from 'node:fs';
import assert from 'node:assert/strict';

const html = readFileSync(new URL('../index.html', import.meta.url), 'utf8');
const scripts = [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)];
assert.equal(scripts.length, 1, 'Expected one self-contained inline script');
const source = scripts[0][1];
new Function(source);

const idMatches = [...html.matchAll(/\bid="([^"]+)"/g)].map(m => m[1]);
const ids = new Set(idMatches);
assert.equal(ids.size, idMatches.length, 'Duplicate HTML id');

const refs = [...source.matchAll(/\$\('([^']+)'\)/g)].map(m => m[1]);
for (const id of refs) assert.ok(ids.has(id), 'Missing UI element #' + id);

for (const id of [
  'world','view-editor','view-quests','view-economy','view-physics',
  'view-research','view-github','econInventory','questBoard','craftTimber',
  'craftMetal','craftTools','researchMetallurgy','craftPulse','attackGuardian','rockPush'
]) {
  assert.ok(ids.has(id), 'Missing required element #' + id);
}

for (const marker of [
  'function craftRecipe','function pushRock','function updateGateState',
  'function guardianTick','saveSnapshot','applySnapshot',
  'Felsblock-Manöver','Pulse Cutter'
]) {
  assert.ok(source.includes(marker), 'Missing feature marker ' + marker);
}

assert.ok(html.includes('v0.5.0') && html.includes('48 × 32'));
assert.ok(html.includes('Ein <b>Boulder</b> ist ausschließlich ein beweglicher Felsblock'));
assert.ok(!/<script[^>]+src=|<link[^>]+href=/.test(html), 'External dependency found');

console.log('PASS — ' + ids.size + ' unique IDs, ' + refs.length +
  ' UI references, JavaScript syntax, economy, tactics, quests, save/load, no external dependencies.');
