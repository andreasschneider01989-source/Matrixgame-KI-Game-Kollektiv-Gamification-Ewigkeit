package ordner1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dependency-free reference-frame catalogue for Infinity Canvas 0.5.0.
 * Vectors retain their origin/axes identifier and epoch; incompatible vectors
 * cannot be silently added. Full ephemeris transformations remain future work.
 */
public final class CosmicReferenceFrameModel {
    public static final String VERSION = "0.1.0";
    public static final double SPEED_OF_LIGHT_KM_S = 299792.458;
    public static final double EARTH_OMEGA_RAD_S = 7.2921150e-5;
    public static final double WGS84_SEMI_MAJOR_AXIS_M = 6378137.0;
    public static final double WGS84_ECCENTRICITY_SQUARED = 0.0066943799901413165;

    // Public UNGEGN city reference coordinates, not a private observer position.
    public static final double DARMSTADT_LATITUDE_DEG = 49.87055556;
    public static final double DARMSTADT_LONGITUDE_DEG = 8.649444444;
    public static final double DARMSTADT_ASSUMED_HEIGHT_M = 0.0;

    public static final double EARTH_EQUATORIAL_ROTATION_KM_S = earthSurfaceRotationSpeedKmS(0.0, 0.0);
    public static final double DARMSTADT_SURFACE_ROTATION_KM_S =
            earthSurfaceRotationSpeedKmS(DARMSTADT_LATITUDE_DEG, DARMSTADT_ASSUMED_HEIGHT_M);

    // NASA Earth Fact Sheet: mean heliocentric orbital speed and range.
    public static final double EARTH_ORBIT_MEAN_KM_S = 29.78;
    public static final double EARTH_ORBIT_MIN_KM_S = 29.29;
    public static final double EARTH_ORBIT_MAX_KM_S = 30.29;

    // Gaia DR3 2026 paper: local Milky Way kinematic estimates.
    public static final double GALACTIC_V0_KM_S = 228.0;
    public static final double GALACTIC_V0_UNCERTAINTY_KM_S = 4.0;
    public static final double GALACTIC_VC_KM_S = 234.0;
    public static final double GALACTIC_VC_UNCERTAINTY_KM_S = 4.0;
    public static final double SOLAR_U_KM_S = 10.5;
    public static final double SOLAR_V_KM_S = 14.5;
    public static final double SOLAR_W_KM_S = 7.33;

    // Planck/PDG CMB dipole value, expressed in Galactic longitude/latitude.
    public static final double SSB_CMB_SPEED_KM_S = 369.82;
    public static final double SSB_CMB_UNCERTAINTY_KM_S = 0.11;
    public static final double SSB_CMB_GALACTIC_LONGITUDE_DEG = 264.021;
    public static final double SSB_CMB_GALACTIC_LATITUDE_DEG = 48.253;

    private CosmicReferenceFrameModel() { }

    /** WGS84 surface speed from Earth rotation; height is ellipsoidal metres. */
    public static double earthSurfaceRotationSpeedKmS(double geodeticLatitudeDeg, double heightM) {
        if (!finite(geodeticLatitudeDeg) || geodeticLatitudeDeg < -90.0 || geodeticLatitudeDeg > 90.0)
            throw new IllegalArgumentException("Latitude must be within [-90, 90] degrees.");
        if (!finite(heightM) || heightM <= -WGS84_SEMI_MAJOR_AXIS_M)
            throw new IllegalArgumentException("Height is outside the supported range.");
        double latitude = Math.toRadians(geodeticLatitudeDeg);
        double sin = Math.sin(latitude);
        double primeVerticalRadius = WGS84_SEMI_MAJOR_AXIS_M
                / Math.sqrt(1.0 - WGS84_ECCENTRICITY_SQUARED * sin * sin);
        double distanceToRotationAxis = (primeVerticalRadius + heightM) * Math.cos(latitude);
        return Math.abs(EARTH_OMEGA_RAD_S * distanceToRotationAxis) / 1000.0;
    }

    /** Vector components in km/s, tied to a declared coordinate frame and epoch. */
    public static final class VelocityVector {
        public final double xKmS, yKmS, zKmS;
        public final String coordinateFrameId, epoch;

