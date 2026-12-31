# ACM Graphics × Matrixgame — Renderer Benchmark Quest

**Snapshot date:** 30 December 2026  
**Status:** Research and benchmark specification; no performance winner claimed and no ACM JAR redistributed.  
**Tracking issue:** [Q357 — Renderer Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/357).  
**Primary goal:** Determine whether the legacy Stanford/ACM Graphics API, the current Swing/Java2D view, or AWT active rendering is the best renderer for Matrixgame's existing game and simulation models.

## Executive answer

The reported speed difference is worth investigating, but it does not yet show that the ACM Canvas is intrinsically faster than the Java standard libraries.

The ACM `GCanvas` is itself an AWT `Container` that stores and paints `GObject` instances. It uses the Java desktop painting system. Its retained-object API is convenient, but it is not a separate physics engine or a magical hardware-accelerated graphics device.

One specific performance trap is documented by Stanford: by default, changing a graphical object can automatically request a repaint of the whole canvas. For a frame that changes hundreds or thousands of objects, that can produce far more repaint requests than necessary. Stanford explicitly documents `setAutoRepaintFlag(false)` so a program can batch changes and request one repaint after the batch.

There is also a separate timing control: ACM `Program.pause(milliseconds)` delays the calling thread. A pause of 1000 ms, a 20 ms frame limiter, a slow update loop, a blocked Swing event-dispatch thread, and time spent painting are different causes and must be measured independently.

A further compatibility issue matters now: ACM `GraphicsProgram` inherits from `Program`, which inherits from `javax.swing.JApplet`. The Applet API, including `JApplet`, was removed in JDK 26. The ACM `GCanvas` class itself is documented as an AWT `Container` and Stanford's tutorial shows embedding it directly in a `JFrame`. The first compatibility probe should therefore test a directly hosted `GCanvas`, not assume that the old `GraphicsProgram` wrapper is usable on current JDKs.

**Most important historical confound:** issue #353 records that the old GravitySim's active path sampled random pairs of bodies rather than evaluating every pair in a full direct N-body step. That reduces computation independently of the renderer. The old archive also references a machine-local `C:/Users/imper/acm.jar` which is not included. We cannot reproduce the original GUI performance until the exact library version and a lawful dependency source are established.

## 1. Historical origin and existing Matrixgame work

### 1.1 Earlier dashboard idea

A saved project note dated 12 November 2026 proposed `MatrixGameDashboard.java` using ordinary Swing/AWT components, a `JPanel` / `Graphics2D` drawing surface, cursor-controlled zoom, mouse pan, a 20 ms simulation timer, play/pause, and dynamic mapping of arbitrary model variables to X/Y axes. This is the closest earlier expression of the present “best of both” idea.

### 1.2 Legacy ACM GravitySim

