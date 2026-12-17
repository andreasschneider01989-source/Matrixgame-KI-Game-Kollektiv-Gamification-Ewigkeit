package matrixgame.materials;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import matrixgame.materials.MaterialCatalogCore.AdaptedMaterial;
import matrixgame.materials.MaterialCatalogCore.BuildComponent;
import matrixgame.materials.MaterialCatalogCore.BuildPlan;
import matrixgame.materials.MaterialCatalogCore.BuildRecipe;
import matrixgame.materials.MaterialCatalogCore.BuildShape;
import matrixgame.materials.MaterialCatalogCore.CombineRule;
import matrixgame.materials.MaterialCatalogCore.Composition;
import matrixgame.materials.MaterialCatalogCore.ContactMaterial;
import matrixgame.materials.MaterialCatalogCore.ContactResponse;
import matrixgame.materials.MaterialCatalogCore.Constituent;
import matrixgame.materials.MaterialCatalogCore.DataOrigin;
import matrixgame.materials.MaterialCatalogCore.DimensionsMeters;
import matrixgame.materials.MaterialCatalogCore.EngineAdapterProfile;
import matrixgame.materials.MaterialCatalogCore.EvidenceClass;
import matrixgame.materials.MaterialCatalogCore.FractionBasis;
import matrixgame.materials.MaterialCatalogCore.ImpactResponseProfile;
import matrixgame.materials.MaterialCatalogCore.MaterialCatalog;
import matrixgame.materials.MaterialCatalogCore.MaterialDefinition;
import matrixgame.materials.MaterialCatalogCore.MaterialFamily;
import matrixgame.materials.MaterialCatalogCore.MaterialProperty;
import matrixgame.materials.MaterialCatalogCore.MeasurementContext;
import matrixgame.materials.MaterialCatalogCore.Phase;
import matrixgame.materials.MaterialCatalogCore.PbrAppearance;
import matrixgame.materials.MaterialCatalogCore.PropertyKey;
import matrixgame.materials.MaterialCatalogCore.Provenance;
import matrixgame.materials.MaterialCatalogCore.SoftCapCurve;

