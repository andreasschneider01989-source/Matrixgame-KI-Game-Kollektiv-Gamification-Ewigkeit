package matrixgame.gridphysics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import matrixgame.gridphysics.RoundBodyCollisionCore.Body;
import matrixgame.gridphysics.RoundBodyCollisionCore.CollisionOutcome;
import matrixgame.gridphysics.RoundBodyCollisionCore.CollisionSettings;
import matrixgame.gridphysics.RoundBodyCollisionCore.Material;

/** Writes a deterministic, read-only JSON snapshot for the browser example viewer. */
public final class RoundBodyCollisionDemo {
    private RoundBodyCollisionDemo() { }

    public static void main(String[] args) throws IOException {
        Path output = args.length == 0 ? Path.of("round-collision-demo.json") : Path.of(args[0]);
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("schemaVersion", "matrixgame.round-collision-demo.v0.2");
        json.put("epistemicStatus", "MODEL");
        json.put("note", "Illustrative synthetic parameters; not calibrated material measurements.");
        json.put("scenarios", List.of(diskScenario(), sphereScenario()));
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, toJson(json, 0) + System.lineSeparator());
        System.out.println("Wrote deterministic round-collision fixture: " + output.toAbsolutePath());
    }

    private static Map<String, Object> diskScenario() {
        Material material = new Material("illustrative-disk-material", 0.65,
                0.55, 0.25, 500.0, 0.01, 0.02);
        Body a = Body.disk("disk-A", -0.4, 0.0, 2.0, 0.0, 0.5,
                120.0, material, true, 100.0, 100.0);
        Body b = Body.disk("disk-B", 0.4, 0.0, -2.0, 0.0, 0.5,
                120.0, material, true, 100.0, 100.0);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, CollisionSettings.gameDefault()).orElseThrow();
        return scenario("CIRCLE_2D", "kg/m^2", a, b, out);
    }

    private static Map<String, Object> sphereScenario() {
        Material materialA = new Material("illustrative-sphere-A", 0.40,
                0.60, 0.25, 500.0, 0.05, 0.025);
        Material materialB = new Material("illustrative-sphere-B", 0.55,
                0.50, 0.35, 900.0, 0.08, 0.015);
        Body a = Body.sphere("sphere-A", -0.4, 0.0, 0.0,
                2.5, 0.0, 0.0, 0.5, 7800.0, materialA, true, 100.0, 100.0);
        Body b = Body.sphere("sphere-B", 0.4, 0.0, 0.0,
                -0.5, 0.0, 0.0, 0.5, 2700.0, materialB, true, 100.0, 100.0);
        CollisionOutcome out = RoundBodyCollisionCore.collide(a, b, CollisionSettings.gameDefault()).orElseThrow();
        return scenario("SPHERE_3D", "kg/m^3", a, b, out);
    }

    private static Map<String, Object> scenario(
            String mode, String densityUnit, Body a, Body b, CollisionOutcome out) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("mode", mode);
        map.put("densityUnit", densityUnit);
        map.put("radiusMeters", a.radiusMeters());
        map.put("bodiesBefore", List.of(body(a), body(b)));
        map.put("bodiesAfter", List.of(body(out.bodyA()), body(out.bodyB())));
        Map<String, Object> energy = new LinkedHashMap<>();
        energy.put("effectiveRestitution", out.effectiveRestitution());
        energy.put("closingSpeedMPerS", out.closingSpeedMetersPerSecond());
        energy.put("normalImpulseNs", out.normalImpulseNewtonSeconds());
        energy.put("incomingNormalEnergyJ", out.incomingNormalEnergyJoules());
        energy.put("outgoingNormalEnergyJ", out.outgoingNormalEnergyJoules());
        energy.put("dissipatedNormalEnergyJ", out.dissipatedNormalEnergyJoules());
        energy.put("heatEnergyJ", out.heatEnergyJoules());
        energy.put("deformationEnergyJ", out.deformationEnergyJoules());
        energy.put("unallocatedDissipationJ", out.unallocatedDissipationJoules());
        energy.put("equilibriumTemperatureRiseK", out.equilibriumTemperatureRiseKelvin());
        energy.put("damageA", out.damageA());
        energy.put("damageB", out.damageB());
        energy.put("penetrationMeters", out.penetrationMeters());
        map.put("outcome", energy);
        return map;
    }

    private static Map<String, Object> body(Body body) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", body.id());
        map.put("position", List.of(body.positionMeters().x(), body.positionMeters().y(), body.positionMeters().z()));
        map.put("velocity", List.of(body.velocityMetersPerSecond().x(), body.velocityMetersPerSecond().y(), body.velocityMetersPerSecond().z()));
        map.put("radiusMeters", body.radiusMeters());
        map.put("massKg", body.massKg());
        map.put("density", body.density());
        map.put("densityUnit", body.densityUnit());
        map.put("material", body.material().id());
        map.put("restitution", body.material().restitution());
        map.put("health", body.health());
        return map;
    }

    private static String toJson(Object value, int depth) {
        String indent = "  ".repeat(depth);
        String childIndent = "  ".repeat(depth + 1);
        if (value == null) return "null";
        if (value instanceof String text) return '"' + escape(text) + '"';
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> map) {
            StringBuilder result = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) result.append(',');
                result.append(System.lineSeparator()).append(childIndent)
                        .append(toJson(entry.getKey().toString(), depth + 1)).append(": ")
                        .append(toJson(entry.getValue(), depth + 1));
                first = false;
            }
            if (!map.isEmpty()) result.append(System.lineSeparator()).append(indent);
            return result.append('}').toString();
        }
        if (value instanceof Iterable<?> values) {
            StringBuilder result = new StringBuilder("[");
            boolean first = true;
            for (Object item : values) {
                if (!first) result.append(',');
                result.append(System.lineSeparator()).append(childIndent).append(toJson(item, depth + 1));
                first = false;
            }
            if (!first) result.append(System.lineSeparator()).append(indent);
            return result.append(']').toString();
        }
        throw new IllegalArgumentException("Unsupported JSON value: " + value.getClass());
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
