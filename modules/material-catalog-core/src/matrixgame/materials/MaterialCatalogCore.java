package matrixgame.materials;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Engine-neutral material, build-recipe and adapter contracts. Java 17, dependency-free. */
public final class MaterialCatalogCore {
    private static final double FRACTION_TOLERANCE = 1.0e-6;
    private MaterialCatalogCore() { }

    public enum EvidenceClass { FACT, MODEL, HYPOTHESIS, OPEN, FICTION }
    public enum DataOrigin { LIVE_MEASURED, SYNTHETIC_TEST, MODEL_ASSUMPTION, FALLBACK }
    public enum MaterialFamily { METAL, ROCK, WOOD, GLASS, POLYMER, CERAMIC, LIQUID, GAS, COMPOSITE, CUSTOM }
    public enum Phase { SOLID, LIQUID, GAS, PLASMA, GRANULAR }

    /** Canonical units are required; adapters perform any explicit conversion. */
    public enum PropertyKey {
        DENSITY_KG_M3("density", "kg/m^3", 0.0, Double.POSITIVE_INFINITY),
        STATIC_FRICTION("staticFriction", "1", 0.0, Double.POSITIVE_INFINITY),
        DYNAMIC_FRICTION("dynamicFriction", "1", 0.0, Double.POSITIVE_INFINITY),
        RESTITUTION("restitution", "1", 0.0, 1.0),
        YOUNGS_MODULUS_PA("youngsModulus", "Pa", 0.0, Double.POSITIVE_INFINITY),
        POISSON_RATIO("poissonRatio", "1", -1.0, 0.5),
        TENSILE_STRENGTH_PA("tensileStrength", "Pa", 0.0, Double.POSITIVE_INFINITY),
        COMPRESSIVE_STRENGTH_PA("compressiveStrength", "Pa", 0.0, Double.POSITIVE_INFINITY),
        THERMAL_CONDUCTIVITY_W_MK("thermalConductivity", "W/(m*K)", 0.0, Double.POSITIVE_INFINITY),
        SPECIFIC_HEAT_J_KGK("specificHeat", "J/(kg*K)", 0.0, Double.POSITIVE_INFINITY),
        MELTING_POINT_K("meltingPoint", "K", 0.0, Double.POSITIVE_INFINITY),
        THERMAL_EXPANSION_PER_K("thermalExpansion", "1/K", Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY),
        ELECTRICAL_RESISTIVITY_OHM_M("electricalResistivity", "ohm*m", 0.0, Double.POSITIVE_INFINITY),
        REFRACTIVE_INDEX("refractiveIndex", "1", 0.0, Double.POSITIVE_INFINITY),
        HARDNESS_MOHS("hardnessMohs", "Mohs", 0.0, 10.0),
        IMPACT_TOUGHNESS_J_M2("impactToughness", "J/m^2", 0.0, Double.POSITIVE_INFINITY);

        private final String jsonKey;
        private final String siUnit;
        private final double minimum;
        private final double maximum;
        PropertyKey(String jsonKey, String siUnit, double minimum, double maximum) {
            this.jsonKey = jsonKey; this.siUnit = siUnit; this.minimum = minimum; this.maximum = maximum;
        }
        public String jsonKey() { return jsonKey; }
        public String siUnit() { return siUnit; }
        public void validate(double value) {
            requireFinite(value, jsonKey);
            if (value < minimum || value > maximum || (this == DENSITY_KG_M3 && value == 0.0)
                    || (this == MELTING_POINT_K && value == 0.0)) {
                throw new IllegalArgumentException(jsonKey + " outside supported range");
            }
        }
    }

    public record Provenance(String provider, String sourceReference, String retrievedAt,
            String datasetId, String contentSha256, String note) {
        public Provenance {
            requireText(provider, "provider"); requireText(sourceReference, "sourceReference");
            requireText(retrievedAt, "retrievedAt"); requireText(datasetId, "datasetId");
            requireText(contentSha256, "contentSha256"); requireText(note, "note");
            if (!contentSha256.matches("[0-9a-fA-F]{64}")) {
                throw new IllegalArgumentException("contentSha256 must be a 64-character SHA-256 hex digest");
            }
        }
    }

