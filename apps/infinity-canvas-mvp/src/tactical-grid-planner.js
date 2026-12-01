const TRAVERSAL_COST = Object.freeze({
  empty: 1,
  gem: 1,
  exit: 1,
  dirt: 2,
  rock: Infinity
});

const NEIGHBORS = Object.freeze([
  Object.freeze({ dx: 0, dy: -1 }),
  Object.freeze({ dx: -1, dy: 0 }),
  Object.freeze({ dx: 1, dy: 0 }),
  Object.freeze({ dx: 0, dy: 1 })
]);

/**
 * Deterministic Dijkstra preview. This is a strategy heuristic, not game physics.
 * Returns null when no route exists; never mutates the render plan.
 */
export function findTacticalRoute(plan, start, goal) {
  const width = plan?.gridWidth;
  const height = plan?.gridHeight;
  if (!Number.isInteger(width) || width < 1 || !Number.isInteger(height) || height < 1
      || !Array.isArray(plan.tiles)) {
    throw new Error("A valid grid render plan is required.");
  }
  const validPoint = p => p && Number.isInteger(p.x) && Number.isInteger(p.y)
    && p.x >= 0 && p.y >= 0 && p.x < width && p.y < height;
  if (!validPoint(start) || !validPoint(goal)) {
    throw new Error("Route start and goal must be integer grid coordinates in bounds.");
  }

  const tileByKey = new Map();
  for (const tile of plan.tiles) {
    if (!tile || !Number.isInteger(tile.x) || !Number.isInteger(tile.y)
        || !validPoint(tile) || !Object.hasOwn(TRAVERSAL_COST, tile.kind)) {
      throw new Error("Grid render plan contains an invalid tile.");
    }
    tileByKey.set(tile.x + "," + tile.y, tile);
  }
  const key = p => p.x + "," + p.y;
  if (!tileByKey.has(key(start)) || !tileByKey.has(key(goal))) {
    throw new Error("Route start or goal is missing from the grid.");
  }
  if (TRAVERSAL_COST[tileByKey.get(key(goal)).kind] === Infinity) return null;

  const startKey = key(start);
  const goalKey = key(goal);
  const distances = new Map([[startKey, 0]]);
  const previous = new Map();
  const settled = new Set();
  const queue = [{ x: start.x, y: start.y, cost: 0, order: 0 }];
  let sequence = 1;

  while (queue.length) {
    queue.sort((a, b) => a.cost - b.cost || a.order - b.order);
    const current = queue.shift();
    const currentKey = key(current);
    if (settled.has(currentKey)) continue;
    settled.add(currentKey);
    if (currentKey === goalKey) break;

    for (const step of NEIGHBORS) {
      const next = { x: current.x + step.dx, y: current.y + step.dy };
      if (!validPoint(next)) continue;
      const nextKey = key(next);
      const tile = tileByKey.get(nextKey);
      if (!tile) continue;
      const terrainCost = TRAVERSAL_COST[tile.kind];
      if (!Number.isFinite(terrainCost) || settled.has(nextKey)) continue;
      const candidate = current.cost + terrainCost;
      if (candidate < (distances.get(nextKey) ?? Infinity)) {
        distances.set(nextKey, candidate);
        previous.set(nextKey, currentKey);
        queue.push({ ...next, cost: candidate, order: sequence++ });
      }
    }
  }

  if (!distances.has(goalKey)) return null;
  const path = [];
  let cursor = goalKey;
  while (cursor) {
    const [x, y] = cursor.split(",").map(Number);
    path.push({ x, y });
    if (cursor === startKey) break;
    cursor = previous.get(cursor);
  }
  if (path[path.length - 1]?.x !== start.x || path[path.length - 1]?.y !== start.y) return null;
  path.reverse();
  return { path, cost: distances.get(goalKey), steps: path.length - 1 };
}