See [Issue #353 — Recover 2023 control panel and import scenario presets into existing Gravity Lab](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/353) and its reverse-engineering/savepoint documents.

Recorded findings:
- The old application placed its control bar inside the same ACM canvas as the particles.
- World redraw paths called `removeAll()`, thereby removing controls as well as world objects.
- Some GUI input advanced the random-pair simulation before hit-testing the control click.
- The active legacy gravity path used sampled random pair interactions and a planar XY distance routine; a separate 3D inverse-square helper existed but was not used by that active path.
- The old project references a local ACM JAR which is absent from the source archive.
- The user's impression that the old version felt faster is recorded as an observation, not as a controlled renderer benchmark.

### 1.3 Existing work to reuse

| Work | Existing responsibility | Role in this quest |
|---|---|---|
| #353 | Legacy GravitySim UI recovery and solver/Canvas integration notes | Historical ACM case and controls to preserve |
| #269 | Gravity Lab engine consolidation and shared multi-rate world | Physics benchmark source after consolidation |
| #97 | Java simulation → WorldSnapshot → LUMINI → Infinity Canvas | Canonical data bridge; no new world state |
| #69 / PR #70 and related Canvas branches | Existing Infinity Canvas foundations | Reuse existing Canvas rather than create another one |
| #102–#115 | BoulderDash deterministic core, levels, editor and tests | Grid-game workload |
| #140 / #143 | Read-only BoulderDash Canvas renderer and route preview | Renderer/overlay integration case |
| #167 | Variable-driven X/Y axis mapping | Reuse axis selection and scatter plotting |
| #178 / #179 | Input Action Map and contextual help | Shared controls and help after their sequence |
| #208 | Legacy Unit adapter and explicit unit/collision policies | Unit-based simulation view |
| #306 / #308 / #310 | Grid contacts, RTS strategy/physics integration and per-unit controls | Tactical/RTS workload |
| #283 / #279 | Declarative mini-game packages and first playable shared world | Portable demo and human/AI playtest |
| #34 | BoulderDash fairness, Minimax/Alpha-Beta and search statistics contract | Search-vs-render separation |

Do not create a second game-state schema, Canvas engine, physics solver, input framework, or quest engine.

## 2. Research questions

1. Does ACM GCanvas have lower frame cost than the current Swing/Java2D implementation for the same draw workload?
2. Does the answer change when automatic per-object repaint is disabled and changes are batched?
3. Is a one-second wait or other visible delay caused by an explicit `pause()`, `Thread.sleep()`, timer interval, event-dispatch-thread blockage, repaint queueing, or actual drawing?
4. Is the perceived speed difference really caused by fewer physics operations in the old sampled-pair algorithm rather than the Canvas?
5. Does AWT `BufferStrategy` active rendering improve frame pacing for moving scenes on this hardware, and what are the trade-offs?
6. Can one portable game/simulation state be rendered by multiple adapters without duplicating physics, AI or input semantics?
7. Which rendering route remains supportable on the project's intended JDK versions without a machine-local ACM JAR?

## 3. Technical findings and hypotheses

### FACT — ACM Graphics

- `GCanvas` is documented as a lightweight AWT `Container` which stores graphical objects.
- A repaint asks the canvas to paint its graphical objects.
- Automatic repaint is enabled by default. A change to a graphical object can request a repaint of the whole canvas.
- `setAutoRepaintFlag(false)` disables that automatic behavior; after batched mutations, the client explicitly calls `repaint()`.
- `setNativeArcFlag(true)` makes arcs/ovals use native Java arc rendering, documented as more efficient but less accurate than the default polygon/polyline rendering.
- `Program.pause(milliseconds)` delays the calling thread. It is an explicit timing primitive, not an unavoidable one-second Canvas delay.
- `GraphicsProgram` is based on the old applet program hierarchy. JDK 26 removed `java.applet` and `javax.swing.JApplet`.

### FACT — standard Java painting

- Swing painting is built on AWT's paint model and includes double-buffering support.
- Swing event handlers and Swing Timer callbacks execute on the event-dispatch thread (EDT); long work there queues other events and makes the UI unresponsive.
- AWT `BufferStrategy` supports back buffers and presents them with flip or blit strategies. The actual strategy can be accelerated or unaccelerated depending on platform capabilities; it is not a guarantee of GPU acceleration.
- Java Flight Recorder is intended to help profile real application behavior with comparatively low overhead. JMH is suitable for JVM microbenchmarks, not as a replacement for visible-window frame measurements.

### HYPOTHESES to test

- **H1 — ACM auto-repaint amplification:** many `GObject` mutations are each triggering canvas repaint requests; disabling auto-repaint and repainting once per frame may materially improve throughput.
- **H2 — loop pacing:** explicit `pause(1000)`, `pause(20)`, `Thread.sleep`, a timer interval, or a coarse step setting accounts for the perceived wait.
- **H3 — EDT saturation:** simulation, search or physics work executes on the UI thread, delaying paint and input handling.
- **H4 — retained-object churn:** repeatedly removing/recreating objects or calling `removeAll()` costs more than updating existing objects or drawing the scene in one `paintComponent` pass.
- **H5 — model-work mismatch:** the old sampled-pair GravitySim simply computes less physics than the newer full pairwise solver.
- **H6 — rendering backend:** AWT BufferStrategy or a custom batched Graphics2D panel improves frame pacing for a moving workload.
- **H7 — apparent “speed”:** a higher visible frame rate is being confused with more simulation ticks, more Minimax nodes, or higher physical accuracy. These are separate metrics.

No hypothesis is promoted to a finding without a reproducible measurement.

## 4. Benchmark design — same work, different renderer

### 4.1 Renderer variants

| ID | Backend | Implementation |
|---|---|---|
| R0 | Compute-only reference | No rendering; run the same deterministic update/search workload |
| R1 | ACM GCanvas | Same scene expressed as ACM GObjects; test auto-repaint ON and OFF + one explicit repaint/frame |
| R2 | Swing/Java2D | One custom JPanel; render the same scene in `paintComponent(Graphics2D)`; standard double buffering |
| R3 | AWT Canvas + BufferStrategy | Explicit render loop and 2–3 buffers; record actual buffer capabilities and presentation timing |

R1 is optional until the exact ACM dependency can be obtained, its version/terms verified, and its classes proven compatible with the target JDK. Do not commit the binary JAR unless redistribution rights are clear. A clean-checkout build must not reference a developer-specific absolute path.

### 4.2 Fairness contract

- Same immutable scene snapshot, object count, object positions, colors, shapes, text, viewport size, device scale and camera transform.
- Same simulation seed, action sequence and workload duration.
- Same Java runtime, hardware, OS, power profile and display refresh settings within a comparison set.
- No hidden sleeps or rate caps in the raw-throughput measurement. A separate paced test may target 30 Hz and 60 Hz.
- Keep physics, search, scene preparation, drawing and presentation timing in separate counters.
- Compare both an identical logical scene and a backend-native optimized scene; never mix the results.
- Randomize backend order between runs and warm up the JVM before recording.
- Use at least five measured runs per configuration and report median plus p95/p99, not just one fastest run.

### 4.3 Workloads

1. **Grid / BoulderDash:** a static and animated tile grid at several dimensions, using the existing deterministic GameModel and fixed seeds.
2. **Particle field:** fixed prerecorded positions for 100 / 500 / 1,000 / 5,000 simple bodies; a separate compute-only physics run measures solver throughput.
3. **Unit / RTS scene:** 100 / 500 / 2,000 units, health bars, selection rings, projectiles and a camera/inspector overlay.
4. **Tower Defense scene:** waves of enemies, towers, projectiles, range indicators and status overlays; simulation tick count measured separately.
5. **Minimax board:** identical board states and legal-action trees; nodes visited, cutoffs, depth and search time measured separately from rendering.
6. **Space scene:** later extension with ships, projectiles, trails and particle effects once the first four workloads are stable.

The first vertical slice should be Grid/BoulderDash plus a simple moving particle field. Tower Defense, RTS, Minimax and space scenes are follow-on adapters, not separate frameworks.

### 4.4 Metrics

**Rendering**
- frames presented per second;
- frame-time median, p95 and p99;
- paint/render preparation time;
- presentation wait time;
- dropped/late frames and missed 16.67 ms / 33.33 ms budgets;
- input-event-to-next-visible-frame latency.

**Simulation / AI — separate from rendering**
- game ticks per second;
- physics bodies/force interactions per second;
- Minimax nodes per second, nodes visited, cutoffs, reached depth and time-to-action;
- deterministic state-hash agreement across backends.

**Runtime**
- CPU time by thread;
- allocations per frame / allocation rate;
- GC count and pause time;
- memory footprint;
- EDT blocked/waiting time;
- number of repaint requests vs actual paint calls (ACM variant).

Record Java version, OS, CPU/GPU, RAM, display refresh rate, viewport/DPI, renderer settings, seed, workload manifest, run duration and commit SHA in each result.

### 4.5 Locating the “one second” delay

Instrument these timestamps separately:
- `t_input`: command received;
- `t_update_start/end`: model or search work;
- `t_snapshot`: snapshot ready;
- `t_repaint_request`: repaint requested;
- `t_paint_start/end`: actual paint callback;
- `t_present`: buffer presented / frame acknowledged where measurable.

Search source and configuration for `pause(1000)`, `Thread.sleep(1000)`, timer delays, fixed-step accumulators, loops that wait for a click, and blocking I/O. For ACM, test `pause(20)` and `pause(1000)` as explicit control cases; do not assume the Canvas inserted those waits.

## 5. Initial architecture

Keep one authoritative model and multiple interchangeable renderers:

```text
GameModel / PhysicsEngine / SearchEngine
                 |
          immutable snapshot
                 |
       RenderScene / RenderFrame
                 |
       RendererAdapter interface
          /       |        \
       ACM      Swing     AWT BufferStrategy
      GCanvas  Graphics2D     Canvas
                 |
    shared Input Action Map / UI controls
```

- GameModel / GravityEngine / BoulderDash / RTS logic remain authoritative.
- WorldSnapshot and RunManifest preserve IDs, units, seed, tick, events and provenance.
- Camera, projection, selection and UI are view state only.
- Renderer adapters consume the same scene/snapshot; they do not implement physics or Minimax.
- Reuse the current Infinity Canvas as the broader world/inspection view. This quest tests local Java render backends; it does not replace the browser-based Infinity Canvas.
- Input should converge on #178's logical action map, rather than duplicate keyboard/mouse handling per game.
- ACM's retained GObject API can be used as an adapter where it helps with simple educational/interactive objects; the modern Swing/Java2D backend remains the no-external-dependency baseline.

## 6. Gamified questline

### Q1 — Frame Forge: find the real bottleneck
Build the shared scene fixture. Show a live frame-time graph and separate simulation-tick counter. Identify whether the bottleneck is model, renderer, EDT, pacing or garbage collection.

**Reward condition:** a reproducible run manifest with matching scene hashes and all four time segments recorded.

### Q2 — Repaint Alchemy
Compare ACM auto-repaint ON with OFF + one repaint per frame. Count repaint requests and paint callbacks.

**Reward condition:** an observed improvement or a documented null result; both count as learning.

### Q3 — Boulder Grid Arena
Render the existing BoulderDash GameModel through R1/R2/R3. Preserve movement, editor, seed and fairness tests.

**Reward condition:** identical game-state hashes for identical inputs; renderer differences cannot change gameplay.

### Q4 — Unit Field / RTS Arena
Render existing Unit / Grid Physics / RTS snapshots with selection, inspector, camera and projectiles.

**Reward condition:** same unit positions and event sequence across renderers; record visible latency and frame pacing.

### Q5 — Tower Defense Lab
Use the existing tower-rules prototype and a common scenario snapshot. Compare entity counts, overlays and projectiles without duplicating tower simulation rules.

### Q6 — Minimax Arena
Run a fixed adversarial game tree. Compare Minimax/Alpha-Beta nodes and decision latency with each renderer disabled and enabled.

**Reward condition:** exact same best move and minimax value. Renderer choice must not affect search correctness.

### Q7 — Gravity & Space Showcase
Only after #269 consolidation and #353 integration gates: render the same Gravity Lab snapshots and a small ship/projectile scene.

**Reward condition:** identical physics snapshot hashes and separately reported physics TPS / rendering FPS.

XP is symbolic and rewards reproducibility, insight and useful contributions. No penalty for pauses, failed runs or unfinished experiments.

## 7. Implementation phases and gates

**Phase A — documentation and source audit (now)**
- Preserve historical ACM source and provenance.
- Locate all `pause`, `sleep`, timer and auto-repaint calls in the recoverable code.
- Confirm ACM JAR version, origin, licence and JDK compatibility.
- Keep the 2023 project JAR out of the repository until a clean and lawful dependency route is established.

**Phase B — renderer harness**
- Create the same deterministic scene data once.
- Implement R2 and R3 baseline adapters first; add R1 only if the library is available.
- Add a small benchmark manifest and machine-readable result output.
- Test on the supported local JDK and CI target; report unsupported ACM/JDK combinations explicitly.

**Phase C — first mini-game**
- Use BoulderDash's existing GameModel and a fixed level/seed.
- Make the renderer swap a presentation-only selection.
- Confirm the original game tests and deterministic hashes remain unchanged.

**Phase D — advanced games**
- Add Unit/RTS, Tower Defense, Minimax, Physics and Space workloads one at a time through the same adapter contract.

**Sequencing:** the benchmark harness is a bounded, isolated performance experiment and can use synthetic snapshots before the physics consolidation is complete. Any integration of real Gravity Lab physics remains downstream of #269 and #353. Do not interrupt the repository's current P0/P1 Infinity Canvas causal graph and P2/P3 input/help sequence.

## 8. Acceptance criteria

- [ ] A clean checkout builds the standard Swing/Java2D and AWT BufferStrategy baselines without external JARs.
- [ ] ACM dependency/version/licence is recorded; ACM adapter is optional and isolated.
- [ ] JDK 26 compatibility is explicit; no production path relies on removed `JApplet` / `GraphicsProgram`.
- [ ] Same scene IDs, geometry, seed and draw workload are used for each renderer comparison.
- [ ] ACM auto-repaint ON vs OFF produces recorded request/paint counts.
- [ ] All timer/pause/sleep/frame-cap settings are visible in the run manifest.
- [ ] Rendering FPS, simulation TPS, physics throughput and Minimax nodes/sec are reported separately.
- [ ] Median and p95/p99 frame times from repeated runs are stored with environment metadata.
- [ ] A reproducible one-second-delay trace shows which code or queue segment accounts for the delay, or reports that no such delay is reproduced.
- [ ] BoulderDash gameplay / seed / test results remain unchanged when switching renderers.
- [ ] Minimax returns the same value and selected move across renderer variants.
- [ ] No second engine, Canvas renderer or quest engine is introduced.
- [ ] Results state what was not measured and do not claim a winner from unpaired workloads.

## 9. External technical references

- Stanford ACM Graphics package overview: https://cs.stanford.edu/people/eroberts/jtf/javadoc/complete/acm/graphics/package.html
- Stanford GCanvas API: https://cs.stanford.edu/people/eroberts/jtf/javadoc/complete/acm/graphics/GCanvas.html
- Stanford GraphicsProgram API: https://cs.stanford.edu/people/eroberts/jtf/javadoc/complete/acm/program/GraphicsProgram.html
- Stanford ACM tutorial: https://cs.stanford.edu/people/eroberts/jtf/tutorial/UsingTheGraphicsPackage.html
- Stanford Program API (`pause(milliseconds)`): https://cs.stanford.edu/people/eroberts/jtf/javadoc/complete/acm/program/Program.html
- Oracle, Painting in AWT and Swing: https://www.oracle.com/java/technologies/painting.html
- Oracle, Swing Timer and EDT: https://docs.oracle.com/javase/tutorial/uiswing/misc/timer.html
- Oracle JDK 26 BufferStrategy API: https://docs.oracle.com/en/java/javase/26/docs/api/java.desktop/java/awt/image/BufferStrategy.html
- Oracle JDK 26 removal of Applet API: https://docs.oracle.com/en/java/javase/26/migrate/removed-apis.html
- Oracle Java Flight Recorder performance guide: https://docs.oracle.com/en/java/javase/26/troubleshoot/troubleshoot-performance-issues-using-jfr.html
- OpenJDK JMH: https://openjdk.org/projects/code-tools/jmh

## 10. Decision record

**Decision proposed:** benchmark before selecting. Keep Swing/Java2D as the dependency-free baseline; test direct GCanvas embedding as an optional retained-object backend; test AWT BufferStrategy as an active-rendering alternative. Preserve the ACM UI conveniences where measured and useful, but do not infer a throughput advantage from the old visual impression.

**Current result:** NO WINNER — controlled benchmark not yet run.


## 11. Source-specific audit — MainGame / Unit and MatrixgameInfinityCanvas3 0.4.5 (30 Dec 2026)

This section records two user-provided Java candidates. It is a source review and one headless baseline measurement, not an ACM port or a renderer-performance comparison.

### 11.1 Candidate A — 4D emergent Unit simulation (`MainGame` + `Unit` snippet)

**Current design**
- Swing `JPanel`, `Graphics2D`, `Timer(16 ms)`, right-drag camera pan, cursor-independent zoom, axis mapping over x/y/z/d4/mass/energy/life, selection, trust-bond lines and unit disks.
- Each Unit evaluates nearby allies/enemies using a four-dimensional Euclidean distance, updates movement/energy, forms/cleans bonds, attacks, and can reproduce.
- Rendering is a straightforward single `paintComponent` pass over bonds and units; this is a good minimal shape-rendering workload for an ACM GCanvas adapter.

**Critical source findings**
1. `DEFAULT_UNIT_COUNT = 300`, but `initUnits(count)` immediately executes `count *= 10`. The current default therefore creates **3,000 Units**, not 300. The comment that 300 is sufficient is inconsistent with the actual initialization.
2. The 16 ms Swing Timer invokes `gameLoop()` on the Swing event-dispatch thread. The entire agent update and subsequent drawing are therefore coupled to the UI thread.
3. For each living Unit, `decideAndAct(units)` scans the full Unit list. Its dominant interaction work is O(N²): at 3,000 Units there are up to 8,997,000 ordered candidate visits per tick before distance / utility / repeated target checks. The number of actual expensive distance evaluations varies with early filters and live population.
4. `getDistance()` takes a square root for every candidate. A 4D spatial hash / uniform grid could first narrow the candidate set, then preserve exact 4D radius checks with squared distance. It must not silently switch to 2D.
5. The bond cleanup calls `units.contains(b)` from each bond predicate; with an ArrayList this adds linear membership checks. A live-ID set or identity membership set can make cleanup cheaper.
6. `attackieren()` writes to `System.out` for every attempted attack. Console I/O can dominate bursts of combat and must be disabled or counted in a separate logging benchmark.
7. `Math.random()` is used for world generation, movement noise, attacks and reproduction. This source is not currently seed-reproducible; add an injected `Random` before using it as a scientific performance fixture.
8. The renderer visits each bond and unit on every frame, enables antialiasing and formats HUD strings each frame. It has no viewport culling. This is a useful stress test, but its rendering cost must be measured independently of the O(N²) AI work.
9. The displayed `DEFAULT_UNIT_COUNT` should become an explicit benchmark parameter (e.g. 300 / 1,000 / 3,000) in a benchmark fixture. Do not silently change the original game balance or user source while preparing that fixture.

**Use in Q357:** this is the compact 4D / emergent-agent stress workload and an excellent second adapter. First correct the count semantics in a separate fixture, seed the random source, and measure compute-only performance with rendering disabled. Then feed immutable snapshots to R1/R2/R3.

### 11.2 Candidate B — uploaded `MatrixgameInfinityCanvas3.java`, version 0.4.5

**Source structure**
- `World` contains the deterministic model, entities, economy, collision processing, AI, events, mass/energy ledgers and progression.
- `World.step()` measures its own duration with `System.nanoTime()` and stores `lastStepMs` / `avgStepMs`.
- Console/headless execution already exists (`--selftest`, `--run`, fixed seed, civ count, export/report); the graphical surface is a separate nested `InfiniteCanvas extends JPanel`.
- The Canvas has camera pan/zoom, follow, multi-selection, build and attack commands, HUD/progression and an inspector side panel. This gives us a richer RTS/evolution showcase and a good candidate for reusing the existing Matrixgame UI contracts.

**Local validation performed against the uploaded file**
- Runtime used for this check: OpenJDK 21.0.12.1.
- `javac --release 11 -encoding UTF-8 -Xlint:all` — compile passed; 6 serialisation warnings, no compile errors.
- `--selftest` — **44/44 tests passed**.
- Fixed-seed headless run: `--run 1500 --seed 42042 --civs 6 --player 0`.
- Five separate process runs took 579–754 ms for 1,500 ticks (about 1,989–2,591 ticks/s). Each reached 220 live Units, 40 buildings and 615 resource patches.
- One recorded run reported maximum mass drift (5.821\times10^{-9}) and energy-budget drift (4.656\times10^{-8}).
- These figures are a local, headless model baseline only. They do **not** include a visible window, drawing, EDT contention, input latency or ACM.

**Performance opportunities visible in the source**
1. The 16 ms `javax.swing.Timer` callback calls `tickLoop()` on the EDT. That method executes one or more complete `world.step()` calls, optional autosave file I/O, follow-camera updates and `repaint()`. Swing documentation explicitly says Timer handlers execute on the EDT and must finish quickly to keep the UI responsive.
2. `autoExportTick()` opens/appends/closes a JSONL file synchronously in the same EDT callback every 500 ticks when enabled. Move export to a bounded writer task fed by immutable export batches.
3. `paintComponent()` walks every patch, building and Unit on every repaint. It also draws health bars, role rings/markers, building names, tower-range circles and selection. There is no viewport culling in this method.
4. Several short-lived objects are created while painting (e.g. translucent colours and coordinate arrays for polygons). Cache team/role colours and reusable geometry where safe; consider viewport culling and level-of-detail thresholds before replacing the renderer.
5. `frame.selection.contains(u)` uses an ArrayList lookup inside the Unit render loop. It is O(U×S) in the number of rendered Units U and selected Units S; an ID/identity set can make selection flags O(1).
6. The world model already uses a spatial hash for Unit collision candidates — preserve it. But `unitAct()` calls `nearestEnemy()` for units without a current target, and `nearestEnemy()` scans the full Unit list, so target acquisition can still become O(U²).
7. `towerPass()` loops each active tower against all Units. `findUnit/findBuilding/findPatch` are linear list scans and are called by other per-Unit phases. These are candidates for stable ID maps and spatial candidate queries after correctness-preserving profiling.
8. The performance governor changes `detailLevel` and `thinkInterval` based on `avgStepMs`. It measures model-step duration, not frame render time or EDT congestion. Disable/freeze it for comparative runs, or log its settings as part of the workload manifest.
9. The 300 ms inspector timer rebuilds formatted text and updates Swing text areas on the EDT. This is lower-frequency than the 16 ms loop but should still be counted in an end-to-end UI profile.

**Architecture decision:** the uploaded project is the strongest first benchmark baseline because the deterministic model and headless tests already exist. Keep `World.step()` unchanged for the renderer-only experiment. Extract a read-only render snapshot and feed the same data to:
- R2: the existing Swing/Java2D `paintComponent` renderer;
- R1: optional ACM `GCanvas` with persistent GObjects, auto-repaint disabled and one explicit repaint per frame;
- R3: optional AWT Canvas / BufferStrategy.

Do not rewrite the simulation in ACM. Do not compare different physics/AI workloads under the heading “Canvas speed”. The simulation worker/EDT architecture should be a separate controlled factor.

### 11.3 ACM-specific transfer strategy

- Embed the documented `GCanvas` directly in a `JFrame` / Swing container. It extends AWT `Container`; it is not itself a faster replacement for the Java2D graphics pipeline.
- For a moving scene, maintain a stable ID → GObject registry. Add/remove objects only when the model creates/destroys entities; update locations/colours in place.
- Call `setAutoRepaintFlag(false)` once during setup, mutate the full object set, then issue one repaint per render frame.
- Test `setNativeArcFlag(true)` as a separate oval-heavy sub-case; Stanford documents it as more efficient but less accurate than the default polygon/polyline arc rendering.
- Keep the existing Graphics2D pass as a control. A single batched `paintComponent` loop may beat a retained one-GObject-per-entity scene for large worlds; that outcome is plausible and acceptable.
- Do not use ACM `GraphicsProgram` as the application shell for a current-JDK port. Its documented class hierarchy passes through `JApplet`, and JDK 26 removed `javax.swing.JApplet`. Use GCanvas in an ordinary JFrame and isolate the optional ACM dependency.
- Keep ACM JAR source, exact version, licence and JDK compatibility as an intake gate. The historic archive's machine-local JAR path is not a distributable dependency.

### 11.4 Recommended order

1. **Baseline A — uploaded 0.4.5:** retain the current headless runner; record the run manifest, step timing, entity counts and hashes. The local 44-test suite is the correctness gate.
2. **Renderer A/B:** implement a read-only render snapshot, then compare existing Swing/Java2D with GCanvas on identical fixed snapshots. First test 100 / 500 / 1,000 / 2,000 objects; then the actual World snapshot.
3. **EDT A/B:** compare current EDT simulation loop with a bounded background simulation worker publishing immutable snapshots. Keep renderer fixed while testing this factor.
4. **Stress workload B — 4D MainGame:** fix the fixture's 300×10 count mismatch, inject a seedable RNG, suppress synchronous console output, and establish 300 / 1,000 / 3,000-unit compute-only baselines. Then attach the renderer adapters.
5. **Optimization quests:** spatial indexing for 4D perception; ID maps; selection hash; viewport culling; cached render styles; asynchronous export; performance counters. Change one factor at a time and rerun regression tests.

**Current decision:** no ACM port has been implemented and no renderer winner is claimed. The uploaded MatrixgameInfinityCanvas3 source is a stronger first benchmark because it already has a deterministic headless path and 44 tests. The 4D MainGame source is a useful second stress case, but it contains an initialization mismatch and unseeded randomness that must be controlled before comparing performance.


### 11.5 Candidate C — pasted `MassekugelnReloaded7` (package `farbpunkte`)

**Classification:** legacy ACM Graphics particle / hierarchical-matter experiment. Unlike Candidates A and B, this candidate already uses the ACM drawing API: `GraphicsProgram`, `GOval`, `GRect` and `GLabel`. It is therefore an ACM renderer workload, not a candidate that needs to be ported to ACM. The pasted source is not a complete compilation unit: `KreisPunkt` and `MaterieStruktur` are referenced but their class bodies were not included, so the exact internals of `grav()`, `move()`, `konstUnterStrukt()` and the tree constructor remain unverified.

**Important source separation**
- There are two independent data paths: `objekte[1000][16]` with `kreise[1000]`, and `KreisPunkt[] strukt`.
- The active `run()` method does not call `initt()`; it calls `konstStrukt2(0, 0, 0, 5)`. The `objekte` matrix therefore remains at Java's default zero values in the shown startup path.
- `strukt` is initialized with length 1; `moveKreis` is initialized from that length. The default `run()` therefore constructs **one KreisPunkt**, not a 1000-particle simulation. The 1000×16 matrix is not the active particle population for the current mouse-driven path.
- `mousePressed()` calls `getKreisGrav4(t)`; the default `t) is 5, so the initial one-particle state samples the same array slot as both pair members. The semantics of the resulting self-call depend on the missing `KreisPunkt.grav()` method.

**Renderer findings**
1. `drawKreisePunkteZ()` calls `removeAll()`, computes expansion metrics, then allocates and adds up to one `GOval` per particle plus another small diagnostic `GOval` per particle. At 131,072 particles this can mean roughly 262,144 new GObjects per draw, before button objects. This is retained-object churn, not evidence that ACM itself is slow.
2. `drawKreisePunkteZArray()`, `drawKreisePunkte2()`, `drawKreisePunkte()` and `drawKreise()` also remove and recreate objects. The benchmark should compare this historical redraw style against an ACM persistent-object adapter and a single batched Java2D `paintComponent` pass.
3. `drawKreisePunkteZ()` calculates `dist0 * 100 / maxdist0` and `speed0 * 100 / maxspeed0`. When either maximum is zero, the diagnostic coordinates become NaN/Infinity. The shown startup state has one object at the origin with zero velocity, so both maxima are zero.
4. The initial `run()` method constructs the particle but does not call a draw method or `drawButtons()`. The controls are not initialized at startup. On the first click inside the intended 3×8 button grid, `mousePressed()` tries to write to `ButtonCount[x][y]` before the array is allocated; the allocation happens only later in `drawButtons()`. That first click can therefore throw a NullPointerException. A first click outside the grid can reach the late initialization path.
5. `drawButtons(…, 1, 8)`, reached from `drawKreise()`, allocates a 1×8 `ButtonCount` / `ButtonTitle` grid, but `test2()` reads and writes column index 1. That path can throw an ArrayIndexOutOfBoundsException. `drawButtons(…, 3, 8)` is the dimension expected by `test2()`.
6. The same `testO` GObject is added from inside the button-grid nested loop rather than creating one test marker or placing it once. This is redundant and should be removed from the cell loop.

**Model / algorithm findings**
1. `getKreisGrav4(long it)` samples random pairs and delegates to `a.grav(b)`. Its force law cannot be audited until `KreisPunkt.grav()` is available. The current call is a stochastic pair-sampling workload, not a direct all-pairs pass.
2. `getKreisGrav3()` is a custom stochastic velocity/position-transfer heuristic, not a direct implementation of Newton's inverse-square force law as shown. Its combined distance term mixes squared position differences and squared velocity differences; its swap vectors use absolute velocities divided by that combined term rather than a displacement-directed gravitational acceleration. It has no explicit physical `G) or `dt` in this method.
3. In `getKreisGrav3()`, the z-velocity difference is computed as `distS3`, but the guard checks `distQ3` again. A case where only the z-velocity differs can therefore be skipped.
4. The `sumA` / `sumB` limiting loops initially compare squared vector norms, but inside the loop recompute the variable as `swapX + swapY + swapZ` rather than the sum of squares. That changes the tested quantity and can terminate for a negative component sum.
5. `getKreisGrav2()` performs its own `it) transformations and then calls `getKreisGrav3(it, dismul)`, so one call runs both loops. The two variants should be benchmarked separately rather than timed as one unnamed gravity step.
6. `MatStrukGrav()` traverses a binary tree and applies `grav()` only to the two child points at nodes where `unterstufe == 1`. For a fully populated depth-17 tree, `generateMatStrukt(17)` allocates an array of 131,072 leaves; the tree gravity pass is a fixed sibling-pair interaction pattern. It is **not Barnes–Hut**: the shown method has no aggregate mass, centre-of-mass calculation, opening-angle criterion or far-field approximation.
7. `getKreisGrav()` / `getKreisGrav(int)` and `getKreisGravAutokl()` contain nested all-pairs loops over the separate `objekte` population. Their dominant pair count is O(N²); the 10-second busy loop in `getKreisGravAutokl()` is unsuitable for a UI event handler.
8. `getKreisGrav5(it)` visits a chain of neighbouring array elements, but calls `drawKreisePunkte2()` inside the outer iteration. That mixes model and render costs and repeats a full object rebuild on every iteration.
9. `getMasse()` casts the cumulative mass to `int` on every iteration, repeatedly discarding fractional mass. If mass-weighted random selection is intended, accumulate in `double` and convert only at a carefully defined boundary.
10. Several constructors divide by `Math.random()` or by a generated mass (`konstStruct3`, `konstStrukt6`, `konstAtom`). Because the random draw can be zero and generated masses can be zero, the source can produce Infinity/NaN coordinates, velocities or masses unless explicit lower bounds are enforced.
11. `struktsort()` performs a nested scan and `sortStrktD0()` has an apparent index error (`minpos = i` rather than the candidate index `i2`). These routines should not be used as performance baselines until correctness is tested.

**Q357 workload role and next steps**
- Treat this as **Candidate C: ACM retained-object / fractal-particle renderer stress test**, not as a baseline for physics correctness.
- Keep the 1-particle default as a regression fixture, but add explicit 100 / 1,000 / 10,000 / 131,072-particle fixtures with deterministic initial conditions and a seeded PRNG.
- Separate at least four model workloads: sampled random pair updates; direct all-pairs over the `objekte` model; fixed sibling-pair tree updates; and any later verified Newtonian N-body solver. Do not compare their timings as if they perform equivalent work.
- Separate simulation and drawing. The model update should publish a render snapshot; the renderer should update persistent GObjects or draw the snapshot in one Java2D pass. Render once after a batch, never once per physics iteration.
- Add correctness gates before optimization: finite-value checks, mass / momentum / energy ledger where appropriate, deterministic same-seed hashes, exact pair counts, and explicit handling of zero-distance and zero-velocity cases.
- Request the missing `KreisPunkt` and `MaterieStruktur` class bodies before asserting the actual gravity formula, integration scheme, recursive tree shape or physical invariants.

**Compile status at initial Candidate C review:** not compiled because `KreisPunkt` / `MaterieStruktur` and an exact ACM dependency had not yet been supplied. Both model classes have since been supplied and are audited in §§11.7–11.8; the ACM JAR/version/license is still missing, so Candidate C still has no complete GUI compile or benchmark.


### 11.6 Historical predecessor / companion source — `Massekugeln` and `KreispunktAlt`

The user supplied a second, older ACM program `farbpunkte.Massekugeln` plus a separate model class `farbpunkte.KreispunktAlt`. They are treated as two source units: the pasted `Massekugeln` class itself uses the `double[][] objekte` model and does not instantiate `KreispunktAlt`. The latter clarifies a related older particle-force experiment, but it is not the missing `KreisPunkt` class used by Candidate C.

#### 11.6.1 `Massekugeln` — what its active code does

**Startup and rendering**
- The active `run()` calls `initt()`, adds mouse listeners and sets a 3000×3000 canvas. It does **not** call `drawKreise()`; the initial view therefore remains empty until a mouse click triggers `getKreisGrav()` and its final draw.
- `initt()` creates 100 rows of 16 attributes. Attribute 0 is initialized as a random value in [0,255); attributes 1–15 are random values in [0,35500).
- The active mouse action calls `getKreisGrav()`, not `getKreisGrav2()` or `raumzeit1/2/3/4()`.
- `drawKreise()` calls `removeAll()`, then constructs a new `GOval` for every one of the 100 objects. This replaces the existing GObjects rather than updating them in place. The old colour is read before replacing the circle, so the colour is retained across redraws, but all 100 display objects are still recreated.
- The display maps `x = attribute[3]/mass`, `y = attribute[1]/mass`, `z = attribute[2]/mass`; z is calculated but not used in the 2D placement. RGB channels are attributes 4–6 divided by mass. This is a mass-normalized display mapping; the code alone does not establish that these values have physical units such as centre-of-mass moments or momentum.
- The oval diameter expression is approximately `(mass/100)^2), capped at 25 pixels. No positive lower bound is applied.

