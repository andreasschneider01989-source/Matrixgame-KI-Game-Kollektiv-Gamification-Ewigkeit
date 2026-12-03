const AXES = ["x", "y", "z"];

function isFiniteVector(vector) {
  return vector !== null && typeof vector === "object"
    && AXES.every(axis => Number.isFinite(vector[axis] ?? 0));
}

function vectorOrZero(vector) {
  return { x: vector?.x ?? 0, y: vector?.y ?? 0, z: vector?.z ?? 0 };
}

function addVectors(a, b) {
  return { x: a.x + b.x, y: a.y + b.y, z: a.z + b.z };
}

function scaleVector(vector, scalar) {
  return { x: vector.x * scalar, y: vector.y * scalar, z: vector.z * scalar };
}

function validateBody(body) {
  const errors = [];
  if (!body || typeof body !== "object") return ["Body must be an object."];
  if (typeof body.id !== "string" || !body.id.trim()) errors.push("Body id is required.");
  if (!Number.isFinite(body.massKg) || body.massKg <= 0) errors.push("massKg must be a positive finite number.");
  for (const key of ["positionM", "velocityMps"]) {
    if (!isFiniteVector(body[key])) errors.push(key + " must contain finite x, y and z coordinates.");
  }
  if (body.forceN !== undefined && !isFiniteVector(body.forceN)) errors.push("forceN must be a finite vector.");
  if (body.isStatic !== undefined && typeof body.isStatic !== "boolean") errors.push("isStatic must be a boolean.");
  return errors;
}

/**
 * Add a force to a body's force accumulator.
 * The input body is never mutated. SI units: newtons.
 */
export function applyForce(body, forceN) {
  const errors = validateBody(body);
  if (errors.length) throw new TypeError(errors.join(" "));
  if (!isFiniteVector(forceN)) throw new TypeError("forceN must be a finite vector.");
  return { ...body, forceN: addVectors(vectorOrZero(body.forceN), vectorOrZero(forceN)) };
}

/**
 * Apply one interaction pair exactly once: forceOnB acts on bodyB,
 * and the equal/opposite reaction acts on bodyA.
 */
export function applyPairForce(bodyA, bodyB, forceOnB) {
  const errors = [...validateBody(bodyA), ...validateBody(bodyB)];
  if (errors.length) throw new TypeError(errors.join(" "));
  if (bodyA.id === bodyB.id) throw new TypeError("Interaction bodies must have different ids.");
  if (!isFiniteVector(forceOnB)) throw new TypeError("forceOnB must be a finite vector.");
  const force = vectorOrZero(forceOnB);
  return {
    bodyA: applyForce(bodyA, scaleVector(force, -1)),
    bodyB: applyForce(bodyB, force)
  };
}

/**
 * Advance a Newtonian world by one fixed or variable time step.
 * Semi-implicit Euler: v(t+dt)=v(t)+a*dt; x(t+dt)=x(t)+v(t+dt)*dt.
 * Returns a new world and clears the per-step force accumulator.
 */
export function stepNewtonianWorld(bodies, dtSeconds) {
  if (!Array.isArray(bodies)) throw new TypeError("bodies must be an array.");
  if (!Number.isFinite(dtSeconds) || dtSeconds <= 0) throw new RangeError("dtSeconds must be positive and finite.");
  const ids = new Set();
  for (const body of bodies) {
    const errors = validateBody(body);
    if (errors.length) throw new TypeError(errors.join(" "));
    if (ids.has(body.id)) throw new TypeError("Body ids must be unique: " + body.id);
    ids.add(body.id);
  }

  const nextBodies = bodies.map(body => {
    const forceN = vectorOrZero(body.forceN);
    const accelerationMps2 = body.isStatic
      ? { x: 0, y: 0, z: 0 }
      : scaleVector(forceN, 1 / body.massKg);
    const velocityMps = body.isStatic
      ? vectorOrZero(body.velocityMps)
      : addVectors(vectorOrZero(body.velocityMps), scaleVector(accelerationMps2, dtSeconds));
    const positionM = body.isStatic
      ? vectorOrZero(body.positionM)
      : addVectors(vectorOrZero(body.positionM), scaleVector(velocityMps, dtSeconds));

    return {
      ...body,
      positionM,
      velocityMps,
      accelerationMps2,
      lastNetForceN: forceN,
      forceN: { x: 0, y: 0, z: 0 }
    };
  });

  return { bodies: nextBodies, dtSeconds, integrator: "semi-implicit-euler" };
}
