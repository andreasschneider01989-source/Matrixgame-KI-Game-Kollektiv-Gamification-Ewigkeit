import test from "node:test";
import assert from "node:assert/strict";
import { biomeLabel, carbonAt, validateSpatialBundle } from "../world.mjs";

function snapshot(cells = 64) {
  const values = () => Array(cells).fill(0.2);
  return {
    day: 0,
    soil_water_mm: values(),
    surface_water_mm: values(),
    grass_carbon_g_m2: values(),
    shrub_carbon_g_m2: values(),
    tree_carbon_g_m2: values(),
    fungal_carbon_g_m2: values(),
    litter_carbon_g_m2: values(),
    soil_carbon_g_m2: values(),
    nutrient_index: values(),
    drought_allele_frequency: values(),
    flow_dx: values(),
    flow_dy: values(),
    flow_strength_mm: values(),
    metrics: {}
  };
}

function bundle() {
  const s0 = snapshot();
  const s1 = snapshot();
  s1.day = 1;
  return {
    schema_id: "matrixgame.gaia_spatial_world.bundle",
    schema_version: "0.1.0",
    meta: {},
    map: {
      width: 8,
      height: 8,
      elevation: Array(64).fill(0.5),
      biomes: Array(64).fill(0),
      biome_names: {}
    },
    scenarios: [{scenario_id:"baseline",snapshots:[s0,s1]}]
  };
}

test("validates a versioned spatial world bundle", () => {
  assert.deepEqual(validateSpatialBundle(bundle()), {width:8,height:8,cells:64,scenarioCount:1});
});

test("rejects malformed or incomplete snapshots", () => {
  const invalid = bundle();
  invalid.scenarios[0].snapshots[1].soil_water_mm.pop();
  assert.throws(() => validateSpatialBundle(invalid), /soil_water_mm/);
  assert.throws(() => validateSpatialBundle({}), /Unbekanntes Gaia-Format/);
});

test("carbon inspector sums the six declared carbon pools", () => {
  const s = snapshot();
  assert.equal(carbonAt(s, 0), 1.2);
});

test("provides stable German biome labels", () => {
  assert.equal(biomeLabel(0), "Savanne");
  assert.equal(biomeLabel(2), "Feuchtgebiet");
  assert.equal(biomeLabel(99), "Unbekannt");
});