    /** Optional state at measurement time; many material values depend on conditions. */
    public record MeasurementContext(Double temperatureKelvin, Double pressurePascal,
            Double moistureFraction, String sampleCondition, String batchId) {
        public MeasurementContext {
            if (temperatureKelvin != null) requirePositive(temperatureKelvin, "temperatureKelvin");
            if (pressurePascal != null) requireNonNegative(pressurePascal, "pressurePascal");
            if (moistureFraction != null) requireRange(moistureFraction, 0.0, 1.0, "moistureFraction");
            sampleCondition = blankToNull(sampleCondition); batchId = blankToNull(batchId);
        }
    }

    public record MaterialProperty(PropertyKey key, double value, String unit, Double uncertainty,
            EvidenceClass evidenceClass, DataOrigin dataOrigin, Provenance provenance,
            MeasurementContext context, String validityNote) {
        public MaterialProperty {
            Objects.requireNonNull(key, "key"); requireFinite(value, "value"); requireText(unit, "unit");
            if (!key.siUnit().equals(unit)) {
                throw new IllegalArgumentException("Expected canonical unit " + key.siUnit() + " for " + key.jsonKey());
            }
            key.validate(value);
            if (uncertainty != null) requireNonNegative(uncertainty, "uncertainty");
            Objects.requireNonNull(evidenceClass, "evidenceClass");
            Objects.requireNonNull(dataOrigin, "dataOrigin");
            requireText(validityNote, "validityNote");
            if (evidenceClass == EvidenceClass.FACT
                    && (dataOrigin != DataOrigin.LIVE_MEASURED || provenance == null)) {
                throw new IllegalArgumentException("FACT requires LIVE_MEASURED origin and provenance metadata");
            }
        }
    }

    /** PBR data is strictly visual; it is not density, friction or strength. */
    public record PbrAppearance(double red, double green, double blue, double alpha,
            double metallic, double roughness, double emissiveStrength,
            String baseColorTextureRef, String normalTextureRef) {
        public PbrAppearance {
            requireRange(red, 0, 1, "red"); requireRange(green, 0, 1, "green");
            requireRange(blue, 0, 1, "blue"); requireRange(alpha, 0, 1, "alpha");
            requireRange(metallic, 0, 1, "metallic"); requireRange(roughness, 0, 1, "roughness");
            requireNonNegative(emissiveStrength, "emissiveStrength");
            baseColorTextureRef = blankToNull(baseColorTextureRef);
            normalTextureRef = blankToNull(normalTextureRef);
        }
    }

    public enum FractionBasis { MASS_FRACTION, VOLUME_FRACTION }
    public record Constituent(String materialId, double fraction) {
        public Constituent {
            requireText(materialId, "materialId"); requireRange(fraction, 0, 1, "fraction");
            if (fraction == 0) throw new IllegalArgumentException("fraction must be > 0");
        }
    }

    /** Explicit ideal-mixture assumptions; not universal composite laws. */
    public record Composition(FractionBasis basis, List<Constituent> constituents, double porosity) {
        public Composition {
            Objects.requireNonNull(basis, "basis");
            constituents = List.copyOf(Objects.requireNonNull(constituents, "constituents"));
            if (constituents.size() < 2) throw new IllegalArgumentException("A composite needs at least two constituents");
            requireRange(porosity, 0, 1, "porosity");
            if (porosity >= 1) throw new IllegalArgumentException("porosity must be < 1");
            double sum = constituents.stream().mapToDouble(Constituent::fraction).sum();
            if (Math.abs(sum - 1.0) > FRACTION_TOLERANCE) {
                throw new IllegalArgumentException("Constituent fractions must sum to 1.0; got " + sum);
            }
        }
    }

