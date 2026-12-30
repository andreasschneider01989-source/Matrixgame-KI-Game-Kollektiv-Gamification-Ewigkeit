package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converts analytic hydrogenic one-electron orbital probability densities into
 * a finite voxel mass source for separate spatial-mass and gravity experiments.
 *
 * PHYSICS BOUNDARY:
 * - The input is a quantum-mechanical probability density |psi|^2.
 * - The radial functions are hydrogenic Coulomb eigenfunctions using the
 *   infinite-nuclear-mass approximation (reduced mass mu ~= electron mass).
 * - The represented electron mass density is m_e |psi|^2.
 * - This class does not derive orbitals from Newtonian gravity and is not a
 *   multi-electron iron-atom solver. In particular, Z=26 here would be a
 *   one-electron hydrogen-like ion approximation, not neutral iron.
 *
 * CODATA 2022 values used:
 * a0 = 5.29177210544e-11 m; m_e = 9.1093837139e-31 kg.
 */
public final class HydrogenicOrbitalMassSource {
    public static final double BOHR_RADIUS_METERS = 5.29177210544e-11;
    public static final double ELECTRON_MASS_KG = 9.1093837139e-31;

    public enum Orbital {
        ONE_S(1, 0, AngularShape.S),
        TWO_S(2, 0, AngularShape.S),
        THREE_D_Z2(3, 2, AngularShape.D_Z2),
        THREE_D_XZ(3, 2, AngularShape.D_XZ),
        THREE_D_YZ(3, 2, AngularShape.D_YZ),
        THREE_D_X2_MINUS_Y2(3, 2, AngularShape.D_X2_MINUS_Y2),
        THREE_D_XY(3, 2, AngularShape.D_XY);

        private final int n;
        private final int l;
        private final AngularShape angularShape;

        Orbital(int n, int l, AngularShape angularShape) {
            this.n = n;
            this.l = l;
            this.angularShape = angularShape;
        }

        public int principalQuantumNumber() { return n; }
        public int angularMomentumQuantumNumber() { return l; }
        public String spectroscopicLabel() {
            String letter = l == 0 ? "s" : "d";
            return n + letter + (l == 0 ? "" : "_" + angularShape.name().toLowerCase());
        }
    }

    private enum AngularShape {
        S, D_Z2, D_XZ, D_YZ, D_X2_MINUS_Y2, D_XY
    }

    private final Orbital orbital;
    private final double nuclearChargeZ;
    private final double bohrRadiusMeters;
    private final double electronMassKg;

    public HydrogenicOrbitalMassSource(Orbital orbital, double nuclearChargeZ) {
        this(orbital, nuclearChargeZ, BOHR_RADIUS_METERS, ELECTRON_MASS_KG);
    }

    public HydrogenicOrbitalMassSource(Orbital orbital, double nuclearChargeZ,
                                       double bohrRadiusMeters, double electronMassKg) {
        if (orbital == null) throw new IllegalArgumentException("orbital is required");
        requirePositive(nuclearChargeZ, "nuclearChargeZ");
        requirePositive(bohrRadiusMeters, "bohrRadiusMeters");
        requirePositive(electronMassKg, "electronMassKg");
        if (nuclearChargeZ > 100.0) {
            throw new IllegalArgumentException("nuclearChargeZ above 100 is outside this reference model");
        }
        this.orbital = orbital;
        this.nuclearChargeZ = nuclearChargeZ;
        this.bohrRadiusMeters = bohrRadiusMeters;
        this.electronMassKg = electronMassKg;
    }

    public Orbital orbital() { return orbital; }
    public double nuclearChargeZ() { return nuclearChargeZ; }
    public double bohrRadiusMeters() { return bohrRadiusMeters; }
    public double electronMassKg() { return electronMassKg; }
    public String modelDescription() {
        return "Hydrogenic one-electron Coulomb orbital; infinite-nuclear-mass "
                + "approximation; Z=" + nuclearChargeZ
                + "; not a many-electron atomic-structure calculation.";
    }

    /** Normalized radial wavefunction R_nl(r), with units m^(-3/2). */
    public double radialWavefunction(double radiusMeters) {
        if (!Double.isFinite(radiusMeters) || radiusMeters < 0.0) {
            throw new IllegalArgumentException("radiusMeters must be finite and non-negative");
        }
        double rho = nuclearChargeZ * radiusMeters / bohrRadiusMeters;
        double scale = Math.pow(nuclearChargeZ / bohrRadiusMeters, 1.5);
        switch (orbital) {
            case ONE_S:
                return 2.0 * scale * Math.exp(-rho);
            case TWO_S:
                return scale / (2.0 * Math.sqrt(2.0))
                        * (2.0 - rho) * Math.exp(-0.5 * rho);
            case THREE_D_Z2:
            case THREE_D_XZ:
            case THREE_D_YZ:
            case THREE_D_X2_MINUS_Y2:
            case THREE_D_XY:
                return 4.0 / (81.0 * Math.sqrt(30.0))
                        * scale * rho * rho * Math.exp(-rho / 3.0);
            default:
                throw new IllegalStateException("Unsupported hydrogenic orbital " + orbital);
        }
    }

