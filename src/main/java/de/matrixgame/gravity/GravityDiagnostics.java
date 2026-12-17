package de.matrixgame.gravity;

import java.util.List;

/** Diagnostic quantities for checking conservation laws in an isolated system. */
public final class GravityDiagnostics {
    private GravityDiagnostics() { }

    public static Summary measure(GravityState state, GravityConfig config) {
        if (state == null || config == null) throw new IllegalArgumentException("state and config are required");
        double mass = 0.0;
        Vec3 weightedPosition = Vec3.ZERO;
        Vec3 momentum = Vec3.ZERO;
        Vec3 angularMomentum = Vec3.ZERO;
        double kinetic = 0.0;
        List<MassPoint> bodies = state.bodies();

        for (MassPoint body : bodies) {
            mass += body.mass();
            weightedPosition = weightedPosition.add(body.position().scale(body.mass()));
            momentum = momentum.add(body.velocity().scale(body.mass()));
            angularMomentum = angularMomentum.add(
                    body.position().cross(body.velocity()).scale(body.mass()));
            kinetic += 0.5 * body.mass() * body.velocity().normSquared();
        }

        double potential = 0.0;
        double eps2 = config.softeningLength() * config.softeningLength();
        for (int i = 0; i < bodies.size(); i++) {
            MassPoint a = bodies.get(i);
            for (int j = i + 1; j < bodies.size(); j++) {
                MassPoint b = bodies.get(j);
                double r2 = a.position().subtract(b.position()).normSquared() + eps2;
                if (r2 == 0.0) {
                    throw new IllegalArgumentException("singular potential for coincident point masses");
                }
                potential -= config.gravitationalConstant() * a.mass() * b.mass() / Math.sqrt(r2);
            }
        }
        return new Summary(mass, weightedPosition.scale(1.0 / mass), momentum,
                angularMomentum, kinetic, potential, kinetic + potential);
    }

    public static final class Summary {
        private final double totalMass;
        private final Vec3 centerOfMass;
        private final Vec3 linearMomentum;
        private final Vec3 angularMomentum;
        private final double kineticEnergy;
        private final double potentialEnergy;
        private final double totalEnergy;

        private Summary(double totalMass, Vec3 centerOfMass, Vec3 linearMomentum,
                        Vec3 angularMomentum, double kineticEnergy,
                        double potentialEnergy, double totalEnergy) {
            this.totalMass = totalMass;
            this.centerOfMass = centerOfMass;
            this.linearMomentum = linearMomentum;
            this.angularMomentum = angularMomentum;
            this.kineticEnergy = kineticEnergy;
            this.potentialEnergy = potentialEnergy;
            this.totalEnergy = totalEnergy;
        }

        public double totalMass() { return totalMass; }
        public Vec3 centerOfMass() { return centerOfMass; }
        public Vec3 linearMomentum() { return linearMomentum; }
        public Vec3 angularMomentum() { return angularMomentum; }
        public double kineticEnergy() { return kineticEnergy; }
        public double potentialEnergy() { return potentialEnergy; }
        public double totalEnergy() { return totalEnergy; }
    }
}
