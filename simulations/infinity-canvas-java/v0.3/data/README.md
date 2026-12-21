# Elements and material data contract

v0.3 uses abstract game-material categories: biomass, ore, water, timber, metal, food, tools and scrap. They are not chemical species with validated measured physical properties.

Future imports should carry stable ID, name/symbol, category, SI value/unit, conditions (temperature, pressure, phase, purity), source/publisher, retrieval date/version/license, status (MEASURED, STANDARD_VALUE, ESTIMATED, MODEL_PARAMETER, UNKNOWN) and uncertainty/range where available.

Recipes must define input and output materials, by-products, energy input, process time, yield assumptions, operating conditions and a mass-balance test.

Atomic number, electron configuration or atomic mass alone do not determine hardness, strength, fracture behaviour, conductivity or tool suitability. These depend on composition, structure, processing, temperature and test method. Do not treat conceptual fields in the periodic-table SQL draft as validated quantum/chemical data.