        public VelocityVector(double xKmS, double yKmS, double zKmS,
                String coordinateFrameId, String epoch) {
            if (!finite(xKmS) || !finite(yKmS) || !finite(zKmS))
                throw new IllegalArgumentException("Vector components must be finite.");
            if (coordinateFrameId == null || coordinateFrameId.trim().isEmpty())
                throw new IllegalArgumentException("Coordinate frame identifier is required.");
            if (epoch == null || epoch.trim().isEmpty())
                throw new IllegalArgumentException("Epoch is required.");
            this.xKmS = xKmS;
            this.yKmS = yKmS;
            this.zKmS = zKmS;
            this.coordinateFrameId = coordinateFrameId;
            this.epoch = epoch;
        }

        public double magnitudeKmS() {
            return Math.sqrt(xKmS * xKmS + yKmS * yKmS + zKmS * zKmS);
        }

        public VelocityVector plus(VelocityVector other) {
            if (other == null) throw new IllegalArgumentException("Other vector is required.");
            if (!coordinateFrameId.equals(other.coordinateFrameId) || !epoch.equals(other.epoch))
                throw new IllegalArgumentException(
                        "Cannot add vectors until origin, axes and epoch are transformed to a common frame.");
            return new VelocityVector(xKmS + other.xKmS, yKmS + other.yKmS,
                    zKmS + other.zKmS, coordinateFrameId, epoch);
        }
    }

    public static VelocityVector fromGalacticLonLat(double speedKmS, double longitudeDeg,
            double latitudeDeg, String coordinateFrameId, String epoch) {
        if (!finite(speedKmS) || speedKmS < 0.0)
            throw new IllegalArgumentException("Speed must be finite and non-negative.");
        if (!finite(longitudeDeg) || !finite(latitudeDeg)
                || latitudeDeg < -90.0 || latitudeDeg > 90.0)
            throw new IllegalArgumentException("Invalid Galactic longitude/latitude.");
        double lon = Math.toRadians(longitudeDeg);
        double lat = Math.toRadians(latitudeDeg);
        double cosLat = Math.cos(lat);
        return new VelocityVector(speedKmS * cosLat * Math.cos(lon),
                speedKmS * cosLat * Math.sin(lon), speedKmS * Math.sin(lat),
                coordinateFrameId, epoch);
    }

    public static VelocityVector solarSystemBarycentreVelocityRelativeToCmb() {
        return fromGalacticLonLat(SSB_CMB_SPEED_KM_S,
                SSB_CMB_GALACTIC_LONGITUDE_DEG, SSB_CMB_GALACTIC_LATITUDE_DEG,
                "GALACTIC_AXES_SSB_RELATIVE_TO_CMB", "PLANCK_2018_VALUE");
    }

    public static final class FrameSpec {
        public final String id, label, parentId, origin, axes, purpose, transformStatus, source;
        FrameSpec(String id, String label, String parentId, String origin, String axes,
                String purpose, String transformStatus, String source) {
            this.id = id; this.label = label; this.parentId = parentId;
            this.origin = origin; this.axes = axes; this.purpose = purpose;
            this.transformStatus = transformStatus; this.source = source;
        }
    }

    public static List<FrameSpec> frameChain() {
        List<FrameSpec> frames = new ArrayList<FrameSpec>();
        frames.add(new FrameSpec("LOCAL_ENU", "Local topocentric ENU", "ITRS",
                "Observer position on Earth", "East / North / Up tangent to ellipsoid",
                "Local observing frame; axes rotate with Earth.", "APPROXIMATE_SITE_MODEL",
                "https://ungegn.un.org/dashboard/cities/details?id=729"));
        frames.add(new FrameSpec("ITRS", "International Terrestrial Reference System", "GCRS",
                "Earth centre of mass", "Terrestrial axes co-rotating with Earth",
                "ITRS is realised by ITRF; connect celestial frames using Earth-orientation parameters.",
                "IERS_TRANSFORM_REQUIRED", "https://www.iers.org/iers/en/dataproducts/itrs/itrs"));
        frames.add(new FrameSpec("GCRS", "Geocentric Celestial Reference System", "BCRS",
                "Earth centre of mass", "Kinematically non-rotating relative to BCRS",
                "Relativistic geocentric system; not the rotating terrestrial frame.",
                "IAU_IERS_TRANSFORM_REQUIRED", "https://www.iers.org/iers/en/service/glossary/functions/glossary/G"));
        frames.add(new FrameSpec("BCRS", "Barycentric Celestial Reference System", "GALACTOCENTRIC",
                "Solar System barycentre (SSB)", "ICRS-aligned celestial axes",
                "SSB differs from the Sun centre; JPL Horizons provides epoch-dependent ephemerides.",
                "EPHEMERIS_REQUIRED", "https://ssd.jpl.nasa.gov/horizons/manual.html"));
        frames.add(new FrameSpec("GALACTOCENTRIC", "Galactocentric frame", "CMB",
                "Milky Way Galactic centre", "Galactic Cartesian axes (convention-dependent)",
                "Solar circular speed and peculiar motion are separate published quantities.",
                "GALACTIC_TRANSFORM_REQUIRED", "https://www.mdpi.com/2075-4434/14/6/101"));
        frames.add(new FrameSpec("CMB", "CMB dipole-isotropy frame", null,
                "Operational cosmological frame defined by CMB dipole isotropy",
                "Galactic longitude/latitude for published dipole direction",
                "Useful cosmological comparison frame; not an established absolute rest frame.",
                "OBSERVATIONAL_REFERENCE_NOT_ABSOLUTE",
                "https://pdg.lbl.gov/2024/reviews/rpp2024-rev-astrophysical-constants.pdf"));
        return Collections.unmodifiableList(frames);
    }

