package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.List;

/**
 * Direct-summation Newtonian N-body engine with fixed-step velocity-Verlet.
 *
 * The force loop applies equal and opposite pair forces before dividing by mass,
 * which reduces avoidable momentum drift. Complexity is O(N^2).
 */
public final class GravityEngine {
    private GravityEngine() { }

    public static GravityState step(GravityState state, GravityConfig config, double dt) {
        if (state == null || config == null) throw new IllegalArgumentException("state and config are required");
        if (!Double.isFinite(dt) || dt <= 0.0) {
            throw new IllegalArgumentException("dt must be finite and positive");
        }
        double nextTime = state.time() + dt;
        if (!Double.isFinite(nextTime) || nextTime == state.time()) {
            throw new IllegalArgumentException("dt is too small or too large to advance the simulation clock");
        }

        List<MassPoint> oldBodies = state.bodies();
        Vec3[] oldAcceleration = accelerations(oldBodies, config);
        List<MassPoint> drifted = new ArrayList<MassPoint>(oldBodies.size());

        double halfDtSquared = 0.5 * dt * dt;
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint body = oldBodies.get(i);
            Vec3 nextPosition = body.position()
                    .add(body.velocity().scale(dt))
                    .add(oldAcceleration[i].scale(halfDtSquared));
            drifted.add(body.withKinematics(nextPosition, body.velocity()));
        }

        Vec3[] newAcceleration = accelerations(drifted, config);
        List<MassPoint> advanced = new ArrayList<MassPoint>(oldBodies.size());
        for (int i = 0; i < oldBodies.size(); i++) {
            MassPoint old = oldBodies.get(i);
            Vec3 nextVelocity = old.velocity().add(
                    oldAcceleration[i].add(newAcceleration[i]).scale(0.5 * dt));
            advanced.add(old.withKinematics(drifted.get(i).position(), nextVelocity));
        }
        return new GravityState(nextTime, advanced);
    }

    public static Vec3[] accelerations(List<MassPoint> bodies, GravityConfig config) {
        if (bodies == null || config == null) throw new IllegalArgumentException("bodies and config are required");
        Vec3[] force = new Vec3[bodies.size()];
        for (int i = 0; i < force.length; i++) force[i] = Vec3.ZERO;

        double g = config.gravitationalConstant();
        double eps2 = config.softeningLength() * config.softeningLength();
        for (int i = 0; i < bodies.size(); i++) {
            MassPoint a = bodies.get(i);
            for (int j = i + 1; j < bodies.size(); j++) {
                MassPoint b = bodies.get(j);
                Vec3 delta = b.position().subtract(a.position());
                double r2 = delta.normSquared() + eps2;
                if (r2 == 0.0) {
                    throw new IllegalArgumentException(
                            "coincident point masses require an explicit positive softening length: "
                                    + a.id() + " / " + b.id());
                }
                double inverseR3 = 1.0 / (r2 * Math.sqrt(r2));
                Vec3 pairFactor = delta.scale(g * inverseR3);
                force[i] = force[i].add(pairFactor.scale(a.mass() * b.mass()));
                force[j] = force[j].subtract(pairFactor.scale(a.mass() * b.mass()));
            }
        }

        Vec3[] acceleration = new Vec3[bodies.size()];
        for (int i = 0; i < bodies.size(); i++) {
            acceleration[i] = force[i].scale(1.0 / bodies.get(i).mass());
        }
        return acceleration;
    }
}
