package de.matrixgame.gravity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Imports the scalar electron-density subset of the Gaussian CUBE volumetric
 * format and converts it into an explicit electron-mass source for separate
 * spatial-mass and Newtonian gravity calculations.
 *
 * SUPPORTED SUBSET:
 * - two comment lines;
 * - positive NATOMS (single scalar dataset);
 * - optional NVAL absent or equal to one;
 * - three regular, possibly non-orthogonal axis vectors;
 * - scalar non-negative electron density at grid points;
 * - one atomic-geometry record with atomic number, nuclear charge and xyz.
 *
 * NOT SUPPORTED:
 * - negative NATOMS / multi-orbital dataset IDs;
 * - NVAL > 1, density gradients, orbital wavefunctions or multiple channels;
 * - signed difference densities (which may contain negative values);
 * - non-uniform or arbitrary-point grids.
 *
 * CUBE files are not perfectly uniform across software. Therefore length and
 * density units are explicit arguments; they are never guessed from comments
 * or axis-count signs. The sign of each axis count is treated only as a unit
 * convention marker and its absolute value is used as the point count.
 *
 * The density must be total electron number density, not |psi|, an orbital
 * amplitude, an electrostatic potential or a density difference. Each grid
 * point becomes an integration contribution using tensor-product trapezoid
 * weights. The resulting m_e * electron-count contributions are expectation
 * mass-source points for a separate Newtonian field calculation.
 */
public final class GaussianCubeElectronDensitySource {
    public static final double BOHR_RADIUS_METERS = 5.29177210544e-11;
    public static final double ANGSTROM_METERS = 1.0e-10;
    public static final double ELECTRON_MASS_KG = 9.1093837139e-31;
    private static final long MAX_GRID_POINTS = 2_000_000L;

    public enum LengthUnit {
        BOHR(BOHR_RADIUS_METERS),
        ANGSTROM(ANGSTROM_METERS),
        METER(1.0);

        private final double metersPerUnit;

        LengthUnit(double metersPerUnit) {
            this.metersPerUnit = metersPerUnit;
        }

        public double metersPerUnit() { return metersPerUnit; }
    }

    public enum DensityUnit {
        ELECTRONS_PER_BOHR_CUBED(1.0 / Math.pow(BOHR_RADIUS_METERS, 3)),
        ELECTRONS_PER_ANGSTROM_CUBED(1.0 / Math.pow(ANGSTROM_METERS, 3)),
        ELECTRONS_PER_CUBIC_METER(1.0);

        private final double electronsPerCubicMeterPerInputUnit;

        DensityUnit(double factor) {
            this.electronsPerCubicMeterPerInputUnit = factor;
        }

        public double electronsPerCubicMeterPerInputUnit() {
            return electronsPerCubicMeterPerInputUnit;
        }
    }

    private GaussianCubeElectronDensitySource() { }

