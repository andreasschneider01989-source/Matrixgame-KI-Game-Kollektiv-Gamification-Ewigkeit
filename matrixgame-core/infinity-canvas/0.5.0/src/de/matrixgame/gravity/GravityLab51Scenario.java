package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MODEL-only 51-core / six-satellite scenario.
 *
 * The 51 coordinates are a geometric overlay. For this first dynamical baseline,
 * their total mass is represented by one central monopole. This avoids silently
 * inventing a binding force to keep 51 independent masses together.
 */
public final class GravityLab51Scenario {
    public static final int MODULE_COUNT = 51;
    public static final int SATELLITE_COUNT = 6;
    public static final double CORE_MASS_ELECTRON_UNITS = 1836.0;
    public static final double CODATA_2022_PROTON_ELECTRON_RATIO = 1836.152673426;
    public static final double RESIDUAL_MASS = CODATA_2022_PROTON_ELECTRON_RATIO
            - CORE_MASS_ELECTRON_UNITS;
    public static final double RESIDUAL_PER_SATELLITE = RESIDUAL_MASS / SATELLITE_COUNT;
    public static final double ORBIT_RADIUS = 2.8;
    public static final double MODULE_EDGE = 0.20;
    public static final double G_MODEL = 1.0;

    private GravityLab51Scenario() { }

    public static GravityState residualBalancedState() {
        return create(RESIDUAL_PER_SATELLITE, ORBIT_RADIUS, 1.0);
    }

    /** Exploratory setting: one electron-mass unit assigned to each satellite. */
    public static GravityState oneElectronMassPerSatelliteState() {
        return create(1.0, ORBIT_RADIUS, 1.0);
    }

    public static GravityState create(double satelliteMass) {
        return create(satelliteMass, ORBIT_RADIUS, 1.0);
    }

    /**
     * Create a seven-body state with user-selectable satellite mass, orbit radius,
     * and circular-speed multiplier. Values use arbitrary MODEL units with G=1.
     */
    public static GravityState create(double satelliteMass, double orbitRadius,
                                      double circularSpeedFactor) {
        if (!Double.isFinite(satelliteMass) || satelliteMass <= 0.0) {
            throw new IllegalArgumentException("satelliteMass must be finite and positive");
        }
        if (!Double.isFinite(orbitRadius) || orbitRadius <= 0.0) {
            throw new IllegalArgumentException("orbitRadius must be finite and positive");
        }
        if (!Double.isFinite(circularSpeedFactor) || circularSpeedFactor <= 0.0) {
            throw new IllegalArgumentException("circularSpeedFactor must be finite and positive");
        }
        double circularSpeed = Math.sqrt(G_MODEL * CORE_MASS_ELECTRON_UNITS / orbitRadius);
        double speed = circularSpeed * circularSpeedFactor;

        List<MassPoint> bodies = new ArrayList<MassPoint>();
        bodies.add(new MassPoint("core-51-modules-monopole", CORE_MASS_ELECTRON_UNITS,
                Vec3.ZERO, Vec3.ZERO));

        // One diametrically opposed pair in each of the XY, YZ and ZX planes.
        // Each pair starts with equal and opposite linear momenta.
        bodies.add(new MassPoint("sat-xy-plus", satelliteMass,
                new Vec3(orbitRadius, 0.0, 0.0), new Vec3(0.0, speed, 0.0)));
        bodies.add(new MassPoint("sat-xy-minus", satelliteMass,
                new Vec3(-orbitRadius, 0.0, 0.0), new Vec3(0.0, -speed, 0.0)));

        bodies.add(new MassPoint("sat-yz-plus", satelliteMass,
                new Vec3(0.0, orbitRadius, 0.0), new Vec3(0.0, 0.0, speed)));
        bodies.add(new MassPoint("sat-yz-minus", satelliteMass,
                new Vec3(0.0, -orbitRadius, 0.0), new Vec3(0.0, 0.0, -speed)));

        bodies.add(new MassPoint("sat-zx-plus", satelliteMass,
                new Vec3(0.0, 0.0, orbitRadius), new Vec3(speed, 0.0, 0.0)));
        bodies.add(new MassPoint("sat-zx-minus", satelliteMass,
                new Vec3(0.0, 0.0, -orbitRadius), new Vec3(-speed, 0.0, 0.0)));
        return new GravityState(0.0, bodies);
    }

    /**
     * 27 inner grid points plus 24 signed permutations of (2,1,0).
     * Coordinates are dimensionless cell-centre locations.
     */
    public static List<Vec3> moduleOffsets(double cellEdge) {
        if (!Double.isFinite(cellEdge) || cellEdge <= 0.0) {
            throw new IllegalArgumentException("cellEdge must be finite and positive");
        }
        List<Vec3> points = new ArrayList<Vec3>(MODULE_COUNT);
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    points.add(new Vec3(x * cellEdge, y * cellEdge, z * cellEdge));
                }
            }
        }

        int[][] permutations = {
            {2, 1, 0}, {2, 0, 1}, {1, 2, 0},
            {1, 0, 2}, {0, 2, 1}, {0, 1, 2}
        };
        for (int[] p : permutations) {
            for (int sx : new int[] {-1, 1}) {
                for (int sy : new int[] {-1, 1}) {
                    int[] signs = {sx, sy, 1};
                    points.add(new Vec3(
                            p[0] == 0 ? 0.0 : p[0] * signs[p[0] == 2 ? 0 : 1] * cellEdge,
                            p[1] == 0 ? 0.0 : p[1] * signs[p[1] == 2 ? 0 : 1] * cellEdge,
                            p[2] == 0 ? 0.0 : p[2] * signs[p[2] == 2 ? 0 : 1] * cellEdge));
                }
            }
        }
        if (points.size() != MODULE_COUNT) {
            throw new IllegalStateException("51-module construction generated " + points.size() + " points");
        }
        return Collections.unmodifiableList(points);
    }

    /** Radius of a sphere with the same volume as 51 cubes of edge cellEdge. */
    public static double equalVolumeSphereRadius(double cellEdge) {
        if (!Double.isFinite(cellEdge) || cellEdge <= 0.0) {
            throw new IllegalArgumentException("cellEdge must be finite and positive");
        }
        return Math.cbrt(153.0 / (4.0 * Math.PI)) * cellEdge;
    }
}
