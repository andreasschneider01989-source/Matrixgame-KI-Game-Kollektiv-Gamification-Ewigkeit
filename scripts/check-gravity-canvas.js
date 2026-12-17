"use strict";

const fs = require("node:fs");
const os = require("node:os");
const path = require("node:path");
const { spawnSync } = require("node:child_process");

const root = path.join(__dirname, "..");
const htmlPath = path.join(root, "web", "index.html");
const snapshotPaths = [
  path.join(root, "web", "data", "gravity-demo.json"),
  path.join(root, "web", "data", "kepler-ellipse.json")
];
const html = fs.readFileSync(htmlPath, "utf8");
const blocks = [...html.matchAll(/<script\b[^>]*>([\s\S]*?)<\/script\s*>/gi)];

if (blocks.length === 0) throw new Error("No inline JavaScript found in web/index.html");
if (!html.includes('id="gravityScenario"')
    || !html.includes('value="kepler-ellipse.json"')
    || !html.includes('fetch("./data/" + encodeURIComponent(filename))')) {
  throw new Error("Gravity Canvas is missing the selectable snapshot loader");
}

const tempFiles = [];

try {
  blocks.forEach((match, index) => {
    const source = match[1];
    if (!source.trim()) return;
    const temp = path.join(os.tmpdir(), "matrixgame-canvas-" + process.pid + "-" + index + ".js");
    fs.writeFileSync(temp, source, "utf8");
    tempFiles.push(temp);
    const checked = spawnSync(process.execPath, ["--check", temp], { encoding: "utf8" });
    if (checked.status !== 0) {
      process.stderr.write(checked.stderr || checked.stdout || "JavaScript syntax check failed\n");
      process.exitCode = 1;
    }
  });

  if (process.exitCode) throw new Error("Canvas JavaScript syntax validation failed");

  const snapshots = snapshotPaths.map(file => {
    const snapshot = JSON.parse(fs.readFileSync(file, "utf8"));
    if (snapshot.schemaVersion !== "matrixgame.world-snapshot.v1"
        || snapshot.epistemicStatus !== "MODEL"
        || !Array.isArray(snapshot.frames)
        || snapshot.frames.length < 2) {
      throw new Error(path.basename(file) + " has an invalid schema or provenance");
    }
    for (let i = 0; i < snapshot.frames.length; i++) {
      const frame = snapshot.frames[i];
      if (!Number.isFinite(frame.time) || !Array.isArray(frame.bodies) || frame.bodies.length < 2) {
        throw new Error("Invalid frame " + i + " in " + path.basename(file));
      }
      if (i > 0 && !(frame.time > snapshot.frames[i - 1].time)) {
        throw new Error("Frame times must increase strictly in " + path.basename(file));
      }
      frame.bodies.forEach(body => {
        if (!body.id || !Number.isFinite(body.mass) || body.mass <= 0
            || !Array.isArray(body.position) || body.position.length !== 3
            || !Array.isArray(body.velocity) || body.velocity.length !== 3
            || !body.position.every(Number.isFinite) || !body.velocity.every(Number.isFinite)) {
          throw new Error("Invalid body in frame " + i + " of " + path.basename(file));
        }
      });
    }
    return snapshot;
  });

  if (!snapshots[0].runId.includes("circular")) {
    throw new Error("Circular fixture runId does not identify its scenario");
  }
  if (!snapshots[1].runId.includes("ellipse")) {
    throw new Error("Elliptic fixture runId does not identify its scenario");
  }

  process.stdout.write("Gravity Canvas syntax + WorldSnapshot checks passed: "
    + snapshots.map((s, i) => path.basename(snapshotPaths[i]) + "=" + s.frames.length + " frames").join(", ")
    + ".\n");
} finally {
  tempFiles.forEach(file => { try { fs.unlinkSync(file); } catch (_) { /* best-effort cleanup */ } });
}