    /**
     * Read a scalar total-electron-density CUBE file.
     *
     * @param input input reader; ownership remains with the caller
     * @param lengthUnit explicit length unit for origin, atom coordinates and axes
     * @param densityUnit explicit volumetric electron-density unit
     * @param expectedElectronCount expected integral, or NaN to skip this check
     * @param relativeTolerance allowed relative error when expected count is finite
     */
    public static GridResult read(Reader input,
                                  LengthUnit lengthUnit,
                                  DensityUnit densityUnit,
                                  double expectedElectronCount,
                                  double relativeTolerance) throws IOException {
        if (input == null || lengthUnit == null || densityUnit == null) {
            throw new IllegalArgumentException("input and explicit units are required");
        }
        if (!Double.isNaN(expectedElectronCount)
                && (!Double.isFinite(expectedElectronCount) || expectedElectronCount <= 0.0)) {
            throw new IllegalArgumentException("expectedElectronCount must be positive or NaN");
        }
        if (!Double.isFinite(relativeTolerance) || relativeTolerance < 0.0) {
            throw new IllegalArgumentException("relativeTolerance must be finite and non-negative");
        }

        BufferedReader reader = input instanceof BufferedReader
                ? (BufferedReader) input : new BufferedReader(input);
        String comment1 = requireLine(reader, "comment line 1");
        String comment2 = requireLine(reader, "comment line 2");
        String[] header = tokens(requireLine(reader, "atom/origin header"));
        if (header.length != 4 && header.length != 5) {
            throw new IOException("CUBE atom/origin header must contain NATOMS, origin xyz, and optional NVAL");
        }

        int signedAtomCount = parseInt(header[0], "NATOMS");
        if (signedAtomCount <= 0) {
            throw new IOException("Only positive NATOMS single-scalar density CUBE files are supported");
        }
        if (signedAtomCount > 10000) {
            throw new IOException("CUBE atom count exceeds the supported safety limit");
        }
        int nval = header.length == 5 ? parseInt(header[4], "NVAL") : 1;
        if (nval != 1) {
            throw new IOException("Only scalar CUBE data with NVAL=1 are supported");
        }

        Vec3 origin = parseVector(header, 1, lengthUnit.metersPerUnit(), "grid origin");
        AxisLine xAxis = parseAxis(requireLine(reader, "X axis"), "X axis", lengthUnit);
        AxisLine yAxis = parseAxis(requireLine(reader, "Y axis"), "Y axis", lengthUnit);
        AxisLine zAxis = parseAxis(requireLine(reader, "Z axis"), "Z axis", lengthUnit);
        if (xAxis.unitSign != yAxis.unitSign || xAxis.unitSign != zAxis.unitSign) {
            throw new IOException("Mixed positive/negative CUBE axis-count unit flags are not supported");
        }

        if (xAxis.count < 2 || yAxis.count < 2 || zAxis.count < 2) {
            throw new IOException("Each CUBE grid dimension must contain at least two points");
        }
        long pointCountLong;
        try {
            pointCountLong = Math.multiplyExact(
                    Math.multiplyExact((long) xAxis.count, (long) yAxis.count),
                    (long) zAxis.count);
        } catch (ArithmeticException exception) {
            throw new IOException("CUBE grid point count overflows a 64-bit integer", exception);
        }
        if (pointCountLong > MAX_GRID_POINTS) {
            throw new IOException("CUBE grid has " + pointCountLong
                    + " points; configured safety limit is " + MAX_GRID_POINTS);
        }
        int pointCount = (int) pointCountLong;

        List<Atom> atoms = new ArrayList<Atom>(signedAtomCount);
        for (int atomIndex = 0; atomIndex < signedAtomCount; atomIndex++) {
            String[] atomTokens = tokens(requireLine(reader, "atom record " + atomIndex));
            if (atomTokens.length != 5) {
                throw new IOException("Atom record " + atomIndex
                        + " must contain atomic number, nuclear charge and xyz");
            }
            int atomicNumber = parseInt(atomTokens[0], "atom atomic number");
            double nuclearCharge = parseDouble(atomTokens[1], "atom nuclear charge");
            if (atomicNumber < 1 || atomicNumber > 118 || !Double.isFinite(nuclearCharge)) {
                throw new IOException("Invalid atom identity in record " + atomIndex);
            }
            Vec3 position = new Vec3(
                    parseDouble(atomTokens[2], "atom x") * lengthUnit.metersPerUnit(),
                    parseDouble(atomTokens[3], "atom y") * lengthUnit.metersPerUnit(),
                    parseDouble(atomTokens[4], "atom z") * lengthUnit.metersPerUnit());
            atoms.add(new Atom(atomicNumber, nuclearCharge, position));
        }

        double[] densityValues = new double[pointCount];
        int valuesRead = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            String[] valueTokens = tokens(trimmed);
            for (String token : valueTokens) {
                if (valuesRead >= pointCount) {
                    throw new IOException("CUBE contains more scalar density values than grid points");
                }
                densityValues[valuesRead] = parseDouble(token, "density value " + valuesRead);
                valuesRead++;
            }
        }
        if (valuesRead != pointCount) {
            throw new IOException("CUBE scalar count mismatch: expected " + pointCount
                    + " values but read " + valuesRead);
        }

        double maximumAbsoluteDensity = 0.0;
        double minimumDensity = Double.POSITIVE_INFINITY;
        double maximumDensity = Double.NEGATIVE_INFINITY;
        for (double value : densityValues) {
            if (!Double.isFinite(value)) {
                throw new IOException("CUBE density contains a non-finite scalar");
            }
            maximumAbsoluteDensity = Math.max(maximumAbsoluteDensity, Math.abs(value));
            minimumDensity = Math.min(minimumDensity, value);
            maximumDensity = Math.max(maximumDensity, value);
        }
        double negativeTolerance = Math.max(1e-300, maximumAbsoluteDensity * 1e-12);
        int clampedTinyNegativeValues = 0;
        for (int i = 0; i < densityValues.length; i++) {
            if (densityValues[i] < -negativeTolerance) {
                throw new IOException("CUBE contains negative density at scalar index " + i
                        + "; signed difference-density files are not accepted as total density");
            }
            if (densityValues[i] < 0.0) {
                densityValues[i] = 0.0;
                clampedTinyNegativeValues++;
            }
        }

