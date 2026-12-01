const DELTAS = [{ x: 0, y: -1 }, { x: 1, y: 0 }, { x: 0, y: 1 }, { x: -1, y: 0 }];
const key = p => p.x + "," + p.y;

function shortestKnownPath(start, goal, obstacles, width, height) {
  const blocked = new Set(obstacles.map(key)), queue = [start], previous = new Map([[key(start), null]]);
  for (let i = 0; i < queue.length; i += 1) {
    const current = queue[i];
    if (key(current) === key(goal)) break;
    for (const d of DELTAS) {
      const next = { x: current.x + d.x, y: current.y + d.y }, k = key(next);
      if (next.x < 0 || next.y < 0 || next.x >= width || next.y >= height || blocked.has(k) || previous.has(k)) continue;
      previous.set(k, key(current)); queue.push(next);
    }
  }
  if (!previous.has(key(goal))) return null;
  let cursor = key(goal), path = [];
  while (previous.get(cursor) !== null) { path.push(cursor); cursor = previous.get(cursor); }
  path.reverse();
  if (!path.length) return null;
  const [x, y] = path[0].split(",").map(Number);
  return { x, y };
}

export function proposeSurvivalActionV2(agent, observation, options = {}) {
  const policy = options.policy ?? "PERCEPTION_GATED";
  if (policy === "ALWAYS_WAIT") return { action: "WAIT", reason: "baseline always waits" };
  if (agent.energy <= (options.energyReserve ?? 1)) return { action: "WAIT", reason: "energy reserve reached" };
  if (policy === "BLIND_FORAGER") return { action: "MOVE", target: { x: agent.x + 1, y: agent.y }, reason: "blind eastward movement" };
  if (policy !== "PERCEPTION_GATED") throw new Error("Unknown policy: " + policy);
  const resources = observation.visibleResources.slice().sort((a, b) =>
    Math.abs(a.x - agent.x) + Math.abs(a.y - agent.y) - (Math.abs(b.x - agent.x) + Math.abs(b.y - agent.y)) || a.y - b.y || a.x - b.x);
  const current = resources.find(p => p.x === agent.x && p.y === agent.y);
  if (current) return { action: "COLLECT", target: { x: agent.x, y: agent.y }, reason: "visible resource on current tile" };
  const goal = resources[0];
  if (!goal) return { action: "WAIT", reason: "no visible resource" };
  const target = shortestKnownPath(agent, goal, observation.visibleObstacles, observation.width, observation.height);
  return target ? { action: "MOVE", target, reason: "shortest path using observed obstacles" }
    : { action: "WAIT", reason: "no known path to visible resource" };
}