/** Dependency-free deterministic test harness for Java 17+. */
public final class MaterialCatalogSelfTest {
    private static int assertions;
    private MaterialCatalogSelfTest() { }
    public static void main(String[] args) {
        testCanonicalUnitsAndRanges(); testEvidenceGate(); testPbrSeparateFromPhysics();
        testCatalogLookupAndDensity(); testVolumeFractionMixture(); testMassFractionMixture();
        testPorosity(); testCompositionValidation(); testCompositionCycle(); testContactCombinationRules();
        testMaterialToContactAdapter();
        testSoftCap(); testImpactResponse(); testBuildProcessor(); testBuildRejectsUnknownMaterial();
        testEngineAdapterReportsOmissions();
        System.out.println(assertions + " assertions passed across 16 test groups.");
    }
    private static void testCanonicalUnitsAndRanges() {
        expectIllegal(() -> prop(PropertyKey.DENSITY_KG_M3, 1000, "g/cm^3"), "non-canonical units rejected");
        expectIllegal(() -> prop(PropertyKey.RESTITUTION, 1.2, "1"), "restitution outside [0,1] rejected");
        check(prop(PropertyKey.DENSITY_KG_M3, 2500, "kg/m^3").value() == 2500, "canonical density accepted");
    }
    private static void testEvidenceGate() {
        expectIllegal(() -> new MaterialProperty(PropertyKey.DENSITY_KG_M3, 1000, "kg/m^3", null,
                EvidenceClass.FACT, DataOrigin.SYNTHETIC_TEST, null, null, "synthetic example"),
                "synthetic example cannot be FACT");
        expectIllegal(() -> new MaterialProperty(PropertyKey.DENSITY_KG_M3, 1000, "kg/m^3", null,
                EvidenceClass.FACT, DataOrigin.LIVE_MEASURED, null, null, "missing source"),
                "FACT requires provenance");
        MaterialProperty measured = new MaterialProperty(PropertyKey.DENSITY_KG_M3, 1000, "kg/m^3", 2.0,
                EvidenceClass.FACT, DataOrigin.LIVE_MEASURED, provenance(),
                new MeasurementContext(293.15, 101325.0, null, "reference specimen", "sample-001"),
                "Test-only metadata completeness fixture; not a claim about a real measurement.");
        check(measured.evidenceClass() == EvidenceClass.FACT, "complete provenance metadata passes structural FACT gate");
        check(measured.context().temperatureKelvin() == 293.15, "measurement conditions retained");
    }
    private static void testPbrSeparateFromPhysics() {
        PbrAppearance pbr = new PbrAppearance(.5, .4, .3, 1, .8, .2, 0, null, null);
        MaterialDefinition material = material("demo.metal", MaterialFamily.METAL, Map.of(), pbr, null);
        check(material.appearance().metallic() == .8, "PBR appearance can be set independently");
        check(material.properties().isEmpty(), "visual PBR fields do not create physical properties");
        expectIllegal(() -> new PbrAppearance(0, 0, 0, 1, 2, .2, 0, null, null), "metallic range enforced");
    }
    private static void testCatalogLookupAndDensity() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.stone", 2400)));
        check(catalog.find("demo.stone").isPresent(), "catalog lookup succeeds");
        check(close(catalog.effectiveDensityKgPerM3("demo.stone"), 2400), "base density returned");
        check(catalog.find("missing").isEmpty(), "missing ID returns empty");
    }
    private static void testVolumeFractionMixture() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.a", 1000), base("demo.b", 3000),
                material("demo.mix", MaterialFamily.COMPOSITE, Map.of(), null,
                        new Composition(FractionBasis.VOLUME_FRACTION,
                                List.of(new Constituent("demo.a", .25), new Constituent("demo.b", .75)), 0))));
        check(close(catalog.effectiveDensityKgPerM3("demo.mix"), 2500), "volume fraction ideal-mix density");
    }
    private static void testMassFractionMixture() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.a", 1000), base("demo.b", 3000),
                material("demo.mix", MaterialFamily.COMPOSITE, Map.of(), null,
                        new Composition(FractionBasis.MASS_FRACTION,
                                List.of(new Constituent("demo.a", .5), new Constituent("demo.b", .5)), 0))));
        check(close(catalog.effectiveDensityKgPerM3("demo.mix"), 1500), "mass-fraction specific-volume approximation");
    }
    private static void testPorosity() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.a", 1000), base("demo.b", 3000),
                material("demo.porous", MaterialFamily.COMPOSITE, Map.of(), null,
                        new Composition(FractionBasis.VOLUME_FRACTION,
                                List.of(new Constituent("demo.a", .5), new Constituent("demo.b", .5)), .2))));
        check(close(catalog.effectiveDensityKgPerM3("demo.porous"), 1600), "porosity reduces bulk density");
    }
    private static void testCompositionValidation() {
        expectIllegal(() -> new Composition(FractionBasis.VOLUME_FRACTION,
                List.of(new Constituent("a", .2), new Constituent("b", .2)), 0), "fractions must sum to one");
        Composition dangling = new Composition(FractionBasis.VOLUME_FRACTION,
                List.of(new Constituent("missing.a", .5), new Constituent("missing.b", .5)), 0);
        check(dangling.constituents().size() == 2, "composition stores explicit constituent IDs");
        expectIllegal(() -> new MaterialCatalog("0.1",
                List.of(material("demo.dangling", MaterialFamily.COMPOSITE, Map.of(), null, dangling))),
                "catalog rejects missing constituent references");
    }
    private static void testCompositionCycle() {
        Composition a = new Composition(FractionBasis.VOLUME_FRACTION,
                List.of(new Constituent("demo.b", .5), new Constituent("demo.stone", .5)), 0);
        Composition b = new Composition(FractionBasis.VOLUME_FRACTION,
                List.of(new Constituent("demo.a", .5), new Constituent("demo.stone", .5)), 0);
        expectIllegal(() -> new MaterialCatalog("0.1", List.of(base("demo.stone", 2500),
                material("demo.a", MaterialFamily.COMPOSITE, Map.of(), null, a),
                material("demo.b", MaterialFamily.COMPOSITE, Map.of(), null, b))), "composition cycles rejected");
    }
    private static void testContactCombinationRules() {
        ContactResponse response = MaterialCatalogCore.combineContact(
                new ContactMaterial(.25, .16, .2), new ContactMaterial(1, .64, .8),
                CombineRule.GEOMETRIC_MEAN, CombineRule.MAXIMUM);
        check(close(response.staticFriction(), .5), "geometric mean static friction");
        check(close(response.dynamicFriction(), .32), "geometric mean dynamic friction");
        check(close(response.restitution(), .8), "maximum restitution");
    }
    private static void testMaterialToContactAdapter() {
        ContactMaterial contact = MaterialCatalogCore.contactMaterialOf(base("demo.contact", 1200));
        check(Math.abs(contact.staticFriction() - 0.7) < 1e-9, "material static friction maps into contact profile");
        check(Math.abs(contact.dynamicFriction() - 0.5) < 1e-9, "material dynamic friction maps into contact profile");
        check(Math.abs(contact.restitution() - 0.2) < 1e-9, "material restitution maps into contact profile");
        MaterialDefinition incomplete = material("demo.incomplete", MaterialFamily.CUSTOM, Map.of(), null, null);
        expectState(() -> MaterialCatalogCore.contactMaterialOf(incomplete),
                "missing contact properties are not silently defaulted");
    }

    private static void testSoftCap() {
        SoftCapCurve curve = new SoftCapCurve(100, 50);
        check(curve.apply(0) == 0, "zero input gives zero");
        check(close(curve.apply(50), 50), "half-saturation gives half maximum");
        check(curve.apply(1e12) < 100 && curve.apply(1e12) > 99.999999, "curve approaches cap without exceeding");
        expectIllegal(() -> curve.apply(-1), "negative input rejected");
    }
    private static void testImpactResponse() {
        ImpactResponseProfile profile = new ImpactResponseProfile(40, 1000, .5);
        check(close(profile.damageForEnergy(1000), 10), "susceptibility scales bounded health damage");
        check(profile.damageForEnergy(1e12) < 20, "impact damage upper bound enforced");
    }
    private static void testBuildProcessor() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.stone", 2500)));
        BuildPlan plan = MaterialCatalogCore.MaterialBuildProcessor.compile(catalog,
                new BuildRecipe("recipe.wall", "Test wall", List.of(new BuildComponent("wall.block",
                        "demo.stone", BuildShape.BLOCK, new DimensionsMeters(1, 1, 1), 4, true))));
        check(plan.placements().size() == 4, "recipe quantity expands to inert placements");
        check(plan.placements().get(0).materialId().equals("demo.stone"), "placement retains material ID");
        check(plan.catalogVersion().equals("0.1"), "plan records catalog version");
    }
    private static void testBuildRejectsUnknownMaterial() {
        MaterialCatalog catalog = new MaterialCatalog("0.1", List.of(base("demo.stone", 2500)));
        BuildRecipe recipe = new BuildRecipe("recipe.bad", "Bad recipe", List.of(new BuildComponent("x",
                "demo.unknown", BuildShape.BLOCK, new DimensionsMeters(1, 1, 1), 1, false)));
        expectIllegal(() -> MaterialCatalogCore.MaterialBuildProcessor.compile(catalog, recipe),
                "unknown material cannot enter build plan");
    }
    private static void testEngineAdapterReportsOmissions() {
        PbrAppearance appearance = new PbrAppearance(.4, .5, .6, 1.0, .8, .25, 0.0, null, null);
        MaterialDefinition metal = material("demo.metal", MaterialFamily.METAL,
                base("demo.metal", 7800).properties(), appearance, null);
        EngineAdapterProfile engine = new EngineAdapterProfile("godot-demo",
                EnumSet.of(PropertyKey.DENSITY_KG_M3, PropertyKey.RESTITUTION),
                Map.of("demo.metal", "res://materials/metal.tres"), false, true);
        AdaptedMaterial adapted = MaterialCatalogCore.adapt(metal, engine);
        check(adapted.engineMaterialId().equals("res://materials/metal.tres"), "engine alias is used");
        check(adapted.omittedProperties().contains(PropertyKey.STATIC_FRICTION), "unsupported properties reported");
        check(adapted.physicsProperties().containsKey(PropertyKey.DENSITY_KG_M3), "supported property mapped");
        check(adapted.pbrOmitted() && adapted.pbrAppearance() == null,
                "unsupported PBR appearance is explicitly reported");
    }
    private static MaterialDefinition base(String id, double density) {
        EnumMap<PropertyKey, MaterialProperty> p = new EnumMap<>(PropertyKey.class);
        p.put(PropertyKey.DENSITY_KG_M3, prop(PropertyKey.DENSITY_KG_M3, density, "kg/m^3"));
        p.put(PropertyKey.STATIC_FRICTION, prop(PropertyKey.STATIC_FRICTION, .7, "1"));
        p.put(PropertyKey.DYNAMIC_FRICTION, prop(PropertyKey.DYNAMIC_FRICTION, .5, "1"));
        p.put(PropertyKey.RESTITUTION, prop(PropertyKey.RESTITUTION, .2, "1"));
        return material(id, MaterialFamily.CUSTOM, p, null, null);
    }
    private static MaterialDefinition material(String id, MaterialFamily family,
            Map<PropertyKey, MaterialProperty> p, PbrAppearance appearance, Composition composition) {
        return new MaterialDefinition(id, id, family, Phase.SOLID, p, appearance, composition,
                Set.of("synthetic-test"), "Synthetic fixture; not empirical reference data.");
    }
    private static MaterialProperty prop(PropertyKey key, double value, String unit) {
        return new MaterialProperty(key, value, unit, null, EvidenceClass.HYPOTHESIS,
                DataOrigin.SYNTHETIC_TEST, null, null, "Synthetic fixture; not measured.");
    }
    private static Provenance provenance() {
        return new Provenance("Test metadata provider", "https://materials.example.org/test-only",
                "2026-12-06T00:00:00Z", "fixture-only", "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                "Structural unit test only; not a real measurement source.");
    }
    private static boolean close(double a, double b) { return Math.abs(a - b) < 1e-9; }
    private static void check(boolean ok, String message) {
        assertions++; if (!ok) throw new AssertionError(message);
    }
    private static void expectIllegal(Runnable action, String message) {
        assertions++; try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError(message);
    }
    private static void expectState(Runnable action, String message) {
        assertions++; try { action.run(); } catch (IllegalStateException expected) { return; }
        throw new AssertionError(message);
    }
}
