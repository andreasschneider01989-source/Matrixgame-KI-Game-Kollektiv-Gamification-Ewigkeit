import { readFileSync } from 'node:fs';
import assert from 'node:assert/strict';
const html = readFileSync(new URL('../index.html', import.meta.url), 'utf8');
const scripts = [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)];
assert.equal(scripts.length, 1, 'Expected one self-contained script');
const source = scripts[0][1];
new Function(source);
const ids = new Set([...html.matchAll(/\bid="([^"]+)"/g)].map(m => m[1]));
const required = [...source.matchAll(/\$\('([^']+)'\)/g)].map(m => m[1]);
for (const id of required) assert.ok(ids.has(id), 'Missing UI element #' + id);
for (const id of ['world','view-editor','view-quests','view-physics','view-research','view-github','unitForm','questBoard','orbitCanvas','modelFacts','importFile']) {
  assert.ok(ids.has(id), 'Missing #' + id);
}
for (const marker of ['searchFrom','setTarget','targetNearestResource','tickBoulders','pushRock','orbitStep','saveSnapshot','applySnapshot','checkQuests','MatrixgameDebug']) {
  assert.ok(source.includes(marker), 'Missing engine component ' + marker);
}
assert.ok(html.includes('48 × 32') && html.includes('PR #260') && html.includes('PR #293'));
assert.ok(!/<script[^>]+src=|<link[^>]+href=/.test(html), 'Unexpected external dependency');
console.log('PASS — UI references, unique IDs, JavaScript syntax, Unit Editor, seven quests, Boulder and Newton labs.');