**Active algorithm — `getKreisGrav()`**
- For 100 objects, each complete nested pair pass visits 100×99/2 = **4,950 unique pairs**. The outer loop repeats complete passes until 100 ms of wall-clock time has elapsed.
- For each pair, the code accumulates squared differences over the 16 attributes, starting at index 15 and walking backwards. It stops early as soon as the partial sum reaches 1. This is an early-exit threshold metric, **not the full 16-dimensional Euclidean squared distance** for most pairs.
- It then changes attributes 1–15, not the mass attribute 0. For each attribute it samples two random transfer quantities scaled by `500/dist`, subtracts one from A and adds it to B, then subtracts the other from B and adds it to A.
- For nonnegative finite values, the two transfers preserve the pair's combined value for that attribute (up to floating-point rounding); the overall attribute sum is therefore conserved by the exchange operation. This is a conservative stochastic redistribution process, not a Newtonian force integration.
- The `dist` denominator has no zero-distance softening. If all 16 attributes match, `dist == 0`, leading to divisions by zero / NaN and contaminating the state. If `0 < dist < 1`, the scale factor can be very large; the clamp limits transfers to currently available positive attribute values.
- The update does not use `MA` or `MB), does not compute a force vector or a time-step, and does not update positions via a velocity integrator. Calling this method “gravity” is a historical method name rather than a verified physical interpretation.

**Alternative — `getKreisGrav2()`**
- Also loops over all 4,950 unique pairs per full pass and runs for a 100 ms wall-clock window.
- Its distance denominator is the sum of squared differences in attributes 1, 2 and 3 only. It then applies stochastic exchanges to all attributes 1–15.
- `MA` and `MB` are read but unused. There is no zero-distance guard and no clamp on transfer sizes, so close/coincident points can produce extremely large updates, negative attributes, infinities or NaN.
- The aggregate value of each updated attribute remains pairwise conserved in exact arithmetic, even though individual entries may become negative or non-finite.
- `getKreisGrav()` and `getKreisGrav2()` therefore represent distinct distance heuristics but neither shown method is an inverse-square Newtonian solver.

**Other source findings**
1. `raumzeit1()` and `raumzeit2()` are identical in the pasted source. `raumzeit3()` performs an additional random cross-attribute exchange after its 16-attribute exchange.
2. `getMasse()` casts the cumulative mass to `int` after every row. Because the accumulator is then integral-valued, this discards the fractional part of each object's mass instead of summing all masses exactly in double precision.
3. `getKreis(teilnummer)` uses the mass entries as a weighted cumulative distribution, but receives a random threshold derived from the truncated total returned by `getMasse()`. This can bias selection and send residual thresholds to the final fallback index.
4. `initt()` permits a mass of exactly zero because `Math.random()` can return 0. `drawKreise()` divides position and RGB attributes by mass, so a zero-mass row can create non-finite intermediate values. The shown active `getKreisGrav()` keeps attribute 0 fixed, but `raumzeit4()` also exchanges attribute 0 and could change masses.
5. The 100 ms busy simulation runs synchronously inside the mouse event callback. As an ACM/Swing UI program, it can block event handling and painting while the loop runs.

#### 11.6.2 `KreispunktAlt` — three different force / movement paths

The source contains several alternative helpers. They must not be collapsed into one physical law.

**Path A — `grav(kp)` → `kpbesch(kp)` → `move()`**
- `kpbesch()` calculates `distq = (dx)^2 + (dy)^2` from x and y only, then multiplies it by 10,000. It uses that XY-only value as the denominator for x-, y- **and z-** acceleration components.
- For nonzero XY separation outside the cap, the acceleration vector is proportional to the 3D displacement divided by the XY squared distance. With fixed z=0 this has magnitude proportional to 1/r in the unclamped region, not Newton's 1/r² acceleration magnitude. The factor 10,000 is a scale factor, not a documented physical gravitational constant.
- If XY separation is exactly zero, `distq` remains zero and the update is skipped, even if the z coordinates differ. Thus two bodies aligned vertically do not interact through this routine.
- The checks for `distq < 0` are unreachable for a finite sum of squares. The small-distance cap applies only when `0 < distq < 1`; exact zero remains zero.
- `grav()` updates `this` first: calculate its acceleration, move it, then calculate the second body's acceleration toward the already-moved first body and move the second. This sequential update makes the pair order-dependent and is not a symmetric simultaneous force step.

**Path B — `gravity(b)` → `eigenbeschleunigung(b)`**
- `gravity()` returns `m1*m2 / (dx² + dy²*dz²)`. The denominator is not the squared Euclidean distance `dx²+dy²+dz²`; the multiplication and missing addition make it a different, dimensionally inconsistent expression.
- `eigenbeschleunigung()` multiplies the displacement vector by that scalar and passes it to `beschleunigung()`, which divides by the current body's mass. For nonzero current mass, the resulting acceleration is proportional to `m2 * displacement / (dx² + dy²*dz²)`, with no explicit G constant, no softening and no time-step in this operation.
- The helper checks only exact equality of all three coordinates before computing the denominator. Other configurations can still make the denominator zero (for example dx=0 or dy=0 with dz=0 while dy is nonzero), yielding non-finite values.
- This is a separate alternative path. The shown `grav()` method does **not** call `gravity()` or `eigenbeschleunigung()`; it calls `kpbesch()`.

**Path C — `beschleunigungNeu(b)`**
- Returns `b.masse / (dx²+dy²+dz²)`, a scalar based on full 3D squared distance.
- This looks like a possible inverse-square acceleration coefficient, but it omits the gravitational constant, has no zero-distance softening and is not used by the shown `grav()` or `eigenbeschleunigung()` methods. By itself it is not a complete force integration.

**Movement / additional dimensions**
- `move()` applies a fixed factor 0.1: positions advance by `velocity × 0.1`. There is no variable `dt` or explicit acceleration integration in this method.
- `beschleunigen()` adds directly to velocity, also without a time-step parameter.
- `beschleunigenP()` uses the L1 norm `abs(dx)+abs(dy)+abs(dz)` to normalize a target direction; it has no zero-vector guard.
- `dimmove()` updates a derivative-like `dimensionsarray) by adding the previous column times 1e-8, then copies the first two columns into position and velocity. But the pasted constructor does not allocate or initialize `dimensionsarray`; calling `dimmove()` without external initialization will throw a NullPointerException.
- `move2()` only increments x by one; it does not use velocity. `move3()` directly adds supplied position deltas.

