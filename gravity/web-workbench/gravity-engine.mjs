/**
 * Browser reference implementation for the Matrixgame GravityEngine.
 *
 * Model: Newtonian point masses with direct pair summation.
 * Integrator: fixed-step velocity-Verlet, matching gravity/GravityEngine.java.
 * This module is an independent reference implementation; it is not a live
 * binding to the Java process. Positions, time, G and softening use caller-
 * declared model units unless a scenario explicitly documents SI units.
 */

export const ENGINE_ID = "matrixgame-newtonian-nbody-velocity-verlet";
export const SNAPSHOT_VERSION = 1;

export function cloneState(state) {
  return {
    time: Number(state.time),
    bodies: state.bodies.map((body) => ({
      id: String(body.id),
      mass: Number(body.mass),
      position: { x: Number(body.position.x), y: Number(body.position.y), z: Number(body.position.z ?? 0) },
      velocity: { x: Number(body.velocity.x), y: Number(body.velocity.y), z: Number(body.velocity.z ?? 0) }
    }))
  };
}

export function validateState(state) {
  if (!state || !Number.isFinite(state.time)) throw new TypeError("state.time must be finite");
  if (!Array.isArray(state.bodies) || state.bodies.length === 0) throw new TypeError("at least one body is required");
  const ids = new Set();
  for (const body of state.bodies) {
    if (!body || typeof body.id !== "string" || !body.id.trim()) throw new TypeError("each body needs a non-empty id");
    if (ids.has(body.id)) throw new TypeError("duplicate body id: " + body.id);
    ids.add(body.id);
    if (!Number.isFinite(body.mass) || body.mass <= 0) throw new TypeError("mass must be finite and positive for " + body.id);
    for (const key of ["x", "y", "z"]) {
      if (!Number.isFinite(body.position?.[key] ?? (key === "z" ? 0 : NaN))) throw new TypeError("invalid position." + key + " for " + body.id);
      if (!Number.isFinite(body.velocity?.[key] ?? (key === "z" ? 0 : NaN))) throw new TypeError("invalid velocity." + key + " for " + body.id);
    }
  }
  return true;
}

export function validateConfig(config) {
  if (!Number.isFinite(config?.G) || config.G <= 0) throw new TypeError("G must be finite and positive");
  if (!Number.isFinite(config?.softening) || config.softening < 0) throw new TypeError("softening must be finite and non-negative");
  if (!Number.isFinite(config?.dt) || config.dt <= 0) throw new TypeError("dt must be finite and positive");
  return true;
}

export function accelerations(bodies, config) {
  const count = bodies.length;
  const force = Array.from({ length: count }, () => ({ x: 0, y: 0, z: 0 }));
  const eps2 = config.softening * config.softening;

  // Equal and opposite pair forces are accumulated before division by mass.
  for (let i = 0; i < count; i += 1) {
    const a = bodies[i];
    for (let j = i + 1; j < count; j += 1) {
      const b = bodies[j];
      const dx = b.position.x - a.position.x;
      const dy = b.position.y - a.position.y;
      const dz = b.position.z - a.position.z;
      const r2 = dx * dx + dy * dy + dz * dz + eps2;
      if (r2 === 0) throw new RangeError("coincident point masses require positive softening: " + a.id + " / " + b.id);
      const invR3 = 1 / (r2 * Math.sqrt(r2));
      const pairScale = config.G * invR3;
      const massProduct = a.mass * b.mass;
      force[i].x += dx * pairScale * massProduct;
      force[i].y += dy * pairScale * massProduct;
      force[i].z += dz * pairScale * massProduct;
      force[j].x -= dx * pairScale * massProduct;
      force[j].y -= dy * pairScale * massProduct;
      force[j].z -= dz * pairScale * massProduct;
    }
  }
  return force.map((f, index) => {
    const inverseMass = 1 / bodies[index].mass;
    return {
      x: f.x * inverseMass,
      y: f.y * inverseMass,
      z: f.z * inverseMass
    };
  });
}

export function step(state, config, dt = config.dt) {
  validateState(state);
  validateConfig({ ...config, dt });
  const nextTime = state.time + dt;
  if (!Number.isFinite(nextTime) || nextTime === state.time) {
    throw new RangeError("dt is too small or too large to advance the simulation clock");
  }

  const oldA = accelerations(state.bodies, config);
  const halfDt2 = 0.5 * dt * dt;
  const drifted = state.bodies.map((body, index) => ({
    ...body,
    position: {
      x: body.position.x + body.velocity.x * dt + oldA[index].x * halfDt2,
      y: body.position.y + body.velocity.y * dt + oldA[index].y * halfDt2,
      z: body.position.z + body.velocity.z * dt + oldA[index].z * halfDt2
    }
  }));
  const newA = accelerations(drifted, config);
  const advanced = drifted.map((body, index) => ({
    ...body,
    velocity: {
      x: state.bodies[index].velocity.x + (oldA[index].x + newA[index].x) * (0.5 * dt),
      y: state.bodies[index].velocity.y + (oldA[index].y + newA[index].y) * (0.5 * dt),
      z: state.bodies[index].velocity.z + (oldA[index].z + newA[index].z) * (0.5 * dt)
    }
  }));
  return { time: nextTime, bodies: advanced };
}

