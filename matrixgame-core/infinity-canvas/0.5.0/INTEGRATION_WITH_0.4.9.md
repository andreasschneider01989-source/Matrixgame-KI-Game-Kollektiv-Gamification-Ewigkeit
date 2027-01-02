# Integration with Infinity Canvas 0.4.9

- Keep the 0.4.9 `World`, `Vec3`, entities, seeded simulation and Matrix Core architecture as the compatible foundation.
- Adapt domain entities to the 0.5.0 `WorldSnapshot` contract. Do not copy camera transforms back into domain positions.
- Use the 2D orthographic renderer as the standard view. The optional third numeric field controls depth sorting and visual encoding only; true XYZ remains available in physics and inspector.
- Route user commands through typed operations / validated changes and record events.
- Preserve the core loop `Observation → Agent.decide → Action → World.step → Feedback → Agent.learn`.
- This branch adds a modular integration prototype; the 0.4.9 main application is not replaced until separately reviewed and merged.
