import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { spawn } from 'node:child_process';

const moduleRoot = resolve(fileURLToPath(new URL('../', import.meta.url)));
const resources = new Map([
  ['/round-collision-viewer/', {
    file: resolve(moduleRoot, 'examples/round-collision-viewer/index.html'),
    type: 'text/html; charset=utf-8'
  }],
  ['/round-collision-demo.json', {
    file: resolve(moduleRoot, 'examples/round-collision-demo.json'),
    type: 'application/json; charset=utf-8'
  }]
]);

function openBrowser(url) {
  if (process.env.MATRIXGAME_VIEWER_NO_OPEN === '1') return;

  let command;
  let args;
  if (process.platform === 'win32') {
    command = 'cmd.exe';
    args = ['/d', '/s', '/c', `start "" "${url}"`];
  } else if (process.platform === 'darwin') {
    command = 'open';
    args = [url];
  } else {
    command = 'xdg-open';
    args = [url];
  }

  const child = spawn(command, args, { detached: true, stdio: 'ignore' });
  child.on('error', error => {
    process.stderr.write(`Browser konnte nicht automatisch geöffnet werden: ${error.message}\n`);
    process.stderr.write(`Öffne diese Adresse manuell: ${url}\n`);
  });
  child.unref();
}

const server = createServer(async (request, response) => {
  if (request.method !== 'GET' && request.method !== 'HEAD') {
    response.writeHead(405, { Allow: 'GET, HEAD', 'Content-Length': '0' });
    response.end();
    return;
  }

  const pathname = new URL(request.url ?? '/', 'http://127.0.0.1').pathname;
  if (pathname === '/') {
    response.writeHead(302, { Location: '/round-collision-viewer/', 'Cache-Control': 'no-store' });
    response.end();
    return;
  }

  const resource = resources.get(pathname);
  if (!resource) {
    response.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store' });
    response.end('Not found');
    return;
  }

  try {
    const body = await readFile(resource.file);
    response.writeHead(200, {
      'Content-Type': resource.type,
      'Content-Length': body.length,
      'Cache-Control': 'no-store',
      'X-Content-Type-Options': 'nosniff',
      'Content-Security-Policy': "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'"
    });
    response.end(request.method === 'HEAD' ? undefined : body);
  } catch (error) {
    response.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store' });
    response.end(`Viewer-Datei konnte nicht gelesen werden: ${error.message}`);
  }
});

server.on('error', error => {
  process.stderr.write(`Lokaler Viewer-Server konnte nicht starten: ${error.message}\n`);
  process.exitCode = 1;
});

server.listen(0, '127.0.0.1', () => {
  const address = server.address();
  if (!address || typeof address === 'string') {
    process.stderr.write('Kein gültiger lokaler Server-Port verfügbar.\n');
    server.close();
    process.exitCode = 1;
    return;
  }

  const url = `http://127.0.0.1:${address.port}/round-collision-viewer/`;
  process.stdout.write('Matrixgame Round Collision Viewer läuft lokal.\n');
  process.stdout.write(`Adresse: ${url}\n`);
  process.stdout.write('Nur lokale, schreibgeschützte Demo-Dateien werden ausgeliefert.\n');
  process.stdout.write('Zum Beenden dieses Fenster mit Strg+C schließen.\n');
  openBrowser(url);
});
