const CANVAS_SCHEMA_VERSION = "matrixgame.canvas.v1";
const WORLD_SNAPSHOT_SCHEMA_VERSION = "matrixgame.world-snapshot.v1";

/**
 * Wrap a canonical simulation snapshot as one Canvas SimulationRun object.
 * Snapshot grid positions remain nested and immutable; object x/y are view-only.
 */
export function adaptWorldSnapshot(snapshot, layout = {}) {
  if (!snapshot || typeof snapshot !== "object" || Array.isArray(snapshot)) {
    throw new Error("WorldSnapshot must be an object.");
  }
  if (snapshot.schemaVersion !== WORLD_SNAPSHOT_SCHEMA_VERSION) {
    throw new Error("Unsupported WorldSnapshot schema version.");
  }
  if (typeof snapshot.snapshotId !== "string" || !snapshot.snapshotId.trim()) {
    throw new Error("WorldSnapshot snapshotId is required.");
  }
  if (!Number.isInteger(snapshot.tick) || snapshot.tick < 0) {
    throw new Error("WorldSnapshot tick must be a non-negative integer.");
  }
  if (!snapshot.grid || !Number.isInteger(snapshot.grid.width) || snapshot.grid.width < 1
      || !Number.isInteger(snapshot.grid.height) || snapshot.grid.height < 1
      || !Array.isArray(snapshot.grid.rows) || snapshot.grid.rows.length !== snapshot.grid.height
      || snapshot.grid.rows.some(row => typeof row !== "string" || row.length !== snapshot.grid.width)) {
    throw new Error("WorldSnapshot grid dimensions and rows are inconsistent.");
  }
  if (!Array.isArray(snapshot.entities)) {
    throw new Error("WorldSnapshot entities must be an array.");
  }
  for (const entity of snapshot.entities) {
    if (!entity || typeof entity.id !== "string" || !entity.id
        || typeof entity.entityType !== "string"
        || !entity.gridPosition
        || !Number.isFinite(entity.gridPosition.x)
        || !Number.isFinite(entity.gridPosition.y)) {
      throw new Error("Every WorldSnapshot entity needs an id, type and finite grid position.");
    }
  }
  if (!snapshot.provenance || typeof snapshot.provenance.source !== "string") {
    throw new Error("WorldSnapshot provenance is required.");
  }
  if (typeof snapshot.epistemicStatus !== "string" || !snapshot.epistemicStatus) {
    throw new Error("WorldSnapshot epistemicStatus is required.");
  }
  if (!snapshot.configuration || !snapshot.status || !snapshot.units
      || snapshot.units.gridPosition !== "GRID_CELL") {
    throw new Error("WorldSnapshot configuration, status and grid units are required.");
  }

  const x = layout.x ?? 0;
  const y = layout.y ?? 0;
  if (!Number.isFinite(x) || !Number.isFinite(y)) {
    throw new Error("Canvas layout coordinates must be finite.");
  }

  const frozenCopy = structuredClone(snapshot);
  return {
    schemaVersion: CANVAS_SCHEMA_VERSION,
    documentId: snapshot.snapshotId,
    title: "BoulderDash WorldSnapshot · tick " + snapshot.tick,
    objects: [{
      id: snapshot.snapshotId,
      type: "SimulationRun",
      title: "BoulderDash · Tick " + snapshot.tick,
      description: "Read-only simulation snapshot. Grid positions are canonical; x/y are Canvas layout coordinates.",
      x,
      y,
      status: "READ_ONLY",
      epistemicStatus: snapshot.epistemicStatus,
      provenance: frozenCopy.provenance,
      snapshot: frozenCopy
    }],
    relations: [],
    extensions: {
      "x-matrixgame-sourceSchemaVersion": WORLD_SNAPSHOT_SCHEMA_VERSION,
      "x-matrixgame-canonicalStateReadOnly": true,
      "x-matrixgame-layoutCoordinateSpace": "CANVAS_VIEW"
    }
  };
}