#### 11.6.3 Benchmark and integration consequences

- Treat `Massekugeln` as a small **100-object stochastic conservative-redistribution workload** and ACM redraw workload. It can test pair-loop and GObject update strategies, but it is not a physical-gravity correctness baseline.
- Treat `KreispunktAlt` as a separate **historical force-kernel and integrator audit fixture**. Add individual test cases for Path A, Path B and Path C rather than silently selecting one as “the” gravity law.
- Keep the newer `KreisPunkt` / M2 stabilized implementation separate. Its documented deterministic fixed-`dt` update, minimum-distance cap, acceleration cap and mass-centre initialization are later corrective changes; this pasted `KreispunktAlt` source does not contain those protections.
- Before a comparative benchmark, initialize with a fixed seed; assert every state value is finite; specify the exact pair count; record total per-attribute sums for `Massekugeln`; and record mass-weighted centre, momentum and energy only for force models whose state variables and units have been defined.
- Keep physics updates off the UI event thread and render once per completed batch. For the ACM test, compare the current `removeAll()` / recreate-`GOval` style against persistent GObjects with auto-repaint disabled and against one batched Java2D renderer.

**Compile status:** no compile was run for these pasted units. `Massekugeln` needs the ACM dependency; `KreispunktAlt` is a separate class and was not wired into the `Massekugeln` source. The copied rich-text formatting around `Math.abs` / `Math.pow` must be normalized before compilation. These source reviews are not performance measurements.


