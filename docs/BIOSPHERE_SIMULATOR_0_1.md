# Matrixgame Living Biosphere 0.1.0

**Status:** implemented; local build and five automated checks passed on 2026-12-11.  
**Scope:** standalone Java/Swing prototype in `de.matrixgame.biosphere`. It is additive and does not replace the earlier Matrixgame core or the existing collective-agent prototype.

## Implemented

- Deterministic, seeded 96 × 60 landscape with grass, forest, wetland, water and rock.
- Grazers, pollinators and predators with movement, energy use, resource consumption, ageing, reproduction, inherited parameter mutation and mortality.
- Coupled game-model processes: plant growth, flowering, pollination, grazing, nutrient return, seasonal moisture change and predation.
- Swing desktop view with Run, Pause, single-step, Reset, new seed, speed control, CSV snapshot export and event panel.
- Map tools: Plant, Water, Rock, Crystal, Erase and Inspect; mouse-wheel zoom and right-drag pan.
- Population trend and live telemetry for organism counts, biomass, moisture, nutrients and diversity.

## Build and run

Requires Java 11+ (JDK to build; runtime to launch).

Windows PowerShell:
```powershell
.\scripts\build-biosphere.ps1
java -jar .\build\biosphere\dist\Matrixgame-Living-Biosphere-0.1.0.jar
```

Linux / macOS:
```bash
./scripts/build-biosphere.sh
java -jar build/biosphere/dist/Matrixgame-Living-Biosphere-0.1.0.jar
```

The GitHub Actions workflow rebuilds, runs the test suite and uploads the executable JAR as a workflow artifact (30-day retention).

## Controls

- Run / Pause: start or pause continuous simulation.
- Step +1: advance one tick.
- Reset: recreate the world using the seed in the Seed field.
- New seed: make a different starting world.
- Speed: change ticks per display frame.
- Map tool + tile click: place or erase; Inspect / double-click reads a tile.
- Mouse wheel: zoom; right-drag: pan.
- Export CSV: save one row of aggregate state.
- Space toggles run/pause; S advances one tick.

The model uses 600 ticks per season and 2,400 ticks per model year; these are game-time conventions.

## Verification

The standalone build script passed five checks with `javac --release 11`:

1. Same seed and same step count produce the same state digest.
2. Plant, Water and Crystal tools change the intended map state.
3. Seed 42 completes 100,000 ticks with finite bounded state and a living population.
4. Seeds 7 and 20261211 each complete 20,000 ticks with organisms and vegetation present.
5. The Swing canvas paints the ecosystem map in headless mode.

Seed-42 at 100,000 ticks: 240 organisms (120 grazers, 120 pollinators, no predators), mean biomass 0.447, moisture 0.218, 187 births and 17 deaths. Species composition varies by seed and model. Predator disappearance is reported as a species shift, not hidden.

## Limits and next steps

This is an educational game model, **not** a scientifically calibrated ecosystem model, climate forecast or biodiversity assessment. Rates and interactions are prototype parameters. The module does not yet include DNA-level genetics, full food webs, real hydrology, disease, complete world-state save/load or an adapter to the earlier `MatrixGameCore`.

Next steps: reproducible full-world save/load; expose parameters and scenario presets; improve food-web balance across more seeds; then define a shared snapshot/API contract before connecting this module to Matrixgame Core or Infinity Canvas.
