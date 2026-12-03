import test from "node:test";
import assert from "node:assert/strict";
import { existsSync, readFileSync, readdirSync } from "node:fs";
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { validateModuleManifest } from "../src/module-contract.js";

const appRoot = resolve(fileURLToPath(new URL("..", import.meta.url)));
const modulesDir = resolve(appRoot, "modules");
const manifests = readdirSync(modulesDir)
  .filter(name => name.endsWith(".module.json"))
  .sort()
  .map(name => ({
    name,
    path: resolve(modulesDir, name),
    value: JSON.parse(readFileSync(resolve(modulesDir, name), "utf8"))
  }));
const ids = new Set(manifests.map(item => item.value.module?.id));

test("Safe Point registry contains unique, valid module manifests", () => {
  assert.ok(manifests.length > 0, "at least one module manifest must exist");
  assert.equal(ids.size, manifests.length, "module IDs must be unique");
  for (const item of manifests) {
    const result = validateModuleManifest(item.value);
    assert.equal(result.valid, true, `${item.name}: ${result.errors.join("; ")}`);
  }
});

test("every declared module entrypoint and focused test command exists", () => {
  for (const item of manifests) {
    const entrypoint = item.value.entrypoint.path;
    assert.ok(entrypoint.startsWith("./src/") && !entrypoint.includes(".."),
      `${item.name}: entrypoint must remain inside src/`);
    assert.ok(existsSync(resolve(appRoot, entrypoint.slice(2))),
      `${item.name}: missing entrypoint ${entrypoint}`);

    const command = item.value.validation.testCommand;
    const match = command.match(/apps\/infinity-canvas-mvp\/tests\/([A-Za-z0-9*._-]+\.test\.js)/);
    assert.ok(match, `${item.name}: testCommand must reference a test file or test glob`);
    if (match[1].includes("*")) {
      const expectedSuffix = match[1].replace("*", "");
      assert.ok(readdirSync(resolve(appRoot, "tests")).some(name => name.endsWith(expectedSuffix)),
        `${item.name}: test glob currently matches no files`);
    } else {
      assert.ok(existsSync(resolve(appRoot, "tests", match[1])),
        `${item.name}: missing test file ${match[1]}`);
    }
  }
});

test("all declared module dependencies resolve to registered module IDs", () => {
  for (const item of manifests) {
    for (const dependency of item.value.dependencies) {
      assert.ok(ids.has(dependency.moduleId),
        `${item.name}: unresolved dependency ${dependency.moduleId}`);
      assert.match(dependency.version, /^\^\d+\.\d+\.\d+$/,
        `${item.name}: dependency version must be an explicit compatible range`);
    }
  }
});

test("prototype modules declare no implicit external or privileged capabilities", () => {
  for (const item of manifests) {
    assert.deepEqual(item.value.permissions, {
      network: false,
      filesystem: false,
      canonicalStateWrite: false,
      dynamicCode: false
    }, `${item.name}: privileged capability requires a separately reviewed design`);
  }
});

test("the versioned module-manifest JSON Schema remains parseable", () => {
  const schema = JSON.parse(readFileSync(
    resolve(appRoot, "../../schemas/matrixgame.module-manifest.v1.schema.json"),
    "utf8"
  ));
  assert.equal(schema.$schema, "https://json-schema.org/draft/2020-12/schema");
  assert.equal(schema.title, "Matrixgame Reusable Module Manifest v1");
});