    public record MaterialDefinition(String id, String displayName, MaterialFamily family, Phase phase,
            Map<PropertyKey, MaterialProperty> properties, PbrAppearance appearance,
            Composition composition, Set<String> tags, String description) {
        public MaterialDefinition {
            requireText(id, "id"); requireText(displayName, "displayName");
            Objects.requireNonNull(family, "family"); Objects.requireNonNull(phase, "phase");
            Objects.requireNonNull(properties, "properties");
            EnumMap<PropertyKey, MaterialProperty> copy = new EnumMap<>(PropertyKey.class);
            for (Map.Entry<PropertyKey, MaterialProperty> entry : properties.entrySet()) {
                Objects.requireNonNull(entry.getKey(), "property key");
                Objects.requireNonNull(entry.getValue(), "property value");
                if (entry.getKey() != entry.getValue().key()) {
                    throw new IllegalArgumentException("Property map key does not match property payload");
                }
                copy.put(entry.getKey(), entry.getValue());
            }
            properties = Collections.unmodifiableMap(copy);
            tags = Set.copyOf(Objects.requireNonNull(tags, "tags"));
            requireText(description, "description");
        }
        public Optional<MaterialProperty> property(PropertyKey key) {
            return Optional.ofNullable(properties.get(Objects.requireNonNull(key, "key")));
        }
    }

    public static final class MaterialCatalog {
        private final String version;
        private final Map<String, MaterialDefinition> materials;
        public MaterialCatalog(String version, List<MaterialDefinition> definitions) {
            requireText(version, "version"); Objects.requireNonNull(definitions, "definitions");
            Map<String, MaterialDefinition> copy = new HashMap<>();
            for (MaterialDefinition material : definitions) {
                Objects.requireNonNull(material, "material");
                if (copy.putIfAbsent(material.id(), material) != null) {
                    throw new IllegalArgumentException("Duplicate material ID: " + material.id());
                }
            }
            this.version = version; this.materials = Map.copyOf(copy);
            validateReferences(); validateNoCompositionCycles();
        }
        public String version() { return version; }
        public Map<String, MaterialDefinition> materials() { return materials; }
        public Optional<MaterialDefinition> find(String id) { return Optional.ofNullable(materials.get(id)); }

        /** Density calculation uses only explicit ideal-mixture assumptions. */
        public double effectiveDensityKgPerM3(String materialId) { return density(materialId, new HashSet<>()); }
        private double density(String id, Set<String> path) {
            MaterialDefinition material = requireMaterial(id);
            if (!path.add(id)) throw new IllegalStateException("Composition cycle at " + id);
            Composition composition = material.composition();
            double result;
            if (composition == null) {
                MaterialProperty density = material.properties().get(PropertyKey.DENSITY_KG_M3);
                if (density == null) throw new IllegalStateException("Missing density property for " + id);
                result = density.value();
            } else if (composition.basis() == FractionBasis.VOLUME_FRACTION) {
                result = 0;
                for (Constituent c : composition.constituents()) result += c.fraction() * density(c.materialId(), path);
                result *= (1.0 - composition.porosity());
            } else {
                double specificVolume = 0;
                for (Constituent c : composition.constituents()) specificVolume += c.fraction() / density(c.materialId(), path);
                result = (1.0 / specificVolume) * (1.0 - composition.porosity());
            }
            path.remove(id);
            return result;
        }
        private MaterialDefinition requireMaterial(String id) {
            MaterialDefinition m = materials.get(id);
            if (m == null) throw new IllegalArgumentException("Unknown material ID: " + id);
            return m;
        }
        private void validateReferences() {
            for (MaterialDefinition m : materials.values()) {
                if (m.composition() == null) continue;
                for (Constituent c : m.composition().constituents()) {
                    if (!materials.containsKey(c.materialId())) {
                        throw new IllegalArgumentException("Unknown constituent " + c.materialId() + " in " + m.id());
                    }
                }
            }
        }
        private void validateNoCompositionCycles() {
            for (String id : materials.keySet()) visit(id, new HashSet<>(), new HashSet<>());
        }
        private void visit(String id, Set<String> visiting, Set<String> visited) {
            if (visited.contains(id)) return;
            if (!visiting.add(id)) throw new IllegalArgumentException("Composition cycle includes " + id);
            Composition c = requireMaterial(id).composition();
            if (c != null) for (Constituent child : c.constituents()) visit(child.materialId(), visiting, visited);
            visiting.remove(id); visited.add(id);
        }
    }

    public enum CombineRule { AVERAGE, GEOMETRIC_MEAN, MINIMUM, MAXIMUM, MULTIPLY }
    public record ContactMaterial(double staticFriction, double dynamicFriction, double restitution) {
        public ContactMaterial {
            requireNonNegative(staticFriction, "staticFriction");
            requireNonNegative(dynamicFriction, "dynamicFriction");
            requireRange(restitution, 0, 1, "restitution");
        }
    }

