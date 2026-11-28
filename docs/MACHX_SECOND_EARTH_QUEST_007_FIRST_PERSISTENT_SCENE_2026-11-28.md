# MACHX Second Earth — Quest 007: First Persistent Scene

**Status:** implementation on a dedicated stacked feature branch; draft PR.  
**Base:** Quest 006 branch `feature/machx-second-earth-quest-006-persistent-world`.  
**Scope:** deterministic synthetic landscape, two camera-view observation sets, explicit proposer/critic/integrator stages, Quest 006 world-state fusion, JSON restore and automated tests.

## Implemented

- `persistent_scene.py` defines a fixed eight-object landscape (seed label 42), two distinct camera viewpoints and overlapping visibility.
- Perception emits observations with stable object IDs and source provenance.
- Critic applies an explicit confidence gate.
- Integrator delegates geometric consistency, duplicate handling, event logging and deterministic fusion to Quest 006 `collective_update`.
- Both views integrate into one world containing eight objects. Shared objects retain two observation IDs and both source IDs.
- The world-state JSON round-trip is deterministic; a full replay produces byte-identical JSON.
- `scene-007-reference.json` records the fixture contract and camera visibility.

## Reproduce

From repository root, with Python 3.10+ and standard library only:

```bash
python -m unittest discover -s second-earth -p "test_*.py" -v
```

The existing `second-earth-pilot.yml` workflow already runs this test discovery command on pull requests touching `second-earth/**`, so no parallel workflow or dependency was added.

## Acceptance criteria

1. Two distinct camera views with overlapping and non-overlapping object visibility.
2. Eight stable object identities after integration.
3. At least three shared objects retain provenance from both views.
4. JSON restore preserves the complete state and event history.
5. Re-running the fixture produces identical serialized output.
6. Existing Quest 001–006 tests remain in the same CI gate.

## Explicit limitations

This is a synthetic reference scene. Camera positions and visible-object sets are fixtures; positions are already expressed in the shared world coordinate frame. There is no rendered image, camera projection, depth estimation, image-to-3D reconstruction, learned vision model, mesh renderer, physics solver or Minecraft/Luanti adapter. The confidence values are synthetic scores, not calibrated probabilities. Quest 007 verifies identity, multi-view evidence provenance, deterministic fusion and persistence—not visual reconstruction accuracy.

## Relationship to Quest 006

Quest 007 does not copy or replace the Quest 006 world-state implementation. It imports and reuses `reconstruction.world_state` from the stacked Quest 006 branch. Keep PR #44 and PR #45 as drafts until their independent review and CI gates are complete. This Quest 007 PR is intentionally stacked on PR #45's head and must be retargeted/rebased if the parent branch is merged or changed.
