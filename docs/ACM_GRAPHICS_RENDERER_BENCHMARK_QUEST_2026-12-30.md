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