    /** Real-valued normalized representative wavefunction psi(x,y,z), in m^(-3/2). */
    public double wavefunction(Vec3 positionMeters) {
        if (positionMeters == null) throw new IllegalArgumentException("position is required");
        double radius = positionMeters.norm();
        double radial = radialWavefunction(radius);
        return radial * angularWavefunction(positionMeters, radius);
    }

    /** Born probability density |psi|^2, in m^(-3). */
    public double probabilityDensity(Vec3 positionMeters) {
        double psi = wavefunction(positionMeters);
        return psi * psi;
    }

    /** Radial probability density R_nl(r)^2 r^2, in m^(-1). */
    public double radialProbabilityDensity(double radiusMeters) {
        double radial = radialWavefunction(radiusMeters);
        return radial * radial * radiusMeters * radiusMeters;
    }

    /**
     * Integrate the radial probability by composite Simpson quadrature.
     * The angular spherical harmonic is normalized separately to unity.
     */
    public double integrateRadialProbability(double cutoffBohrRadii, int intervals) {
        requirePositive(cutoffBohrRadii, "cutoffBohrRadii");
        if (intervals < 2 || (intervals & 1) != 0) {
            throw new IllegalArgumentException("Simpson intervals must be even and at least 2");
        }
        double maximumRadius = cutoffBohrRadii * bohrRadiusMeters / nuclearChargeZ;
        double step = maximumRadius / intervals;
        double sum = radialProbabilityDensity(0.0)
                + radialProbabilityDensity(maximumRadius);
        for (int i = 1; i < intervals; i++) {
            double value = radialProbabilityDensity(i * step);
            sum += (i % 2 == 0 ? 2.0 : 4.0) * value;
        }
        return sum * step / 3.0;
    }

    /**
     * Discretize the probability density on a cell-centred cubic grid.
     * Each voxel becomes a positive point mass m_e * |psi|^2 * voxelVolume.
     * The grid is deliberately NOT renormalized: capturedProbability and the
     * unrepresented tail are returned explicitly, so truncation is auditable.
     */
    public GridResult discretize(int resolution, double halfExtentBohrRadii) {
        if (resolution < 8 || resolution > 128) {
            throw new IllegalArgumentException("resolution must be between 8 and 128");
        }
        requirePositive(halfExtentBohrRadii, "halfExtentBohrRadii");
        double halfExtent = halfExtentBohrRadii * bohrRadiusMeters / nuclearChargeZ;
        double spacing = 2.0 * halfExtent / resolution;
        double voxelVolume = spacing * spacing * spacing;
        List<MassPoint> sources = new ArrayList<MassPoint>();
        double capturedProbability = 0.0;
        double weightedX = 0.0;
        double weightedY = 0.0;
        double weightedZ = 0.0;
        double momentXX = 0.0;
        double momentYY = 0.0;
        double momentZZ = 0.0;
        double momentXY = 0.0;
        double momentXZ = 0.0;
        double momentYZ = 0.0;
        int sourceIndex = 0;

        for (int ix = 0; ix < resolution; ix++) {
            double x = -halfExtent + (ix + 0.5) * spacing;
            for (int iy = 0; iy < resolution; iy++) {
                double y = -halfExtent + (iy + 0.5) * spacing;
                for (int iz = 0; iz < resolution; iz++) {
                    double z = -halfExtent + (iz + 0.5) * spacing;
                    Vec3 position = new Vec3(x, y, z);
                    double probability = probabilityDensity(position) * voxelVolume;
                    if (!(probability > 0.0)) continue;
                    if (!Double.isFinite(probability)) {
                        throw new ArithmeticException("non-finite probability contribution in voxel grid");
                    }
                    capturedProbability += probability;
                    weightedX += probability * x;
                    weightedY += probability * y;
                    weightedZ += probability * z;
                    momentXX += probability * x * x;
                    momentYY += probability * y * y;
                    momentZZ += probability * z * z;
                    momentXY += probability * x * y;
                    momentXZ += probability * x * z;
                    momentYZ += probability * y * z;
                    double pointMass = electronMassKg * probability;
                    if (pointMass > 0.0) {
                        sources.add(new MassPoint(
                                "orbital-" + orbital.name().toLowerCase() + "-"
                                        + String.format(java.util.Locale.ROOT, "%07d", sourceIndex++),
                                pointMass, position, Vec3.ZERO));
                    }
                }
            }
        }
        if (!(capturedProbability > 0.0) || !Double.isFinite(capturedProbability)) {
            throw new ArithmeticException("voxel grid captured no finite probability mass");
        }

        Vec3 centerOfMass = new Vec3(
                weightedX / capturedProbability,
                weightedY / capturedProbability,
                weightedZ / capturedProbability);
        double capturedElectronMass = electronMassKg * capturedProbability;
        return new GridResult(orbital, nuclearChargeZ, resolution,
                halfExtentBohrRadii, voxelVolume, capturedProbability,
                capturedElectronMass, centerOfMass, sources,
                momentXX / capturedProbability, momentYY / capturedProbability,
                momentZZ / capturedProbability, momentXY / capturedProbability,
                momentXZ / capturedProbability, momentYZ / capturedProbability,
                bohrRadiusMeters);
    }

