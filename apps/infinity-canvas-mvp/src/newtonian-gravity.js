import { applyForce } from "./newtonian-dynamics.js";

export const DEFAULT_GRAVITATIONAL_CONSTANT = 6.67430e-11; // m^3 kg^-1 s^-2

function finitePositive(value, label) {
  if (!Number.isFinite(value) || value <= 0) throw new RangeError(label + " must be finite and positive.");
}

function vectorDifference(a, b) {
  return { x: b.x - a.x, y: b.y - a.y, z: b.z - a.z };
}

function magnitudeSquared(v) {
  return v.x * v.x + v.y * v.y + v.z * v.z;
}

/** Newtonian gravitational force exerted by A on B, in newtons. */
export function gravitationalForceOnB(bodyA, bodyB, gravitationalConstant = DEFAULT_GRAVITATIONAL_CONSTANT) {
  finitePositive(gravitationalConstant, "gravitationalConstant");
  if (!bodyA || !bodyB || bodyA.id === bodyB.id) throw new TypeError("Two distinct bodies are required.");
  finitePositive(bodyA.massKg, "bodyA.massKg");
  finitePositive(bodyB.massKg, "bodyB.massKg");
  const displacement = vectorDifference(bodyA.positionM, bodyB.positionM);
  const r2 = magnitudeSquared(displacement);
  if (!Number.isFinite(r2) || r2 <= 0) throw new RangeError("Gravitational force is undefined for coincident or invalid positions.");
  const scale = -gravitationalConstant * bodyA.massKg * bodyB.massKg / (r2 * Math.sqrt(r2));
  return { x: displacement.x * scale, y: displacement.y * scale, z: displacement.z * scale };
}

/**
 * Add all pairwise Newtonian gravity forces exactly once per unordered pair.
 * Existing per-step forces are preserved and accumulated. Inputs are immutable.
 * Static bodies remain gravitational sources and receive reaction forces in the
 * bookkeeping; the integrator keeps their positions fixed.
 */
export function applyNewtonianGravity(bodies, options = {}) {
  if (!Array.isArray(bodies)) throw new TypeError("bodies must be an array.");
  const G = options.gravitationalConstant ?? DEFAULT_GRAVITATIONAL_CONSTANT;
  finitePositive(G, "gravitationalConstant");
  const ids = new Set();
  for (const body of bodies) {
    if (!body || typeof body.id !== "string" || !body.id.trim()) throw new TypeError("Every body needs a non-empty id.");
    if (ids.has(body.id)) throw new TypeError("Body ids must be unique: " + body.id);
    ids.add(body.id);
    finitePositive(body.massKg, "massKg");
    for (const key of ["x", "y", "z"]) {
      if (!Number.isFinite(body.positionM?.[key])) throw new TypeError("Every position coordinate must be finite.");
    }
  }

  let result = bodies.map(body => ({
    ...body,
    positionM: { ...body.positionM },
    velocityMps: { x: body.velocityMps?.x ?? 0, y: body.velocityMps?.y ?? 0, z: body.velocityMps?.z ?? 0 },
    forceN: { x: body.forceN?.x ?? 0, y: body.forceN?.y ?? 0, z: body.forceN?.z ?? 0 }
  }));
  for (let i = 0; i < result.length; i += 1) {
    for (let j = i + 1; j < result.length; j += 1) {
      const forceOnB = gravitationalForceOnB(result[i], result[j], G);
      result[i] = applyForce(result[i], { x: -forceOnB.x, y: -forceOnB.y, z: -forceOnB.z });
      result[j] = applyForce(result[j], forceOnB);
    }
  }
  return result;
}

/** Magnitude of Newtonian gravitational acceleration, g = mu / r^2. */
export function gravitationalAcceleration(muM3PerS2, radiusM) {
  finitePositive(muM3PerS2, "muM3PerS2");
  finitePositive(radiusM, "radiusM");
  return muM3PerS2 / (radiusM * radiusM);
}

/** Ideal two-body Kepler period for relative semimajor axis a and combined mu. */
export function keplerPeriodSeconds(combinedMuM3PerS2, semiMajorAxisM) {
  finitePositive(combinedMuM3PerS2, "combinedMuM3PerS2");
  finitePositive(semiMajorAxisM, "semiMajorAxisM");
  return 2 * Math.PI * Math.sqrt((semiMajorAxisM ** 3) / combinedMuM3PerS2);
}
