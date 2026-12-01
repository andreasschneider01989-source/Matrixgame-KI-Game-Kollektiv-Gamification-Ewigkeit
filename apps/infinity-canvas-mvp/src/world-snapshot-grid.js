const TILE_KINDS = {
  "#": "rock",
  "R": "rock",
  "d": "dirt",
  ".": "empty",
  "G": "gem",
  "E": "exit"
};

/** Build a deterministic, read-only rendering plan from a WorldSnapshot. */
export function createWorldGridRenderPlan(snapshot, maxWidth = 280, maxHeight = 180) {
  const grid = snapshot?.grid;
  if (!grid || !Number.isInteger(grid.width) || grid.width < 1
      || !Number.isInteger(grid.height) || grid.height < 1
      || !Array.isArray(grid.rows) || grid.rows.length !== grid.height
      || grid.rows.some(row => typeof row !== "string" || row.length !== grid.width)) {
    throw new Error("WorldSnapshot grid dimensions and rows are inconsistent.");
  }
  if (!Number.isFinite(maxWidth) || maxWidth <= 0
      || !Number.isFinite(maxHeight) || maxHeight <= 0) {
    throw new Error("Grid preview bounds must be positive finite values.");
  }
  const cellSize = Math.max(1, Math.floor(Math.min(maxWidth / grid.width, maxHeight / grid.height)));
  const tiles = [];
  for (let y = 0; y < grid.height; y++) {
    for (let x = 0; x < grid.width; x++) {
      const symbol = grid.rows[y][x];
      const kind = TILE_KINDS[symbol];
      if (!kind) throw new Error("Unsupported tile symbol at " + x + "," + y + ": " + symbol);
      tiles.push({ x, y, symbol, kind });
    }
  }
  if (!Array.isArray(snapshot.entities)) {
    throw new Error("WorldSnapshot entities must be an array.");
  }
  const entities = snapshot.entities.map(entity => {
    const position = entity?.gridPosition;
    if (!entity || typeof entity.id !== "string" || !entity.id
        || typeof entity.entityType !== "string"
        || !position || !Number.isInteger(position.x) || !Number.isInteger(position.y)
        || position.x < 0 || position.y < 0
        || position.x >= grid.width || position.y >= grid.height) {
      throw new Error("WorldSnapshot contains an invalid or out-of-bounds entity.");
    }
    return { id: entity.id, entityType: entity.entityType, x: position.x, y: position.y };
  });
  return {
    gridWidth: grid.width,
    gridHeight: grid.height,
    cellSize,
    pixelWidth: cellSize * grid.width,
    pixelHeight: cellSize * grid.height,
    tiles,
    entities
  };
}