    public static List<String> selfTests() {
        List<String> results = new ArrayList<String>();
        results.add(test(Math.abs(EARTH_EQUATORIAL_ROTATION_KM_S - 0.4651) < 0.0001,
                "Earth equatorial rotation matches WGS84 sidereal estimate"));
        results.add(test(DARMSTADT_SURFACE_ROTATION_KM_S > 0.295 && DARMSTADT_SURFACE_ROTATION_KM_S < 0.305,
                "Darmstadt surface rotational speed is latitude-dependent"));
        VelocityVector cmb = solarSystemBarycentreVelocityRelativeToCmb();
        results.add(test(Math.abs(cmb.magnitudeKmS() - SSB_CMB_SPEED_KM_S) < 1e-9,
                "CMB dipole direction converts to the published speed"));
        results.add(test(EARTH_ORBIT_MIN_KM_S <= EARTH_ORBIT_MEAN_KM_S
                && EARTH_ORBIT_MEAN_KM_S <= EARTH_ORBIT_MAX_KM_S,
                "Earth orbital speed range brackets the mean"));
        results.add(test(GALACTIC_VC_KM_S > 200.0 && GALACTIC_VC_KM_S < 260.0
                && GALACTIC_VC_UNCERTAINTY_KM_S > 0.0,
                "Galactic circular speed is stored with uncertainty"));
        results.add(test(frameChain().size() == 6
                && "CMB".equals(frameChain().get(frameChain().size() - 1).id)
                && frameChain().get(frameChain().size() - 1).parentId == null,
                "Six-level reference-frame hierarchy has a declared observational root"));
        boolean mismatchRejected = false;
        try {
            VelocityVector local = new VelocityVector(0.3, 0.0, 0.0, "LOCAL_ENU", "NOW");
            VelocityVector galactic = new VelocityVector(0.0, 234.0, 0.0, "GALACTIC", "NOW");
            local.plus(galactic);
        } catch (IllegalArgumentException expected) { mismatchRejected = true; }
        results.add(test(mismatchRejected, "Incompatible velocity frames cannot be added silently"));
        results.add(test(SSB_CMB_SPEED_KM_S / SPEED_OF_LIGHT_KM_S < 0.002,
                "CMB reference velocity remains in the non-relativistic low-beta regime"));
        return results;
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static String test(boolean ok, String name) {
        return (ok ? "PASS" : "FAIL") + " - " + name;
    }

    public static void main(String[] args) {
        System.out.println("Cosmic Reference Frames " + VERSION);
        System.out.printf(java.util.Locale.ROOT,
                "Earth equator: %.6f km/s%nDarmstadt site model: %.6f km/s%n"
                + "Earth mean heliocentric orbit: %.2f km/s%n"
                + "Milky Way circular speed: %.1f +/- %.1f km/s%n"
                + "SSB relative to CMB: %.2f +/- %.2f km/s%n",
                EARTH_EQUATORIAL_ROTATION_KM_S, DARMSTADT_SURFACE_ROTATION_KM_S,
                EARTH_ORBIT_MEAN_KM_S, GALACTIC_VC_KM_S, GALACTIC_VC_UNCERTAINTY_KM_S,
                SSB_CMB_SPEED_KM_S, SSB_CMB_UNCERTAINTY_KM_S);
        for (String result : selfTests()) System.out.println(result);
    }
}