        Vec3 axisX = xAxis.vector;
        Vec3 axisY = yAxis.vector;
        Vec3 axisZ = zAxis.vector;
        double cellVolume = Math.abs(axisX.dot(axisY.cross(axisZ)));
        if (!Double.isFinite(cellVolume) || cellVolume <= 0.0) {
            throw new IOException("CUBE axis vectors have zero or non-finite cell volume");
        }

        List<MassPoint> sources = new ArrayList<MassPoint>(Math.min(pointCount, 65536));
        double totalElectrons = 0.0;
        double weightedX = 0.0;
        double weightedY = 0.0;
        double weightedZ = 0.0;
        double weightedXX = 0.0;
        double weightedYY = 0.0;
        double weightedZZ = 0.0;
        double weightedXY = 0.0;
        double weightedXZ = 0.0;
        double weightedYZ = 0.0;
        double densityScale = densityUnit.electronsPerCubicMeterPerInputUnit();
        int sourceIndex = 0;

        for (int ix = 0; ix < xAxis.count; ix++) {
            double wx = (ix == 0 || ix == xAxis.count - 1) ? 0.5 : 1.0;
            for (int iy = 0; iy < yAxis.count; iy++) {
                double wy = (iy == 0 || iy == yAxis.count - 1) ? 0.5 : 1.0;
                for (int iz = 0; iz < zAxis.count; iz++) {
                    double wz = (iz == 0 || iz == zAxis.count - 1) ? 0.5 : 1.0;
                    int flatIndex = (ix * yAxis.count + iy) * zAxis.count + iz;
                    double electronContribution = densityValues[flatIndex]
                            * densityScale * cellVolume * wx * wy * wz;
                    if (!(electronContribution >= 0.0)
                            || !Double.isFinite(electronContribution)) {
                        throw new ArithmeticException("Invalid integrated electron contribution at " + flatIndex);
                    }
                    if (electronContribution == 0.0) continue;

                    Vec3 position = origin.add(axisX.scale(ix))
                            .add(axisY.scale(iy)).add(axisZ.scale(iz));
                    totalElectrons += electronContribution;
                    weightedX += electronContribution * position.x();
                    weightedY += electronContribution * position.y();
                    weightedZ += electronContribution * position.z();
                    weightedXX += electronContribution * position.x() * position.x();
                    weightedYY += electronContribution * position.y() * position.y();
                    weightedZZ += electronContribution * position.z() * position.z();
                    weightedXY += electronContribution * position.x() * position.y();
                    weightedXZ += electronContribution * position.x() * position.z();
                    weightedYZ += electronContribution * position.y() * position.z();

                    double mass = ELECTRON_MASS_KG * electronContribution;
                    sources.add(new MassPoint(
                            "cube-density-" + String.format(java.util.Locale.ROOT, "%09d", sourceIndex++),
                            mass, position, Vec3.ZERO));
                }
            }
        }
        if (!(totalElectrons > 0.0) || !Double.isFinite(totalElectrons)) {
            throw new IOException("CUBE density integrates to no finite positive electron count");
        }

        if (Double.isFinite(expectedElectronCount)) {
            double relativeError = Math.abs(totalElectrons - expectedElectronCount)
                    / expectedElectronCount;
            if (relativeError > relativeTolerance) {
                throw new IOException("Integrated electron count " + totalElectrons
                        + " differs from expected " + expectedElectronCount
                        + " by relative error " + relativeError
                        + " (tolerance " + relativeTolerance + ")");
            }
        }

