# Matrixgame Infinity Canvas — Economy & Technology v0.3.0

A self-contained Java 17+ / Swing RTS research sandbox. It extends the existing Infinity Canvas prototypes with a reproducible six-faction world, typed resources, economy, production, research, diplomacy, combat, player orders and mass/energy bookkeeping.

## Build and run
- Eclipse: import this folder as an existing project, then run de.matrixgame.infinity.InfinityCanvasApp.
- Windows: Build.bat, then Start-MatrixgameInfinityCanvas-Economy.bat.
- Unix-like systems: ./Build.sh, then java -jar MatrixgameInfinityCanvas-Economy.jar.
- Requires JDK 17+. No ACM or external runtime dependencies.

The companion source archive is MatrixgameInfinityCanvas-Economy-source.zip; the executable JAR is built locally from the included sources.

## v0.3 features
- Six factions, 18 starting agents and seeded resource placement.
- Biomass, ore and water deposits with explicit regeneration / deposit-spawn inputs.
- Materials: biomass, ore, water, timber, metal, food, tools and scrap.
- Production buildings: farm, sawmill, smelter, workshop and recycler.
- Infrastructure: hub, outpost, grove, warehouse, solar array, research lab, barracks and tower.
- Technology tree: Agronomy, Metallurgy, Engineering, Ballistics, Logistics and Ecology.
- Nine autonomous strategy archetypes and a manual PLAYER strategy selectable per agent.
- Human orders: move, gather, attack and guard; manual building placement and research prioritization.
- Diplomacy: war, peace, trade and alliance.
- Kinetic collisions, momentum exchange, damage and an explicit heat account.
- Matter and energy ledgers that report numerical balance residuals.
- 2D and isometric 2.5D canvas views, camera pan/zoom, strategy tournament and inspector.

## Model boundaries
This is a deterministic game model, not a calibrated physical, chemical or ecological simulator. Resource, mass, energy, production and combat values are game-model units. The 2.5D mode is an isometric projection of a two-dimensional world; it is not a full three-dimensional physical simulation.

The matter ledger counts stocks, cargo, structures, agents and debris. Resource regeneration and new deposits are recorded as external matter input. Internal production, construction, trade, recycling and combat transfer material between accounted compartments. The energy ledger counts initial stored energy, solar input, propulsion work, stored energy, kinetic energy and modeled heat. These checks validate bookkeeping consistency under the stated model; they do not prove that the game rules describe real-world thermodynamics.

See NEXT_STEPS.md, RESEARCH_SOURCES.md and data/README.md.