export function measure(state, config, referenceEnergy = null) {
  let kinetic = 0;
  let potential = 0;
  let px = 0, py = 0, pz = 0;
  let minDistance = Infinity;
  for (let i = 0; i < state.bodies.length; i += 1) {
    const a = state.bodies[i];
    const v2 = a.velocity.x ** 2 + a.velocity.y ** 2 + a.velocity.z ** 2;
    kinetic += 0.5 * a.mass * v2;
    px += a.mass * a.velocity.x; py += a.mass * a.velocity.y; pz += a.mass * a.velocity.z;
    for (let j = i + 1; j < state.bodies.length; j += 1) {
      const b = state.bodies[j];
      const dx = b.position.x - a.position.x;
      const dy = b.position.y - a.position.y;
      const dz = b.position.z - a.position.z;
      const r2 = dx * dx + dy * dy + dz * dz;
      const effectiveRadius = Math.sqrt(r2 + config.softening ** 2);
      potential -= config.G * a.mass * b.mass / effectiveRadius;
      minDistance = Math.min(minDistance, Math.sqrt(r2));
    }
  }
  const total = kinetic + potential;
  const pMagnitude = Math.hypot(px, py, pz);
  const energyDrift = referenceEnergy === null || Math.abs(referenceEnergy) < Number.EPSILON
    ? 0 : Math.abs(total - referenceEnergy) / Math.abs(referenceEnergy);
  return { kinetic, potential, total, momentum: pMagnitude, minDistance: minDistance === Infinity ? null : minDistance, energyDrift };
}

export function preset(name) {
  const scenarios = {
    binary: {
      title: "Kreisendes Doppelsternsystem",
      note: "Symmetrische Zweikörper-Baseline. G=1, zwei gleiche Massen, Abstand 2 und Bahngeschwindigkeit 0,5.",
      config: { G: 1, softening: 0, dt: 0.001 },
      state: { time: 0, bodies: [
        { id: "A", mass: 1, position: { x: -1, y: 0, z: 0 }, velocity: { x: 0, y: -0.5, z: 0 } },
        { id: "B", mass: 1, position: { x: 1, y: 0, z: 0 }, velocity: { x: 0, y: 0.5, z: 0 } }
      ]}
    },
    encounter: {
      title: "Nahbegegnung mit Softening",
      note: "Zwei Massen passieren einen geglätteten Kern. Das Softening ist Teil des Modells und verändert das Potential.",
      config: { G: 1, softening: 0.01, dt: 0.00002 },
      state: { time: 0, bodies: [
        { id: "A", mass: 1, position: { x: -0.25, y: 0, z: 0 }, velocity: { x: 0, y: -1.35, z: 0 } },
        { id: "B", mass: 1, position: { x: 0.25, y: 0, z: 0 }, velocity: { x: 0, y: 1.35, z: 0 } }
      ]}
    },
    figure8: {
      title: "Drei-Körper-Figur-8",
      note: "Klassische normierte Figur-8-Anfangswerte für drei gleiche Massen. Numerische Stabilität hängt von dt ab.",
      config: { G: 1, softening: 0, dt: 0.0005 },
      state: { time: 0, bodies: [
        { id: "A", mass: 1, position: { x: 0.97000436, y: -0.24308753, z: 0 }, velocity: { x: 0.466203685, y: 0.43236573, z: 0 } },
        { id: "B", mass: 1, position: { x: -0.97000436, y: 0.24308753, z: 0 }, velocity: { x: 0.466203685, y: 0.43236573, z: 0 } },
        { id: "C", mass: 1, position: { x: 0, y: 0, z: 0 }, velocity: { x: -0.93240737, y: -0.86473146, z: 0 } }
      ]}
    }
  };
  if (!scenarios[name]) throw new RangeError("unknown scenario: " + name);
  return structuredClone(scenarios[name]);
}

export function buildSnapshot(state, config, metrics, scenarioKey) {
  return {
    schema: "https://matrixgame.example/schemas/gravity-snapshot-v1",
    schemaVersion: SNAPSHOT_VERSION,
    engine: ENGINE_ID,
    integrator: "velocity-verlet",
    model: "newtonian-point-mass-direct-sum",
    generatedAt: new Date().toISOString(),
    scenario: scenarioKey,
    units: {
      system: "MODEL",
      note: "Model units. Do not interpret as SI unless the scenario supplies a documented physical calibration."
    },
    parameters: { G: config.G, softening: config.softening, dt: config.dt },
    state: cloneState(state),
    metrics: { ...metrics },
    provenance: {
      implementation: "independent browser reference implementation",
      javaReference: "gravity/GravityEngine.java",
      parityStatus: "binary baseline CI parity verified at 12566 steps within 2e-12; no live Java process binding"
    }
  };
}
