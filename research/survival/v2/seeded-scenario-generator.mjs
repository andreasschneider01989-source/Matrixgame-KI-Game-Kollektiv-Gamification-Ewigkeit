export const GENERATOR_VERSION = "xorshift32-grid-v1";

function createRandom(seed) {
  let state = seed >>> 0;
  if (state === 0) state = 0x6d2b79f5;
  return () => {
    state ^= state << 13; state ^= state >>> 17; state ^= state << 5;
    return (state >>> 0) / 0x100000000;
  };
}

function neighbors({ x, y }, width, height) {
  return [{ x: x + 1, y }, { x, y: y + 1 }, { x: x - 1, y }, { x, y: y - 1 }]
    .filter(p => p.x >= 0 && p.y >= 0 && p.x < width && p.y < height);
}

export function reachableCells(width, height, obstacles, start) {
  const blocked = new Set(obstacles.map(p => p.x + "," + p.y));
  const seen = new Set([start.x + "," + start.y]);
  const queue = [start];
  for (let i = 0; i < queue.length; i += 1) {
    for (const next of neighbors(queue[i], width, height)) {
      const key = next.x + "," + next.y;
      if (!blocked.has(key) && !seen.has(key)) { seen.add(key); queue.push(next); }
    }
  }
  return [...seen].map(key => { const [x, y] = key.split(",").map(Number); return { x, y }; });
}

export function generateScenario(seed, options = {}) {
  if (!Number.isInteger(seed)) throw new Error("seed must be an integer");
  const width = options.width ?? 12, height = options.height ?? 8;
  const start = options.start ?? { x: 1, y: 1 };
  const obstacleRate = options.obstacleRate ?? 0.16;
  const resourceCount = options.resourceCount ?? 7;
  if (width < 3 || height < 3 || obstacleRate < 0 || obstacleRate >= 0.5 || resourceCount < 0) throw new Error("Invalid generator options");
  const random = createRandom(seed);
  const obstacles = [];
  for (let y = 0; y < height; y += 1) for (let x = 0; x < width; x += 1) {
    if ((x !== start.x || y !== start.y) && random() < obstacleRate) obstacles.push({ x, y });
  }
  const reachable = reachableCells(width, height, obstacles, start)
    .filter(p => p.x !== start.x || p.y !== start.y);
  for (let i = reachable.length - 1; i > 0; i -= 1) {
    const j = Math.floor(random() * (i + 1)); [reachable[i], reachable[j]] = [reachable[j], reachable[i]];
  }
  const resources = reachable.slice(0, Math.min(resourceCount, reachable.length)).map((p, i) => ({
    id: "seed-" + seed + "-resource-" + String(i + 1).padStart(2, "0"), ...p, energy: 4
  }));
  return {
    schemaVersion: "2.0.0", generatorVersion: GENERATOR_VERSION,
    id: "generated-seed-" + seed, seed, width, height, start,
    startEnergy: 8, maxEnergy: 12, maxTicks: 40, visionRadius: 4,
    costs: { move: 1, wait: 1, collect: 1 }, obstacles, resources
  };
}

export function serializeScenario(scenario) { return JSON.stringify(scenario, null, 2) + "\n"; }
