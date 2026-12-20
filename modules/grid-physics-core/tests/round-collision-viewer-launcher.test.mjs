import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { setTimeout as delay } from 'node:timers/promises';
import { fileURLToPath } from 'node:url';
import { dirname, resolve } from 'node:path';

const here = dirname(fileURLToPath(import.meta.url));
const moduleRoot = resolve(here, '..');
const launcher = resolve(moduleRoot, 'scripts/start-round-collision-viewer.mjs');
const child = spawn(process.execPath, [launcher], {
  cwd: moduleRoot,
  env: { ...process.env, MATRIXGAME_VIEWER_NO_OPEN: '1' },
  stdio: ['ignore', 'pipe', 'pipe']
});

let stdout = '';
let stderr = '';
child.stdout.setEncoding('utf8');
child.stderr.setEncoding('utf8');
child.stdout.on('data', chunk => { stdout += chunk; });
child.stderr.on('data', chunk => { stderr += chunk; });

async function waitForUrl() {
  for (let attempt = 0; attempt < 50; attempt += 1) {
    const match = stdout.match(/Adresse: (http:\/\/127\.0\.0\.1:\d+\/round-collision-viewer\/)/);
    if (match) return match[1];
    if (child.exitCode !== null) throw new Error(`Launcher exited early. stdout=${stdout} stderr=${stderr}`);
    await delay(100);
  }
  throw new Error(`Launcher did not announce a URL. stdout=${stdout} stderr=${stderr}`);
}

try {
  const viewerUrl = await waitForUrl();
  const htmlResponse = await fetch(viewerUrl);
  assert.equal(htmlResponse.status, 200);
  const html = await htmlResponse.text();
  assert.match(html, /fetch\("\.\.\/round-collision-demo\.json"\)/);

  const snapshotUrl = new URL('../round-collision-demo.json', viewerUrl);
  const snapshotResponse = await fetch(snapshotUrl);
  assert.equal(snapshotResponse.status, 200);
  const snapshot = await snapshotResponse.json();
  assert.equal(snapshot.schemaVersion, 'matrixgame.round-collision-demo.v0.2');
  assert.equal(snapshot.scenarios.length, 2);

  const missingResponse = await fetch(new URL('not-allowed', viewerUrl));
  assert.equal(missingResponse.status, 404);

  const writeResponse = await fetch(viewerUrl, { method: 'POST' });
  assert.equal(writeResponse.status, 405);

  process.stdout.write('Viewer launcher tests passed: HTML, JSON, 404 allowlist and read-only method guard.\n');
} finally {
  child.kill('SIGTERM');
}
