const ID_PATTERN = /^[a-z0-9]+(?:[.-][a-z0-9]+)*$/;
const VERSION_PATTERN = /^\d+\.\d+\.\d+$/;
const RANGE_PATTERN = /^\^\d+\.\d+\.\d+$/;
const ACCESS_MODES = new Set(["read-only", "read-write", "write-only"]);

function isRecord(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function parseVersion(value) {
  if (typeof value !== "string" || !VERSION_PATTERN.test(value)) return null;
  return value.split(".").map(Number);
}

/**
 * Validate the portable, declarative module manifest.
 * This function never imports or executes the module entrypoint.
 */
export function validateModuleManifest(manifest) {
  const errors = [];
  const warnings = [];
  if (!isRecord(manifest)) return { valid: false, errors: ["Manifest must be an object."], warnings };
  if (manifest.schemaVersion !== "matrixgame.module-manifest.v1") {
    errors.push("schemaVersion must be matrixgame.module-manifest.v1.");
  }
  const module = manifest.module;
  if (!isRecord(module)) {
    errors.push("module metadata is required.");
  } else {
    if (typeof module.id !== "string" || !ID_PATTERN.test(module.id)) errors.push("module.id must be a stable lowercase dotted/dashed identifier.");
    if (typeof module.name !== "string" || !module.name.trim()) errors.push("module.name is required.");
    if (!parseVersion(module.version)) errors.push("module.version must use MAJOR.MINOR.PATCH.");
    if (typeof module.description !== "string" || !module.description.trim()) errors.push("module.description is required.");
  }

  const compatibility = manifest.compatibility;
  if (!isRecord(compatibility) || typeof compatibility.coreApi !== "string" || !RANGE_PATTERN.test(compatibility.coreApi)) {
    errors.push("compatibility.coreApi must be a caret range such as ^0.1.0.");
  }
  if (!Array.isArray(compatibility?.schemas) || compatibility.schemas.some(item => typeof item !== "string" || !item.trim())) {
    errors.push("compatibility.schemas must be an array of schema identifiers.");
  }

  const entrypoint = manifest.entrypoint;
  if (!isRecord(entrypoint) || entrypoint.kind !== "esm" || typeof entrypoint.path !== "string"
      || !entrypoint.path.startsWith("./") || !Array.isArray(entrypoint.exports)
      || entrypoint.exports.length === 0 || entrypoint.exports.some(item => typeof item !== "string" || !item.trim())) {
    errors.push("entrypoint must declare a relative ESM path and at least one named export.");
  }

  if (!Array.isArray(manifest.capabilities) || manifest.capabilities.some(item => typeof item !== "string" || !item.trim())) {
    errors.push("capabilities must be an array of non-empty capability identifiers.");
  } else if (new Set(manifest.capabilities).size !== manifest.capabilities.length) {
    errors.push("capabilities must not contain duplicates.");
  }

  for (const key of ["inputs", "outputs"]) {
    if (!Array.isArray(manifest[key])) {
      errors.push(key + " must be an array.");
      continue;
    }
    const ids = new Set();
    for (const item of manifest[key]) {
      if (!isRecord(item) || typeof item.id !== "string" || !ID_PATTERN.test(item.id)
          || typeof item.schema !== "string" || !item.schema.trim()) {
        errors.push(key + " entries need a stable id and schema.");
        continue;
      }
      if (ids.has(item.id)) errors.push(key + " contains duplicate id: " + item.id);
      ids.add(item.id);
      if (key === "inputs" && !ACCESS_MODES.has(item.access)) errors.push("Input " + item.id + " has an invalid access mode.");
    }
  }

  const determinism = manifest.determinism;
  if (!isRecord(determinism) || typeof determinism.reproducible !== "boolean"
      || typeof determinism.seeded !== "boolean" || typeof determinism.notes !== "string") {
    errors.push("determinism must declare reproducible, seeded and notes.");
  }

  const permissions = manifest.permissions;
  if (!isRecord(permissions) || ["network", "filesystem", "canonicalStateWrite", "dynamicCode"].some(key => typeof permissions[key] !== "boolean")) {
    errors.push("permissions must explicitly declare network, filesystem, canonicalStateWrite and dynamicCode booleans.");
  } else {
    if (permissions.dynamicCode) warnings.push("Dynamic code is requested; require a separate security review and explicit host approval.");
    if (permissions.canonicalStateWrite) warnings.push("Canonical state writes are requested; require transaction, validation and rollback rules.");
  }

  if (!isRecord(manifest.validation) || typeof manifest.validation.testCommand !== "string"
      || !manifest.validation.testCommand.trim() || typeof manifest.validation.tested !== "boolean") {
    errors.push("validation must declare testCommand and tested status.");
  } else if (!manifest.validation.tested) {
    warnings.push("The module manifest reports that automated tests have not yet been executed.");
  }

  if (manifest.license !== "UNSPECIFIED" && (typeof manifest.license !== "string" || !manifest.license.trim())) {
    errors.push("license must be a non-empty SPDX identifier or UNSPECIFIED.");
  }
  if (manifest.license === "UNSPECIFIED") warnings.push("License is unspecified; do not redistribute this module until licensing is clarified.");
  if (Array.isArray(manifest.dependencies) && manifest.dependencies.length > 0) {
    warnings.push("Dependencies are declared; review versions, licenses and supply-chain risk before installation.");
  }
  return { valid: errors.length === 0, errors, warnings };
}

/**
 * Check whether a valid manifest can run against a host core API version.
 * Supports only ^MAJOR.MINOR.PATCH ranges; no network or code loading occurs.
 */
export function checkModuleCompatibility(manifest, hostApiVersion) {
  const validation = validateModuleManifest(manifest);
  const errors = [...validation.errors];
  const required = manifest?.compatibility?.coreApi;
  const requiredVersion = typeof required === "string" && required.startsWith("^")
    ? parseVersion(required.slice(1)) : null;
  const hostVersion = parseVersion(hostApiVersion);
  if (!hostVersion) errors.push("Host API version must use MAJOR.MINOR.PATCH.");
  if (requiredVersion && hostVersion) {
    const [requiredMajor, requiredMinor, requiredPatch] = requiredVersion;
    const [hostMajor, hostMinor, hostPatch] = hostVersion;
    const meetsMinimum = requiredMajor > 0
      ? (hostMinor > requiredMinor || (hostMinor === requiredMinor && hostPatch >= requiredPatch))
      : requiredMinor > 0
        ? (hostMinor === requiredMinor && hostPatch >= requiredPatch)
        : (hostMinor === 0 && hostPatch >= requiredPatch);
    if (hostMajor !== requiredMajor || !meetsMinimum) {
      errors.push("Host API " + hostApiVersion + " does not satisfy " + required + ".");
    }
  }
  return { compatible: errors.length === 0, errors, warnings: validation.warnings };
}

/**
 * Return requested capabilities that the host has not explicitly allowed.
 */
export function findUnapprovedCapabilities(manifest, allowedCapabilities = []) {
  const allowed = new Set(allowedCapabilities);
  if (!Array.isArray(manifest?.capabilities)) return [];
  return manifest.capabilities.filter(capability => !allowed.has(capability));
}