    /** Extract a complete contact profile; missing coefficients are never defaulted silently. */
    public static ContactMaterial contactMaterialOf(MaterialDefinition material) {
        Objects.requireNonNull(material, "material");
        return new ContactMaterial(requiredProperty(material, PropertyKey.STATIC_FRICTION),
                requiredProperty(material, PropertyKey.DYNAMIC_FRICTION),
                requiredProperty(material, PropertyKey.RESTITUTION));
    }

    private static double requiredProperty(MaterialDefinition material, PropertyKey key) {
        MaterialProperty property = material.properties().get(key);
        if (property == null) {
            throw new IllegalStateException("Material " + material.id() + " is missing " + key.jsonKey());
        }
        return property.value();
    }

    public record ContactResponse(double staticFriction, double dynamicFriction, double restitution) { }

    public static ContactResponse combineContact(ContactMaterial a, ContactMaterial b,
            CombineRule frictionRule, CombineRule restitutionRule) {
        Objects.requireNonNull(a, "a"); Objects.requireNonNull(b, "b");
        Objects.requireNonNull(frictionRule, "frictionRule"); Objects.requireNonNull(restitutionRule, "restitutionRule");
        return new ContactResponse(combine(a.staticFriction(), b.staticFriction(), frictionRule),
                combine(a.dynamicFriction(), b.dynamicFriction(), frictionRule),
                combine(a.restitution(), b.restitution(), restitutionRule));
    }
    private static double combine(double a, double b, CombineRule rule) {
        return switch (rule) {
            case AVERAGE -> (a + b) / 2.0;
            case GEOMETRIC_MEAN -> Math.sqrt(a * b);
            case MINIMUM -> Math.min(a, b);
            case MAXIMUM -> Math.max(a, b);
            case MULTIPLY -> a * b;
        };
    }

    /** S-shaped saturation curve that keeps game damage bounded. */
    public record SoftCapCurve(double maximumOutput, double halfSaturationInput) {
        public SoftCapCurve {
            requireNonNegative(maximumOutput, "maximumOutput");
            requirePositive(halfSaturationInput, "halfSaturationInput");
        }
        public double apply(double input) {
            requireNonNegative(input, "input");
            return maximumOutput * input / (input + halfSaturationInput);
        }
    }

    /** Gameplay mapping, not a physical law. Disabled unless configured explicitly. */
    public record ImpactResponseProfile(double maximumDamageHealthPoints,
            double halfSaturationEnergyJoules, double susceptibility) {
        public ImpactResponseProfile {
            requireNonNegative(maximumDamageHealthPoints, "maximumDamageHealthPoints");
            requirePositive(halfSaturationEnergyJoules, "halfSaturationEnergyJoules");
            requireRange(susceptibility, 0, 1, "susceptibility");
        }
        public double damageForEnergy(double energyJoules) {
            requireNonNegative(energyJoules, "energyJoules");
            return susceptibility * new SoftCapCurve(maximumDamageHealthPoints, halfSaturationEnergyJoules).apply(energyJoules);
        }
    }