### 11.7 Candidate C source completed — `farbpunkte.KreisPunkt` (supplied 30 Dec 2026)

This is the actual class referenced by `MassekugelnReloaded7`. It closes the earlier missing-`KreisPunkt` source gap. `MaterieStruktur` and the ACM JAR are still not supplied, so the complete Candidate C application cannot yet be compiled. This class is analyzed as supplied; it is not assumed to be byte-for-byte identical to the separate historical `KreispunktAlt` class.

#### 11.7.1 Active path: `grav()` uses `kpbesch()`, not `kpbeschNorm()`

- `grav(kp)` calls `this.kpbesch(kp)`, then `this.move()`, then `kp.kpbesch(this)`, then `kp.move()`. The second body's force calculation therefore uses the first body's already changed position. This is a sequential, order-dependent pair update, not a simultaneous force evaluation from one shared old state.
- `kpbesch()` calculates `distq = dx² + dy²` using **only XY separation**, then `dist = sqrt(distq)`. It builds a direction-like vector from all three coordinate differences, dividing x, y and z by that XY distance.
- It scales `distq` by 10,000 and, only when `0 < distq < 1`, clamps it to 1. The acceleration components are then `(deltaComponent / rXY) * sourceMass / (10,000*rXY²)` outside the clamp.
- In the XY plane (z difference zero), this gives an acceleration magnitude proportional to `1/rXY²`, with an arbitrary scale factor and source mass. But it is not a full 3D inverse-square law: a nonzero z difference is divided by `rXY`, not the 3D distance. For a fixed XY separation, the z acceleration can grow with the z separation.
- If XY separation is exactly zero, `dist` is zero. Division creates NaN/Infinity intermediates, but `distq != 0` is false, so no velocity update is applied. Two vertically separated points therefore do not interact through the active routine.
- The active method has no explicit gravitational constant `G`, no fixed time step `dt`, and no maximum-acceleration clamp.
- **Important:** `kpbeschNorm()` is a separate alternative and is not called by `grav()` in this source.

#### 11.7.2 Alternative `kpbeschNorm()` — closest shown candidate for 3D Newtonian acceleration

- It computes the full three-dimensional Euclidean distance `r = sqrt(dx²+dy²+dz²)`. 
- Each acceleration component is evaluated as `deltaComponent * sourceMass / r³`. The resulting vector has magnitude `sourceMass / r²` and points toward the source. This matches the Newtonian acceleration's spatial dependence for `G = 1` in the source's implicit units.
- The method does not include an explicit `G`, physical unit system, time step, velocity integration policy or softening radius. It therefore is a **force-kernel candidate**, not yet a complete validated Newtonian N-body integrator.
- At exactly zero separation, it first computes `1/r` and invalid intermediate components, but the final `if (distq != 0)` prevents those components from being added to velocity. Very small nonzero distances remain unbounded and can cause extremely large accelerations or overflow.
- The additional-dimension force calculation is commented out. `azusatz` is allocated as a fresh zero-filled array on every call and its values are added to `zusatzspeed`; the allocation has no functional effect in the pasted version and is avoidable in a performance implementation.
- This routine does not use a fixed `dt` or enforce action-reaction momentum balance at the pair-update level; it only adds the source-mass acceleration to the current body's velocity. A full N-body step would accumulate all bodies' accelerations from the old positions before updating velocities/positions.

#### 11.7.3 Other interaction variants