        Vec3 centerOfMass = new Vec3(
                weightedX / totalElectrons,
                weightedY / totalElectrons,
                weightedZ / totalElectrons);
        double momentXX = weightedXX / totalElectrons - centerOfMass.x() * centerOfMass.x();
        double momentYY = weightedYY / totalElectrons - centerOfMass.y() * centerOfMass.y();
        double momentZZ = weightedZZ / totalElectrons - centerOfMass.z() * centerOfMass.z();
        double momentXY = weightedXY / totalElectrons - centerOfMass.x() * centerOfMass.y();
        double momentXZ = weightedXZ / totalElectrons - centerOfMass.x() * centerOfMass.z();
        double momentYZ = weightedYZ / totalElectrons - centerOfMass.y() * centerOfMass.z();

        return new GridResult(comment1, comment2, lengthUnit, densityUnit,
                xAxis.count, yAxis.count, zAxis.count, origin, axisX, axisY, axisZ,
                cellVolume, atoms, sources, totalElectrons,
                ELECTRON_MASS_KG * totalElectrons, centerOfMass,
                momentXX, momentYY, momentZZ, momentXY, momentXZ, momentYZ,
                minimumDensity, maximumDensity, clampedTinyNegativeValues);
    }

    private static AxisLine parseAxis(String line, String label, LengthUnit unit)
            throws IOException {
        String[] parts = tokens(line);
        if (parts.length != 4) {
            throw new IOException(label + " must contain a signed count and a 3-vector");
        }
        int signedCount = parseInt(parts[0], label + " point count");
        if (signedCount == 0 || signedCount == Integer.MIN_VALUE) {
            throw new IOException(label + " point count must be non-zero");
        }
        int count = Math.abs(signedCount);
        Vec3 vector = new Vec3(
                parseDouble(parts[1], label + " vector x") * unit.metersPerUnit(),
                parseDouble(parts[2], label + " vector y") * unit.metersPerUnit(),
                parseDouble(parts[3], label + " vector z") * unit.metersPerUnit());
        return new AxisLine(count, signedCount > 0 ? 1 : -1, vector);
    }

    private static Vec3 parseVector(String[] tokens, int offset,
                                    double scale, String label) throws IOException {
        return new Vec3(
                parseDouble(tokens[offset], label + " x") * scale,
                parseDouble(tokens[offset + 1], label + " y") * scale,
                parseDouble(tokens[offset + 2], label + " z") * scale);
    }

    private static String requireLine(BufferedReader reader, String label) throws IOException {
        String line = reader.readLine();
        if (line == null) throw new IOException("Missing " + label);
        return line;
    }

    private static String[] tokens(String line) {
        String trimmed = line.trim();
        return trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
    }

    private static int parseInt(String token, String label) throws IOException {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid integer for " + label + ": " + token, exception);
        }
    }

    private static double parseDouble(String token, String label) throws IOException {
        try {
            double value = Double.parseDouble(token.replace('D', 'E').replace('d', 'e'));
            if (!Double.isFinite(value)) throw new NumberFormatException("not finite");
            return value;
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid floating-point value for " + label + ": " + token, exception);
        }
    }

    private static final class AxisLine {
        private final int count;
        private final int unitSign;
        private final Vec3 vector;

        private AxisLine(int count, int unitSign, Vec3 vector) {
            this.count = count;
            this.unitSign = unitSign;
            this.vector = vector;
        }
    }

    public static final class Atom {
        private final int atomicNumber;
        private final double nuclearCharge;
        private final Vec3 positionMeters;

        private Atom(int atomicNumber, double nuclearCharge, Vec3 positionMeters) {
            this.atomicNumber = atomicNumber;
            this.nuclearCharge = nuclearCharge;
            this.positionMeters = positionMeters;
        }

        public int atomicNumber() { return atomicNumber; }
        public double nuclearCharge() { return nuclearCharge; }
        public Vec3 positionMeters() { return positionMeters; }
    }

    public static final class GridResult {
        private final String comment1;
        private final String comment2;
        private final LengthUnit lengthUnit;
        private final DensityUnit densityUnit;
        private final int nx;
        private final int ny;
        private final int nz;
        private final Vec3 originMeters;
        private final Vec3 axisXMeters;
        private final Vec3 axisYMeters;
        private final Vec3 axisZMeters;
        private final double cellVolumeMetersCubed;
        private final List<Atom> atoms;
        private final List<MassPoint> massPoints;
        private final double integratedElectronCount;
        private final double representedElectronMassKg;
        private final Vec3 centerOfMassMeters;
        private final double secondMomentXXMetersSquared;
        private final double secondMomentYYMetersSquared;
        private final double secondMomentZZMetersSquared;
        private final double secondMomentXYMetersSquared;
        private final double secondMomentXZMetersSquared;
        private final double secondMomentYZMetersSquared;
        private final double minimumInputDensity;
        private final double maximumInputDensity;
        private final int clampedTinyNegativeValues;

        private GridResult(String comment1, String comment2,
                           LengthUnit lengthUnit, DensityUnit densityUnit,
                           int nx, int ny, int nz, Vec3 originMeters,
                           Vec3 axisXMeters, Vec3 axisYMeters, Vec3 axisZMeters,
                           double cellVolumeMetersCubed, List<Atom> atoms,
                           List<MassPoint> massPoints, double integratedElectronCount,
                           double representedElectronMassKg, Vec3 centerOfMassMeters,
                           double secondMomentXXMetersSquared, double secondMomentYYMetersSquared,
                           double secondMomentZZMetersSquared, double secondMomentXYMetersSquared,
                           double secondMomentXZMetersSquared, double secondMomentYZMetersSquared,
                           double minimumInputDensity, double maximumInputDensity,
                           int clampedTinyNegativeValues) {
            this.comment1 = comment1;
            this.comment2 = comment2;
            this.lengthUnit = lengthUnit;
            this.densityUnit = densityUnit;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
            this.originMeters = originMeters;
            this.axisXMeters = axisXMeters;
            this.axisYMeters = axisYMeters;
            this.axisZMeters = axisZMeters;
            this.cellVolumeMetersCubed = cellVolumeMetersCubed;
            this.atoms = Collections.unmodifiableList(new ArrayList<Atom>(atoms));
            this.massPoints = Collections.unmodifiableList(new ArrayList<MassPoint>(massPoints));
            this.integratedElectronCount = integratedElectronCount;
            this.representedElectronMassKg = representedElectronMassKg;
            this.centerOfMassMeters = centerOfMassMeters;
            this.secondMomentXXMetersSquared = secondMomentXXMetersSquared;
            this.secondMomentYYMetersSquared = secondMomentYYMetersSquared;
            this.secondMomentZZMetersSquared = secondMomentZZMetersSquared;
            this.secondMomentXYMetersSquared = secondMomentXYMetersSquared;
            this.secondMomentXZMetersSquared = secondMomentXZMetersSquared;
            this.secondMomentYZMetersSquared = secondMomentYZMetersSquared;
            this.minimumInputDensity = minimumInputDensity;
            this.maximumInputDensity = maximumInputDensity;
            this.clampedTinyNegativeValues = clampedTinyNegativeValues;
        }

        public String comment1() { return comment1; }
        public String comment2() { return comment2; }
        public LengthUnit lengthUnit() { return lengthUnit; }
        public DensityUnit densityUnit() { return densityUnit; }
        public int nx() { return nx; }
        public int ny() { return ny; }
        public int nz() { return nz; }
        public long gridPointCount() { return (long) nx * ny * nz; }
        public Vec3 originMeters() { return originMeters; }
        public Vec3 axisXMeters() { return axisXMeters; }
        public Vec3 axisYMeters() { return axisYMeters; }
        public Vec3 axisZMeters() { return axisZMeters; }
        public double cellVolumeMetersCubed() { return cellVolumeMetersCubed; }
        public List<Atom> atoms() { return atoms; }
        public List<MassPoint> massPoints() { return massPoints; }
        public int occupiedSourcePointCount() { return massPoints.size(); }
        public double integratedElectronCount() { return integratedElectronCount; }
        public double representedElectronMassKg() { return representedElectronMassKg; }
        public Vec3 centerOfMassMeters() { return centerOfMassMeters; }
        public double secondMomentXXMetersSquared() { return secondMomentXXMetersSquared; }
        public double secondMomentYYMetersSquared() { return secondMomentYYMetersSquared; }
        public double secondMomentZZMetersSquared() { return secondMomentZZMetersSquared; }
        public double secondMomentXYMetersSquared() { return secondMomentXYMetersSquared; }
        public double secondMomentXZMetersSquared() { return secondMomentXZMetersSquared; }
        public double secondMomentYZMetersSquared() { return secondMomentYZMetersSquared; }
        public double minimumInputDensity() { return minimumInputDensity; }
        public double maximumInputDensity() { return maximumInputDensity; }
        public int clampedTinyNegativeValues() { return clampedTinyNegativeValues; }
    }
}
