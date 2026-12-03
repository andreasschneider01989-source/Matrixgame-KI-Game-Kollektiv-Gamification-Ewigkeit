import test from "node:test";
import assert from "node:assert/strict";
import { checkModuleCompatibility, findUnapprovedCapabilities, validateModuleManifest } from "../src/module-contract.js";

const manifest = {
  schemaVersion: "matrixgame.module-manifest.v1",
  module: {
    id: "org.matrixgame.visualization.axis-mapping",
    name: "Axis Mapping",
    version: "0.1.0",
    description: "Read-only projection of numeric WorldSnapshot variables."
  },
  compatibility: {
    coreApi: "^0.1.0",
    schemas: ["matrixgame.world-snapshot.v1", "matrixgame.axis-projection.v1"]
  },
  entrypoint: {
    kind: "esm",
    path: "./src/axis-mapping.js",
    exports: ["discoverNumericVariables", "projectSnapshotVariables"]
  },
  capabilities: ["snapshot.read", "view.project"],
  inputs: [{ id: "world-snapshot", schema: "matrixgame.world-snapshot.v1", access: "read-only" }],
  outputs: [{ id: "axis-projection", schema: "matrixgame.axis-projection.v1" }],
  determinism: { reproducible: true, seeded: true, notes: "Pure deterministic projection; no random source." },
  permissions: { network: false, filesystem: false, canonicalStateWrite: false, dynamicCode: false },
  validation: { testCommand: "node --test apps/infinity-canvas-mvp/tests/*.test.js", tested: false },
  dependencies: [],
  license: "UNSPECIFIED"
};

test("accepts a complete declarative module manifest", () => {
  const result = validateModuleManifest(manifest);
  assert.equal(result.valid, true);
  assert.deepEqual(result.errors, []);
  assert.ok(result.warnings.some(warning => warning.includes("License is unspecified")));
  assert.ok(result.warnings.some(warning => warning.includes("tests have not yet been executed")));
});

test("rejects missing metadata, invalid versions and missing permissions", () => {
  const broken = structuredClone(manifest);
  broken.module.version = "latest";
  delete broken.permissions;
  broken.module.id = "Axis Mapping";
  const result = validateModuleManifest(broken);
  assert.equal(result.valid, false);
  assert.ok(result.errors.some(error => error.includes("MAJOR.MINOR.PATCH")));
  assert.ok(result.errors.some(error => error.includes("permissions")));
  assert.ok(result.errors.some(error => error.includes("stable lowercase")));
});

test("rejects duplicate capabilities and duplicate input identifiers", () => {
  const broken = structuredClone(manifest);
  broken.capabilities.push("snapshot.read");
  broken.inputs.push(structuredClone(broken.inputs[0]));
  const result = validateModuleManifest(broken);
  assert.ok(result.errors.some(error => error.includes("capabilities must not contain duplicates")));
  assert.ok(result.errors.some(error => error.includes("duplicate id")));
});

test("checks minimum compatible core API version", () => {
  assert.equal(checkModuleCompatibility(manifest, "0.1.0").compatible, true);
  assert.equal(checkModuleCompatibility(manifest, "0.1.9").compatible, true);
  assert.equal(checkModuleCompatibility(manifest, "0.2.0").compatible, false);
  assert.equal(checkModuleCompatibility(manifest, "0.0.9").compatible, false);
  assert.equal(checkModuleCompatibility(manifest, "1.0.0").compatible, false);
  assert.equal(checkModuleCompatibility(manifest, "not-a-version").compatible, false);
});

test("reports capabilities not explicitly approved by the host", () => {
  assert.deepEqual(
    findUnapprovedCapabilities(manifest, ["snapshot.read"]),
    ["view.project"]
  );
});

test("manifest validation is pure and does not mutate input", () => {
  const before = structuredClone(manifest);
  validateModuleManifest(manifest);
  checkModuleCompatibility(manifest, "0.1.0");
  assert.deepEqual(manifest, before);
});