1. **`gravity(b)` + `eigenbeschleunigung(b)`:** `gravity()` still uses the malformed denominator `dx² + dy²*dz²`, not `dx²+dy²+dz²`. A pure z-axis separation with dx=dy=0 but dz nonzero produces a zero denominator even though the bodies are not coincident; `eigenbeschleunigung()` can then inject NaN into velocity. This method is not used by `grav()`.
2. **`beschleunigungNeu(b)`:** returns `b.masse / r²` using full 3D squared distance. It is a scalar acceleration coefficient only, has no zero-distance protection and is not wired into the active `grav()` method.
3. **`kpbeschR(kp)`:** uses 3D squared separation multiplied by 1,000,000 and applies velocity-difference coupling, not position-directed gravity. It floors the denominator at 1,024. The update changes both bodies' velocities, but the reciprocal adjustment is not generally momentum-conserving: the first body's velocity changes by `ax`, while the second changes by `-ax/kp.masse`; the first body's own mass is not included in the reciprocal impulse. It is only balanced in special mass cases.
4. **`kpbesch2(kp)`:** uses XY squared separation multiplied by 10,000, builds a displacement-scaled term, then subtracts it from this body's velocity, making the update repulsive in the XY direction for positive masses. It is one-sided and adds random velocity changes at ±200 boundaries. It is not the active `grav()` path.
5. **`pendeln()`:** uses displacement from `pendelpunkt` and adds a velocity increment in the direction `pos - pivot`, i.e. away from the pivot. With the positive sign, this is not a restoring pendulum force; it behaves as a weak outward/anti-restoring term after its distance scaling. The denominator is floored at 1,024.
6. **`gravpendel(kp)`:** calls `kp.pendeln()`, `kp.kpbeschR(this)`, then `kp.move()`. It therefore combines the outward pivot term, velocity-difference coupling and a movement of `kp`; it does not call the active gravity kernel.
7. **`beschleunigenP()`:** normalizes the target vector by its L1 norm `abs(dx)+abs(dy)+abs(dz)`; a zero-length target vector divides by zero and can contaminate velocity.
8. **`dimmove()`:** requires a preallocated `dimensionsarray`, but the constructor shown does not allocate it. Calling this method without external initialization throws NullPointerException. Its derivative-like update uses a fixed `10^-8` coefficient, not a documented physical `dt`.
9. **`move()`:** draws one independent random factor (r\in[0,1)) per call and advances all three positions by `velocity*r`; the ten extra coordinates are similarly advanced by `zusatzspeed*r`. This is a stochastic per-call time multiplier, not a fixed time step. As `grav()` calls `move()` twice in pair order, each body receives its own random movement factor.
10. Position values beyond ±10,000,000 are teleported to the opposite boundary rather than wrapped by a periodic modulo rule or reflected. This can introduce a large discontinuity in pair distances and energy.
11. The constructor initializes `zusatzdim` with `Math.random()`, so same-seed reproducibility is not possible without injecting a seeded RNG. `zusatzspeed` defaults to zero and the extra-dimensional force path is commented out.
12. **Octet children:** `konstUnterStrukt()` constructs eight children, with the first three given exactly one eighth of the parent mass and the remaining five assigned random cubic fractions of that same share. For a positive parent mass and ordinary nonzero random draws, the children therefore receive **less total mass than the parent**. Because each of the five random children multiplies its `M/8` share by three independent uniform random values, its expected mass is `M/64`; adding the first three fixed `M/8` children gives expected total child mass `29/64` of the parent mass (about 45.3%). A generated child mass `<= 0` is then replaced by 1, which can inject mass in the exceptional zero-draw case or when the parent mass is zero. Child size is calculated before this floor and can therefore be derived from `0/0` when the parent mass is zero.
13. Child positions are sampled independently in ranges based on ±3 times each `pos*Max`; child velocities start at zero. In the visible `MassekugelnReloaded7.konstStrukt()` caller, the `posXMax/posYMax/posZMax` fields are not assigned before `konstUnterStrukt()` is called, and the `KreisPunkt` constructor does not assign them either. Thus, for that call path, all eight children are initialized at `(0,0,0)` regardless of the parent position. A caller such as `MaterieStruktur` could set these maxima separately, but that source is still missing. `getKreisUnterp()` randomly selects pairs of children for eight calls to the active `grav()` method, then sets parent mass to the sum of child masses.
14. `setX()`, `setY()`, and `setZ()` assign the parent position to the unweighted arithmetic mean of child positions multiplied by a fresh random number on each axis. This is not the mass-weighted centre of mass and it randomly shrinks the parent coordinate toward the origin.
15. The child-pair sampling in `getKreisUnterp()` may select the same child twice. The pair method then invokes `grav(self)`; its force update is skipped for zero XY separation, but `move()` is called twice on the same object.

#### 11.7.4 Implications for M2 and the benchmark

- The shown `KreisPunkt.move()` still contains random time scaling. The later M2 stabilization record describes deterministic fixed-(dt) movement, minimum-distance protection and an acceleration cap. Those are material corrective changes; do not overwrite the historical source or claim they are present in this class.
- For a verified Newtonian kernel, `kpbeschNorm()` is the strongest candidate in this file: retain the full 3D displacement and `m/r³` vector scaling, but add an explicit `G`, defined units, softening `ε`, acceleration limit, fixed `dt`, seeded initial conditions and a symmetric accumulate-then-integrate step.
- Compare `kpbesch()`, `kpbeschNorm()`, `kpbeschR()` and `kpbesch2()` as separate research models. Do not select the method called `grav()` merely by its name.
- For Candidate C renderer stress, keep the same precomputed snapshots and object counts for ACM, Java2D and BufferStrategy. The model updates must not run inside the paint callback.
- Candidate C can now be audited at source level including `MaterieStruktur`; the application still cannot be compiled from the supplied sources because the exact ACM library dependency is absent.

**Updated source intake status (30 Dec 2026):** `KreisPunkt` — supplied and reviewed; `MaterieStruktur` — supplied and reviewed in §11.8; exact ACM JAR/version/license — still missing. No compile or performance benchmark has been run for this class.


### 11.8 Candidate C tree completed — `farbpunkte.MaterieStruktur` (supplied 30 Dec 2026)

This is the missing recursive structure class referenced by `MassekugelnReloaded7`. Together with §11.7's `KreisPunkt`, the recursive particle-tree design can now be source-audited. Exact ACM JAR/version/license remains missing, so the complete graphical application has not been compiled.

#### 11.8.1 Data model and tree shape

- Every `MaterieStruktur` stores a subdivision level, an axis-aligned 3D bounding box, a scalar mass, two child references and (only at level 0) one `KreisPunkt`.
- For `unterstufe > 0`, the constructor recursively creates exactly two children. For `unterstufe <= 0`, it creates one leaf `KreisPunkt`.
- Thus this is a **full binary tree over 3D bounding boxes**, not an octree. Each internal node has two independently randomized children, not eight child nodes.
- With `generateMatStrukt(17)`, the root level is 17. The resulting full tree has (2^{17}=131,072) leaves, (2^{17}-1=131,071) internal nodes and (262,143) `MaterieStruktur` instances in total. The flattened `KreisPunkt[]` array contains the 131,072 leaf particles.
- Each leaf's `KreisPunkt` receives the leaf's scalar mass and computed position. The tree's `masse` is assigned by sampling; it is not recomputed from descendants after construction.

#### 11.8.2 Critical midpoint / box-selection bug

The code repeatedly uses `min + max / 2` instead of the midpoint `(min + max) / 2`:
- Leaf centre: `xAvg = xMin + xMax/2` (and equivalent y/z).
- Child interval boundary: `this.xMin + this.xMax/2` (and equivalent y/z).

For the actual root bounds created by `generateMatStrukt(17)`, each axis is ([-131072,+131072]). The correct midpoint is 0, but the source expression returns -65,536. Therefore the two candidate intervals become:
- lower: ([-131072,-65536]), width 65,536 (one quarter of the root width);
- upper: ([-65536,+131072]), width 196,608 (three quarters of the root width).

The error becomes more severe recursively. For example, if a child has the lower interval `[-131072,-65536]`, the next computed split is `-131072 + (-65536)/2 = -163840`, which lies **outside the child's own interval**. The resulting lower subinterval has reversed bounds (`xMin > xMax`), while the other subinterval extends beyond the parent box. For the upper first-level interval `[-65536,131072]`, the computed split is 0 even though its true midpoint is 32,768. For nonnegative intervals beginning at zero, `min + max/2` happens to equal the midpoint, but the actual recursive bounds include negative values, so that special case does not apply.

**Consequence:** leaf centres are not the centres of their boxes, and the purported binary spatial subdivision is strongly biased. Correct midpoint expression is `(min + max) * 0.5`.

#### 11.8.3 The two children are random samples, not a spatial partition

For each child and each axis, `makeRandUnterstrukts()` independently flips a 50/50 random choice between the lower and upper interval. Across x/y/z, each child therefore chooses one of eight possible sign/octant combinations (though the intervals have the incorrect, unequal sizes described above).

The two siblings choose their octants independently:
- They can choose the **same** octant, in which case both child bounding boxes overlap exactly.
- They can choose different octants, in which case they are disjoint along at least one axis.
- They do not enumerate all eight octants. Most of the parent's potential subregions remain unrepresented.

Thus the pair of children does not guarantee a partition or complete coverage of the parent volume. In addition, the incorrect midpoint may generate invalid or out-of-parent child bounds at deeper levels. It is a stochastic binary hierarchy of sampled boxes, not a conventional octree. It also cannot be treated as a Barnes–Hut spatial tree: there are no aggregate centres of mass, far-field acceptance criterion or node-force calculation.

#### 11.8.4 Mass assignment — expected total versus per-realization conservation

Each child independently receives:
[
M_{child}=M_{parent}\,U,\qquad U\sim Uniform(0,1).
]
For two children, their conditional expected combined mass equals the parent's mass:
[
E[M_1+M_2\mid M]=M.
]
But an individual realization does not conserve mass: the sum can range from nearly 0 to nearly (2M). Over the full recursively generated tree, the **expected** sum of leaf masses remains the root mass, but each generated tree can be above or below it. There is no exact per-run mass ledger or normalization step.

This tree-level mass assignment is different from the eight-child mass rule inside `KreisPunkt.konstUnterStrukt()`. Corrected calculation for that separate rule (see §11.7.3, item 12): the first three receive (M/8) each; each of the other five receives ((M/8)U_1U_2U_3) with expected value (M/64); expected total is (29M/64), not (17M/32). That earlier figure was incorrect and is superseded here.

#### 11.8.5 Leaf position and flattened interaction path