    public enum BuildShape { BLOCK, BOX, SPHERE, CYLINDER, VOXEL, MESH }
    public record DimensionsMeters(double x, double y, double z) {
        public DimensionsMeters { requirePositive(x, "x"); requirePositive(y, "y"); requirePositive(z, "z"); }
    }
    public record BuildComponent(String componentId, String materialId, BuildShape shape,
            DimensionsMeters dimensions, int quantity, boolean createCollider) {
        public BuildComponent {
            requireText(componentId, "componentId"); requireText(materialId, "materialId");
            Objects.requireNonNull(shape, "shape"); Objects.requireNonNull(dimensions, "dimensions");
            if (quantity < 1 || quantity > 1_000_000) throw new IllegalArgumentException("quantity must be in [1, 1000000]");
        }
    }
    public record BuildRecipe(String recipeId, String label, List<BuildComponent> components) {
        public BuildRecipe {
            requireText(recipeId, "recipeId"); requireText(label, "label");
            components = List.copyOf(Objects.requireNonNull(components, "components"));
            if (components.isEmpty()) throw new IllegalArgumentException("BuildRecipe needs at least one component");
        }
    }
    /** Inert build instructions; an engine adapter must separately authorize execution. */
    public record PlannedPlacement(String componentId, String materialId, BuildShape shape,
            DimensionsMeters dimensions, int ordinal, boolean createCollider) { }
    public record BuildPlan(String recipeId, String catalogVersion, List<PlannedPlacement> placements) {
        public BuildPlan { placements = List.copyOf(Objects.requireNonNull(placements, "placements")); }
    }
    public static final class MaterialBuildProcessor {
        private MaterialBuildProcessor() { }
        public static BuildPlan compile(MaterialCatalog catalog, BuildRecipe recipe) {
            Objects.requireNonNull(catalog, "catalog"); Objects.requireNonNull(recipe, "recipe");
            List<PlannedPlacement> placements = new ArrayList<>();
            for (BuildComponent component : recipe.components()) {
                if (catalog.find(component.materialId()).isEmpty()) {
                    throw new IllegalArgumentException("Unknown material in build recipe: " + component.materialId());
                }
                for (int i = 0; i < component.quantity(); i++) {
                    placements.add(new PlannedPlacement(component.componentId(), component.materialId(),
                            component.shape(), component.dimensions(), i, component.createCollider()));
                }
            }
            return new BuildPlan(recipe.recipeId(), catalog.version(), placements);
        }
    }

    public record EngineAdapterProfile(String engineId, Set<PropertyKey> supportedProperties,
            Map<String, String> materialAliases, boolean supportsPbr, boolean supportsCustomProperties) {
        public EngineAdapterProfile {
            requireText(engineId, "engineId");
            supportedProperties = Set.copyOf(Objects.requireNonNull(supportedProperties, "supportedProperties"));
            materialAliases = Map.copyOf(Objects.requireNonNull(materialAliases, "materialAliases"));
        }
    }
    public record AdaptedMaterial(String engineId, String engineMaterialId,
            Map<PropertyKey, MaterialProperty> physicsProperties, PbrAppearance pbrAppearance,
            boolean pbrOmitted, Set<PropertyKey> omittedProperties, Map<String, String> customMetadata) {
        public AdaptedMaterial {
            physicsProperties = Map.copyOf(physicsProperties);
            omittedProperties = Set.copyOf(omittedProperties);
            customMetadata = Map.copyOf(customMetadata);
        }
    }
    /** Unsupported properties are reported, never silently dropped. */
    public static AdaptedMaterial adapt(MaterialDefinition material, EngineAdapterProfile engine) {
        Objects.requireNonNull(material, "material"); Objects.requireNonNull(engine, "engine");
        Map<PropertyKey, MaterialProperty> supported = new EnumMap<>(PropertyKey.class);
        Set<PropertyKey> omitted = EnumSet.noneOf(PropertyKey.class);
        for (Map.Entry<PropertyKey, MaterialProperty> e : material.properties().entrySet()) {
            if (engine.supportedProperties().contains(e.getKey())) supported.put(e.getKey(), e.getValue());
            else omitted.add(e.getKey());
        }
        String alias = engine.materialAliases().getOrDefault(material.id(), material.id());
        PbrAppearance pbr = engine.supportsPbr() ? material.appearance() : null;
        boolean pbrOmitted = material.appearance() != null && !engine.supportsPbr();
        Map<String, String> metadata = new HashMap<>();
        metadata.put("matrixgame.materialId", material.id());
        metadata.put("matrixgame.family", material.family().name());
        metadata.put("matrixgame.phase", material.phase().name());
        if (engine.supportsCustomProperties()) metadata.put("matrixgame.catalogVersion", "material-catalog/0.1");
        return new AdaptedMaterial(engine.engineId(), alias, supported, pbr, pbrOmitted, omitted, metadata);
    }

    private static String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }
    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
    }
    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }
    private static void requirePositive(double value, String name) {
        requireFinite(value, name); if (value <= 0) throw new IllegalArgumentException(name + " must be > 0");
    }
    private static void requireNonNegative(double value, String name) {
        requireFinite(value, name); if (value < 0) throw new IllegalArgumentException(name + " must be >= 0");
    }
    private static void requireRange(double value, double minimum, double maximum, String name) {
        requireFinite(value, name);
        if (value < minimum || value > maximum) throw new IllegalArgumentException(name + " outside supported range");
    }
}