    private double angularWavefunction(Vec3 p, double radius) {
        if (orbital.angularMomentumQuantumNumber() == 0) {
            return 1.0 / Math.sqrt(4.0 * Math.PI);
        }
        if (radius == 0.0) return 0.0;
        double inverseRadiusSquared = 1.0 / (radius * radius);
        switch (orbital.angularShape) {
            case D_Z2:
                return Math.sqrt(5.0 / (16.0 * Math.PI))
                        * (3.0 * p.z() * p.z() * inverseRadiusSquared - 1.0);
            case D_XZ:
                return Math.sqrt(15.0 / (4.0 * Math.PI))
                        * p.x() * p.z() * inverseRadiusSquared;
            case D_YZ:
                return Math.sqrt(15.0 / (4.0 * Math.PI))
                        * p.y() * p.z() * inverseRadiusSquared;
            case D_X2_MINUS_Y2:
                return Math.sqrt(15.0 / (16.0 * Math.PI))
                        * (p.x() * p.x() - p.y() * p.y()) * inverseRadiusSquared;
            case D_XY:
                return Math.sqrt(15.0 / (4.0 * Math.PI))
                        * p.x() * p.y() * inverseRadiusSquared;
            default:
                throw new IllegalStateException("Unsupported angular shape " + orbital.angularShape);
        }
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }

    public static final class GridResult {
        private final Orbital orbital;
        private final double nuclearChargeZ;
        private final int resolution;
        private final double halfExtentBohrRadii;
        private final double voxelVolume;
        private final double capturedProbability;
        private final double representedElectronMassKg;
        private final Vec3 centerOfMassMeters;
        private final List<MassPoint> sources;
        private final double momentXX;
        private final double momentYY;
        private final double momentZZ;
        private final double momentXY;
        private final double momentXZ;
        private final double momentYZ;
        private final double bohrRadiusMeters;

        private GridResult(Orbital orbital, double nuclearChargeZ, int resolution,
                           double halfExtentBohrRadii, double voxelVolume,
                           double capturedProbability, double representedElectronMassKg,
                           Vec3 centerOfMassMeters, List<MassPoint> sources,
                           double momentXX, double momentYY, double momentZZ,
                           double momentXY, double momentXZ, double momentYZ,
                           double bohrRadiusMeters) {
            this.orbital = orbital;
            this.nuclearChargeZ = nuclearChargeZ;
            this.resolution = resolution;
            this.halfExtentBohrRadii = halfExtentBohrRadii;
            this.voxelVolume = voxelVolume;
            this.capturedProbability = capturedProbability;
            this.representedElectronMassKg = representedElectronMassKg;
            this.centerOfMassMeters = centerOfMassMeters;
            this.sources = Collections.unmodifiableList(new ArrayList<MassPoint>(sources));
            this.momentXX = momentXX / (bohrRadiusMeters * bohrRadiusMeters);
            this.momentYY = momentYY / (bohrRadiusMeters * bohrRadiusMeters);
            this.momentZZ = momentZZ / (bohrRadiusMeters * bohrRadiusMeters);
            this.momentXY = momentXY / (bohrRadiusMeters * bohrRadiusMeters);
            this.momentXZ = momentXZ / (bohrRadiusMeters * bohrRadiusMeters);
            this.momentYZ = momentYZ / (bohrRadiusMeters * bohrRadiusMeters);
            this.bohrRadiusMeters = bohrRadiusMeters;
        }

        public Orbital orbital() { return orbital; }
        public double nuclearChargeZ() { return nuclearChargeZ; }
        public int resolution() { return resolution; }
        public double halfExtentBohrRadii() { return halfExtentBohrRadii; }
        public double voxelVolumeMetersCubed() { return voxelVolume; }
        public double capturedProbability() { return capturedProbability; }
        public double omittedProbability() { return Math.max(0.0, 1.0 - capturedProbability); }
        public double representedElectronMassKg() { return representedElectronMassKg; }
        public Vec3 centerOfMassMeters() { return centerOfMassMeters; }
        public List<MassPoint> massPoints() { return sources; }
        public int voxelCount() { return sources.size(); }
        public double secondMomentXXBohrSquared() { return momentXX; }
        public double secondMomentYYBohrSquared() { return momentYY; }
        public double secondMomentZZBohrSquared() { return momentZZ; }
        public double secondMomentXYBohrSquared() { return momentXY; }
        public double secondMomentXZBohrSquared() { return momentXZ; }
        public double secondMomentYZBohrSquared() { return momentYZ; }
        public double bohrRadiusMeters() { return bohrRadiusMeters; }
    }
}
