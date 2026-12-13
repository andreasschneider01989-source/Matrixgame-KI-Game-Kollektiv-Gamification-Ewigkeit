# Gaia Spatial World Lab 0.1

The browser view displays a synthetic, seeded 2D savanna–woodland–wetland mosaic. It is intentionally separate from real satellite imagery and user-provided reference photos.

## Build a model bundle

From the repository root:

```bash
python -m pip install -e .
gaia-world --width 36 --height 24 --days 32 --seed 42 --output build/gaia/spatial_world.json
pytest -q tests/test_gaia_spatial.py
node --check web/gaia-canvas/world.mjs
node --test web/gaia-canvas/tests/*.test.mjs
```

Open `world.html` through a local static server, then choose **Modelllauf laden** and select the JSON bundle. The viewer can also show a separate NASA GIBS/MODIS reference layer and local photos; neither is registered to the synthetic model grid.

## Layers

- Habitat: Savanna, woodland, wetland, water and rock.
- Water: soil moisture and surface water storage.
- Flow: downhill surface-water paths and flow strength.
- Vegetation: grass, shrub and tree carbon.
- Carbon: plant, fungi, litter and soil pools.
- Mycelium: fungal biomass and a simplified neighbourhood connectivity overlay.
- Evolution: local frequency of drought-tolerant vs. faster-growing strategies.
- Nutrient index: a dimensionless availability proxy, not a complete N/P budget.
- Elevation: relative synthetic relief, not a real DEM.

The same initial map and random seed are used for baseline, drought and wetter scenarios. Time playback exposes how the state changes. Click a cell to inspect its pools and local values. Pan/zoom the canvas. Export the selected snapshot as JSON.

## Evidence boundaries

The model is labelled `MODEL`, not `FACT`. It is not georeferenced, calibrated to a field site or scientifically/empirically validated. The evolution model has two abstract strategies, not detailed genomes. Satellite imagery is shown as a reference only and does not calibrate the simulated cells. Local user photos remain in the browser and are not uploaded.
