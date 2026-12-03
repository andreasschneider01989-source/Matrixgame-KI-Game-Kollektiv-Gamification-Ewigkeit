/**
 * Pure, deterministic variable-to-axis projection for Infinity Canvas.
 * Reads entity.variables without mutating the canonical WorldSnapshot.
 */
export function discoverNumericVariables(snapshot) {
  if (!snapshot || !Array.isArray(snapshot.entities)) {
    throw new Error("Snapshot entities must be an array.");
  }
  const descriptors = new Map();
  const supplied = snapshot.variableDescriptors ?? [];
  const entries = Array.isArray(supplied)
    ? supplied.map(item => [item.id ?? item.key ?? item.name, item])
    : Object.entries(supplied);
  for (const [key, value] of entries) {
    if (!key || !value || typeof value !== "object") continue;
    descriptors.set(String(key), {
      id: String(value.id ?? value.key ?? key),
      name: String(value.name ?? value.label ?? key),
      unit: String(value.unit ?? ""),
      description: String(value.description ?? "")
    });
  }
  for (const entity of snapshot.entities) {
    for (const [key, value] of Object.entries(entity.variables ?? {})) {
      if (!Number.isFinite(value)) continue;
      if (!descriptors.has(key)) descriptors.set(key, {
        id: key, name: key, unit: "", description: "Unit variable (unit not declared)"
      });
    }
  }
  return [...descriptors.values()]
    .filter(descriptor => snapshot.entities.some(entity =>
      Number.isFinite(entity.variables?.[descriptor.id])))
    .sort((a, b) => a.name.localeCompare(b.name));
}

function extent(values) {
  if (!values.length) return null;
  let min = Infinity, max = -Infinity;
  for (const value of values) {
    if (value < min) min = value;
    if (value > max) max = value;
  }
  if (min === max) {
    const delta = Math.max(Math.abs(min) * 0.05, 0.5);
    min -= delta;
    max += delta;
  }
  return { min, max };
}

function scale(value, domain, start, end) {
  return start + ((value - domain.min) / (domain.max - domain.min)) * (end - start);
}

export function projectSnapshotVariables(snapshot, mapping, width, height, padding = 42) {
  if (!snapshot || !Array.isArray(snapshot.entities)) throw new Error("Snapshot entities must be an array.");
  if (!mapping || typeof mapping.xVariable !== "string" || typeof mapping.yVariable !== "string") {
    throw new Error("AxisMapping requires xVariable and yVariable IDs.");
  }
  if (![width, height, padding].every(Number.isFinite) || width <= padding * 2 || height <= padding * 2) {
    throw new Error("Projection dimensions are invalid.");
  }
  if (mapping.scaleMode && mapping.scaleMode !== "LINEAR") {
    throw new Error("Only LINEAR scaleMode is supported in MVP 1.");
  }
  const valid = [];
  let missingOrInvalid = 0;
  for (const entity of snapshot.entities) {
    const x = entity.variables?.[mapping.xVariable];
    const y = entity.variables?.[mapping.yVariable];
    if (!Number.isFinite(x) || !Number.isFinite(y)) {
      missingOrInvalid++;
      continue;
    }
    valid.push({ id: entity.id, entityType: entity.entityType, xValue: x, yValue: y });
  }
  const xDomain = extent(valid.map(point => point.xValue));
  const yDomain = extent(valid.map(point => point.yValue));
  if (!xDomain || !yDomain) {
    return { points: [], xDomain, yDomain, missingOrInvalid, visibleCount: 0 };
  }
  const left = padding, right = width - padding, top = padding, bottom = height - padding;
  return {
    points: valid.map(point => ({
      ...point,
      screenX: scale(point.xValue, xDomain, left, right),
      screenY: scale(point.yValue, yDomain, bottom, top)
    })),
    xDomain, yDomain, missingOrInvalid, visibleCount: valid.length
  };
}