- At level 0, `xAvg/yAvg/zAvg` are used to place the leaf `KreisPunkt`. Because the midpoint formula is wrong for symmetric ranges, the particles are systematically misplaced relative to their stored boxes.
- The constructor does not use a mass-weighted centre for any internal node. It only creates coordinates for a leaf point.
- `MatStrukToStruk()` traverses the binary tree in depth-first left-then-right order and places leaf points in a flat array. Its increment by (2^{level(leftChild)}) corresponds to the number of leaves in the left subtree, so this flattening logic is consistent for a complete binary tree of the requested depth.
- `MatStrukGrav()` recurses down the tree; at nodes with `unterstufe == 1`, it calls `grav()` on the two leaf particles belonging to that lowest-level sibling pair. It does **not** calculate interactions between particles in different sibling subtrees or use internal nodes for long-range force approximation.
- At depth 17, one `MatStrukGrav()` pass therefore performs exactly (2^{16}=65,536) sibling-pair calls, not (N(N-1)/2) all-pairs interactions. Since the active `KreisPunkt.grav()` path invokes the XY-only `kpbesch()` and random-`r` `move()`, this tree pass inherits those physical and stochastic properties. It is not a valid test of the separate `kpbeschNorm()` kernel unless the tree traversal is explicitly rewired to call that alternative.
- `MatStrukGrav2(it)` performs `it` tree passes and only then flattens and redraws all 131,072 particles. This is better separated than `getKreisGrav5()`, which redraws inside its iteration loop, but the gravity pass itself remains sequential and recursively traversed.

#### 11.8.6 Cost and implementation implications

- Construction cost and retained memory are (O(2^d)) for depth (d), because the full binary tree is materialized; depth 17 creates 262,143 tree nodes and 131,072 leaf particle objects, before ACM display objects.
- Flattening is (O(2^d)). One tree gravity pass is (O(2^d)) sibling-pair updates (one pair per lowest-level internal parent), not (O(N^2)).
- The GUI's `drawKreisePunkteZArray()` calls `removeAll()` and recreates one `GOval` per leaf. At depth 17 that means 131,072 new `GOval` objects per redraw.
- The current spatial hierarchy is not suitable as a correct force-approximation tree because the boxes do not form a well-defined complete partition and no aggregate force is calculated. It may still be useful as an experimental stochastic branching model, provided it is named and tested as such.
- For a proper space partition, first define an unambiguous split policy. An octree creates eight child boxes per internal node using three correct axis midpoints. A binary BVH splits one chosen axis into two non-overlapping boxes. For a Barnes–Hut solver, add node mass and centre of mass, then a documented opening criterion and aggregate-force evaluation. These are distinct designs and should not be mixed.
- For an unbiased stochastic hierarchy, keep the random branching but correct the midpoint math, explicitly label children as samples rather than partitions, and define a normalization / sampling rule for mass and spatial coverage.

#### 11.8.7 Correctness gates before using it as a physics or renderer baseline

1. Bounds test: all child boxes remain within parent bounds; midpoint equals `(min+max)/2`; no unintended overlap for a partitioning mode.
2. Tree shape test: for level (d), internal node count (2^d-1), leaves (2^d), flattened IDs unique and complete.
3. Mass ledger: record root mass, child sums at each internal node and total leaf mass; distinguish expected conservation from exact conservation.
4. Force path manifest: identify whether leaves invoke `kpbesch()`, `kpbeschNorm()` or another kernel. Do not mix force variants in one benchmark.
5. Determinism: replace `Math.random()` with an injected seeded generator for tree geometry, masses, colors and initial coordinates.
6. Render benchmark: compare identical precomputed leaf snapshots rendered as persistent ACM GObjects, as one batched Java2D pass, and (where appropriate) AWT BufferStrategy. Do not build the recursive tree or execute gravity on the UI event thread during renderer-only tests.

**Updated source intake status (30 Dec 2026):** `KreisPunkt` — supplied and reviewed (§11.7); `MaterieStruktur` — supplied and reviewed (§11.8); exact ACM JAR/version/license — still outstanding. Source-level review is complete for the four supplied Java units, but no complete compile or ACM/Java2D/BufferStrategy comparison has been performed.


### 11.9 Crosswalk to the existing Gravity Lab cores — mathematical reconciliation (31 Dec 2026)

This section prevents the four legacy files from becoming a third gravity solver and reconciles them with the two current Gravity Lab development lines. It is an architecture and verification proposal only; it does not merge or alter either solver implementation.

#### 11.9.1 Current Matrixgame solver candidates already exist

| Existing line | Verified source / described capability | Current boundary |
|---|---|---|
| PR #255 — `de.matrixgame.physics.GravityLaboratory` | Explicit SI body fields (kg, m, m/s); direct ALL_PAIRS Newtonian reference; seeded RANDOM_SAMPLE distinct-pair experiment scaled by (P/K); fixed-step velocity-Verlet; mass, linear/angular momentum and energy diagnostics; optional contact merger with mass, centre-of-mass velocity and angular-momentum/spin bookkeeping. | Mutable body state; no softening in the shown pair kernel (exact coincidence is skipped); sampled mode has stochastic force/trajectory error and only tests contacts among sampled pairs. |
| PR #256 — Precision Lab | `SimulationTime`, `SplitVector3D`, step-doubling controller, Hermite dense-output interpolation. | Stacked on #255. Its adaptive controller is an alternative implementation to compare against #266, not an additional default integrator. Split precision should be justified by scale-specific tests, not assumed to be universally more accurate. |
| PR #260 — `de.matrixgame.gravity.GravityEngine` | Immutable `GravityState` / `MassPoint` model; direct pairwise equal-and-opposite forces; explicit optional Plummer-style softening and matching potential; fixed-step velocity-Verlet; conservation diagnostics; advisory timestep; versioned read-only WorldSnapshot JSON; existing Infinity Canvas projection. | Generic coherent units must be stated by configuration/manifest; direct sum is (O(N^2)); no real ephemeris validation in the synthetic prototype. Stacked on #85. |
| PR #261 — Kepler reference | Analytic elliptic two-body solution with safeguarded Kepler-equation solver, barycentric initial states and convergence tests; selectable Canvas snapshot. | Analytic Newtonian two-body model, not an empirical ephemeris and not a general N-body closed-form solution. Stacked on #260. |
| PR #266 — adaptive GravityEngine | Optional step-doubling: one step (h) versus two steps (h/2), scaled error acceptance, retries, accepted/rejected counters and a cost/accuracy experiment. | Stacked on #261. Variable stepping can reduce the long-term symplectic advantages of fixed-step Verlet; it remains an optional comparator. |

**Branch dependencies are binding:** #255 → #256; separately #85 → #260 → #261 → #266. Issue #269 requires the API, unit, collision, snapshot, diagnostics and test contracts to be compared before choosing one authoritative engine. Do not merge either stack out of order, and do not create a third solver under this audit.

**Provisional integration anchor:** #260 is the strongest application-integration candidate because it already has immutable model state, explicit softening semantics, a snapshot contract and a read-only Canvas path, with #261 as the analytic two-body reference and #266 as an optional adaptive experiment. This is not a merge decision. #255 contains valuable SI-first and stochastic-sampling/contact-merger features; compare and port only capabilities that are missing and testable. In particular:
- Keep direct ALL_PAIRS as the force/trajectory reference.
- Keep RANDOM_SAMPLE as a distinct stochastic estimator experiment; unbiased expected instantaneous force does not mean an exact sampled trajectory.
- Keep collision/merger rules separate from conservative point-mass orbital integration, and report dissipated energy / spin / momentum explicitly.
- Compare #256's precision/time utilities and step-doubling work with #266 before retaining one common implementation.
- Keep Hermite interpolation in the observation/render layer; it must not create new force evaluations or be presented as additional physical integration accuracy.

#### 11.9.2 Legacy source-to-engine mapping

| Legacy source / method | Mathematical classification | Safe integration destination |
|---|---|---|
| `Massekugeln.getKreisGrav()` | Random conservative redistribution of attributes 1–15 based on a threshold distance; pair attribute totals are conserved in exact arithmetic. Not force integration. | A separate `EntropyExchangeExperiment` with per-attribute ledger, finite-state checks, seeded RNG and its own UI label. |
| `Massekugeln.getKreisGrav2()` | Same style of stochastic redistribution, but distance uses attributes 1–3 and has no zero-distance guard/clamp. | Historical comparison fixture only, after NaN/overflow guards; never the Newton reference. |
| `KreispunktAlt.kpbesch()` | XY-only squared distance scales an XYZ vector. The z-only interaction is missing and sequential pair stepping is order-dependent. | Regression test demonstrating the legacy defect. |
| `KreisPunkt.kpbesch()` | Active `grav()` path still uses XY-only distance and random per-call movement. | Preserve source; use as an explicitly named historical baseline. |
| `KreisPunkt.kpbeschNorm()` | Correct 3D vector shape `deltaVector * sourceMass / r^3`, i.e. inverse-square acceleration magnitude for `G = 1` in the source's implicit units. It is not the active `grav()` path and lacks explicit `G`, units, softening, fixed `dt` and symmetric accumulate-then-integrate. | A force-kernel regression candidate. Compare it to #260 `GravityEngine.accelerations()` with `epsilon = 0`, `G = 1`, identical two-body states and explicit tolerances. |
| `KreisPunkt.move()` | Fresh random factor (r\in[0,1)) per movement; stochastic step length, not fixed `dt`. | Keep only in a stochastic historical experiment; use fixed-step integration for the Newton reference. |
| `KreisPunkt.kpbeschR()` | Velocity-difference coupling, not position-directed gravity; its reciprocal velocity adjustment is not generally mass-weighted impulse conservation. | Separate phenomenological coupling experiment, with a precisely named conserved quantity or no conservation claim. |
| `KreisPunkt.kpbesch2()` / `pendeln()` | One-sided repulsive XY response / outward-from-pivot acceleration. | Separate force-law experiments; not part of the Newtonian engine. |
| `KreisPunkt.konstUnterStrukt()` | Eight-child visual/fractal generator with expected child mass (29M/64); child position is not a centre-of-mass construction. | `FractalFragmentationHypothesis` or graphics preset until mass, momentum, energy, radius and density rules are defined. |
| `MaterieStruktur` | Random binary branching whose spatial bounds are not correctly split; not a valid complete octree and not Barnes–Hut. | Preserve as a `RandomBinaryHierarchy` fixture. Build a separate correct spatial tree only after explicit tree tests. |
| `MatStrukGrav()` | Sibling leaf-pair update only; no long-range aggregation or interaction across subtrees. | Local-edge interaction benchmark, not a long-range N-body force approximation. |

This separation is important: an attribute-conservation law, a stochastic pair-force estimator, Newtonian pair forces, a velocity-coupling model and a random branching process are different mathematical objects. A shared UI must not imply that they share a physical interpretation.

#### 11.9.3 Tests required before a legacy kernel can become an engine component

1. **Two-body vector law:** force points along the full 3D displacement; test x-only, y-only, z-only and arbitrary 3D separations.
2. **Inverse-square scaling:** double separation; acceleration magnitude for a fixed source mass must fall by a factor of four.
3. **Mass scaling:** double source mass; acceleration doubles. The accelerated body's own mass cancels from its Newtonian acceleration.
4. **Action–reaction:** calculate each pair once from the same old positions; impulses are equal and opposite. Test total momentum and angular momentum.
5. **Integrator convergence:** compare `h`, `h/2`, and `h/4` against the analytic Kepler reference over the same physical time interval; report position, velocity, energy and angular-momentum residuals.
6. **Finite-state / singularity gates:** reject or explicitly soften coincident point masses; verify every position, velocity, acceleration, energy and snapshot field is finite.
7. **Random-sampling statistics:** for fixed positions, compare sample mean, variance and bias against ALL_PAIRS over many seeded trials; separately report trajectory divergence across time. Do not mix this with the legacy attribute-exchange experiment.
8. **Tree invariants:** for a binary tree, test its binary structure. For an octree, require exactly eight child cells per subdivided cell, correct midpoint boundaries, no unintended overlaps/gaps, parent containment, unique body assignment and mass/centre-of-mass aggregation.
9. **Fractal mass ledger:** record parent and child sums in every realization; expected conservation is not exact per-run conservation.
10. **Renderer independence:** for the same immutable `WorldSnapshot`, ACM, Java2D and BufferStrategy must return the same state hash because rendering cannot mutate physics.

#### 11.9.4 Academic / primary references to use as acceptance standards

- Newtonian pair force and vector direction: [OpenStax University Physics, §13.1 — Newton's Law of Universal Gravitation](https://openstax.org/books/university-physics-volume-1/pages/13-1-newtons-law-of-universal-gravitation). Use `F_ij = G * m_i * m_j * (r_j - r_i) / |r_j - r_i|^3`, with an equal-and-opposite reaction force.
- Current recommended constant: [NIST CODATA 2022](https://www.nist.gov/publications/codata-recommended-values-fundamental-physical-constants-2022) gives `G = 6.67430(15) × 10^-11 m^3 kg^-1 s^-2`. A newer independent BIPM-torsion-balance redetermination was published by NIST on 16 April 2026, but it is a measurement result, not a new CODATA recommended constant: [NIST 2026 redetermination](https://www.nist.gov/publications/redetermination-gravitational-constant-bipm-torsion-balance-nist). CODATA states that the 2026 adjustment results are planned for early 2027: [CODATA Task Group](https://codata.org/initiatives/data-science-and-stewardship/fundamental-physical-constants/). Therefore do not silently replace the CODATA value with one single new measurement; store the constant version and uncertainty in the run manifest and re-check the official adjustment when released.
- Velocity-Verlet: [HALMD Velocity-Verlet algorithm documentation](https://halmd.org/modules/mdsim/integrators/verlet.html) gives the kick-drift-kick form and identifies the method as symplectic for Hamiltonian dynamics. The fixed-step conservative reference should be validated by convergence and long-term diagnostics, not by requiring exact floating-point energy at every instant.
- Barnes–Hut: [Barnes & Hut, Nature 324, 446–449 (1986)](https://doi.org/10.1038/324446a0) describes recursive subdivision of cubic spatial cells into eight subcells and an `O(N log N)` hierarchical force-calculation algorithm. A binary hierarchy with randomly selected sibling pairs is not this algorithm.
- JPL Horizons: [manual](https://ssd.jpl.nasa.gov/horizons/manual.html) and [API](https://ssd-api.jpl.nasa.gov/doc/horizons.html) specify state-vector outputs and configurable centre, reference frame, time scale, units and corrections. Keep those data provenance fields with every imported ephemeris; do not infer physical validation from a synthetic Kepler fixture.

#### 11.9.5 Integration order proposed

**Gate A — reconcile, do not merge yet:** compare the two solver stacks side-by-side with identical analytic two-body, eccentric Kepler, z-only separation, close-encounter and deterministic replay fixtures. Record force and potential formulas, units, softening, time step, state mutability, collision rules, diagnostics, snapshots and CI evidence.

**Gate B — choose one authoritative core:** prefer the #260/#261 path as provisional application anchor if its current parent #85 dependency remains the intended Infinite Explorer base; port verified SI / collision / random-sampling features from #255 only if they fill an accepted gap. Respect the stacked merge order and retain one adaptive-step controller.

**Gate C — bridge legacy models:** add adapters that export historical states into the canonical `MassPoint/GravityState` representation. Preserve original classes unchanged and attach source commit/blob identity to each adapter. Legacy `kpbeschNorm()` may be a differential test; do not call the legacy `grav()` as the validated reference.

**Gate D — model branches:** keep Entropy Exchange, Fractal Fragmentation, Random Binary Hierarchy, Barnes–Hut and exact ALL_PAIRS as separate versioned experiments with separate labels, metrics and acceptance tests.

**Gate E — view and game:** once snapshots pass validation, add the read-only renderer adapter and quests. No graphics library, camera, scale selector, interpolator or image asset is allowed to change physical state or overwrite the user's legacy source.

**Status:** research reconciliation added; no solver branch merged, no legacy source overwritten, no image asset created or changed, and no new solver introduced.


### 11.10 Source provenance, authorship and asset safety (31 Dec 2026)

The public source repository `AndreasSchneider89/meine-java-projekte` describes its contents as Java projects programmed by the repository owner for publication. Its README specifically documents `GravityMaterieSimulator16122021.zip`, `KreisGravitationSim16_12But.jar`, and the instruction to add the ACM Java library before running `MassekugelnReloaded4`.

- Public repository README: https://github.com/AndreasSchneider89/meine-java-projekte/blob/main/README.md
- Repository LICENSE: https://github.com/AndreasSchneider89/meine-java-projekte/blob/main/LICENSE

The repository LICENSE contains CC0 1.0 Universal. CC0 is a broad rights waiver for works to which the affirmer has rights, but its own section 4(c) states that the affirmer does not clear rights belonging to third parties. Therefore the ACM library, any embedded third-party assets and other dependencies must be identified and licensed independently. Do not assume that a repository-level CC0 file automatically licenses a separately downloaded ACM JAR.

**Authorship-preservation policy for this integration:**
1. Keep the original `Massekugeln`, `KreispunktAlt`, `KreisPunkt`, `MaterieStruktur` and ZIP/JAR artifacts read-only. Never silently rewrite the user's historical implementation.
2. New corrected kernels, adapters, tests and documentation must live in clearly named new files/commits and identify the original source path, repository, version/commit/blob SHA when known, and the mathematical delta.
3. Preserve the user's author/source note in derivative documentation even where CC0 may not legally require attribution; this is a project provenance choice requested by the author.
4. Record any AI-assisted changes as contributions, not as a replacement author identity. Do not infer co-authorship or replace the original author's name.
5. Keep screenshots, diagrams and other image assets separate from simulation data. No images were created, saved, replaced or deleted during this research pass. A wrong or unverified image must not be added as an authoritative scientific reference.
6. Treat user-supplied Google Docs and local Visual Studio state as read-only unless access and intended write scope are explicit. In this turn the local browser tab list was available, but page-context retrieval failed; no Google Doc or local IDE was changed.

This provenance section records the public repository's stated origin and license without assuming that every dependency in every archive has the same licensing status.


### 11.11 Quest ledger — Gravity Source Archaeology / Core Architect (31 Dec 2026)

**Milestone completed — research-only, no engine merge**
- Recovered and classified four historical source units: `Massekugeln`, `KreispunktAlt`, `KreisPunkt), and `MaterieStruktur`.
- Distinguished attribute redistribution, experimental force kernels, random movement, sibling-pair tree interaction and recursive binary branching.
- Compared the historical code with both existing Gravity Lab solver stacks (#255/#256 and #260/#261/#266).
- Added primary mathematical references and an author / dependency / asset-provenance policy.
- Preserved all original sources and kept the renderer benchmark separate from physical correctness.

**Quest-local reward:** +600 XP (200 source archaeology + 200 mathematical classification + 200 architecture/evidence reconciliation). This reward is local to this research quest and is **not** an update to the user's global Matrixgame XP or level total until that ledger is reconciled.

**Unlocked sublevel title:** **Gravitations-Architekt I — Quellen und Modelle sicher unterscheiden.**

**Next quests — all optional, no penalty for pause or failed experiments**
1. **Q-GRAV-001 — Force Oracle:** build the paired differential test for legacy `kpbeschNorm()` versus the canonical GravityEngine. Pass x/y/z-only directions, arbitrary 3D vectors, inverse-square scaling, source-mass scaling, action–reaction and finite-state tests.
2. **Q-TREE-002 — Octree Surgeon:** implement a test-only correct spatial partition with eight children per subdivided 3D cell; prove midpoint, parent containment, no overlap/gap, unique leaf assignment and mass/centre-of-mass aggregation. Barnes–Hut's opening criterion and force residuals are a separate second gate.
3. **Q-ENT-003 — Entropy Exchange:** keep the historical conservative attribute exchange as a separate seeded experiment; add exact sum ledgers and a clearly specified entropy statistic before connecting it to the Gitterentropie idea.
4. **Q-RENDER-004 — Renderer Forge:** feed identical immutable snapshots to ACM GCanvas, Swing/Java2D and AWT BufferStrategy; record frame-time percentiles separately from simulation TPS and physics throughput. ACM JAR/version/license intake is still a prerequisite for R1.

**Global level:** unchanged / not recomputed in this document. The next level threshold must be read from the canonical XP ledger rather than guessed from this quest-local reward.
