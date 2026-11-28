"""Quest 007: deterministic two-view persistent synthetic landscape.

The two camera views are synthetic observation fixtures, not rendered images or
computer-vision output. Coordinates are already expressed in the shared world
frame so this quest isolates identity, fusion, persistence and replay.
"""
from __future__ import annotations

from dataclasses import dataclass
from typing import Iterable

from reconstruction.world_state import Observation, WorldState, collective_update


@dataclass(frozen=True)
class SceneObject:
    object_id: str
    label: str
    position_m: tuple[float, float, float]
    scale_m: tuple[float, float, float]
    material_id: str
    voxel_cells: tuple[tuple[int, int, int], ...]


@dataclass(frozen=True)
class CameraView:
    view_id: str
    description: str
    position_m: tuple[float, float, float]
    visible_object_ids: tuple[str, ...]


def reference_landscape() -> tuple[SceneObject, ...]:
    """Return the fixed seed-42 landscape; no random state is required."""
    return (
        SceneObject("tree-001", "oak", (2.0, 0.0, 3.0), (1.2, 4.0, 1.2),
                    "wood", ((2, 0, 3), (2, 1, 3), (2, 2, 3))),
        SceneObject("tree-002", "pine", (7.0, 0.0, 5.0), (1.0, 5.0, 1.0),
                    "wood", ((7, 0, 5), (7, 1, 5), (7, 2, 5))),
        SceneObject("rock-001", "granite-rock", (4.0, 0.0, 2.0), (1.5, 1.0, 1.2),
                    "granite", ((4, 0, 2), (4, 1, 2))),
        SceneObject("water-001", "stream", (5.0, 0.0, 7.0), (5.0, 0.2, 1.0),
                    "water", ((4, 0, 7), (5, 0, 7), (6, 0, 7))),
        SceneObject("hill-001", "low-hill", (9.0, 1.0, 2.0), (4.0, 2.0, 3.0),
                    "soil", ((8, 0, 2), (9, 1, 2), (10, 0, 2))),
        SceneObject("flower-001", "wildflower", (3.0, 0.0, 6.0), (0.2, 0.5, 0.2),
                    "plant", ((3, 0, 6),)),
        SceneObject("boulder-002", "boulder", (11.0, 0.0, 6.0), (2.0, 1.5, 1.5),
                    "granite", ((11, 0, 6), (12, 0, 6))),
        SceneObject("grass-001", "grass-patch", (1.0, 0.0, 9.0), (3.0, 0.2, 2.0),
                    "plant", ((0, 0, 9), (1, 0, 9), (2, 0, 9))),
    )


def reference_camera_views() -> tuple[CameraView, ...]:
    """Front and side views deliberately overlap on three stable object IDs."""
    return (
        CameraView("camera-front", "front-left observation", (0.0, 4.0, -8.0),
                   ("tree-001", "tree-002", "rock-001", "water-001", "flower-001")),
        CameraView("camera-side", "right-side observation", (14.0, 4.0, 4.0),
                   ("tree-002", "rock-001", "water-001", "hill-001", "boulder-002", "grass-001")),
    )


def perception_agent(
    view: CameraView,
    objects: Iterable[SceneObject] | None = None,
    *,
    step: int = 1,
) -> list[Observation]:
    """Convert visible fixture objects into stable-ID observation proposals."""
    catalogue = {obj.object_id: obj for obj in (objects or reference_landscape())}
    proposals = []
    for object_id in view.visible_object_ids:
        obj = catalogue[object_id]
        proposals.append(Observation(
            observation_id=f"{view.view_id}:{object_id}",
            object_id=obj.object_id,
            position_m=obj.position_m,
            confidence=0.82 if view.view_id == "camera-front" else 0.88,
            step=step,
            source_id=view.view_id,
            scale_m=obj.scale_m,
            material_id=obj.material_id,
            voxel_cells=obj.voxel_cells,
        ))
    return proposals


def critic_agent(
    proposals: Iterable[Observation],
    *,
    minimum_confidence: float = 0.5,
) -> tuple[list[Observation], list[str]]:
    """Independent pre-gate for malformed confidence; geometry is checked by integrator."""
    accepted: list[Observation] = []
    rejected: list[str] = []
    for proposal in proposals:
        if not 0.0 < proposal.confidence <= 1.0:
            rejected.append(proposal.observation_id)
        elif proposal.confidence < minimum_confidence:
            rejected.append(proposal.observation_id)
        else:
            accepted.append(proposal)
    return accepted, sorted(rejected)


def integrator_agent(
    world: WorldState,
    reviewed: Iterable[Observation],
) -> dict:
    """Commit reviewed evidence through the Quest 006 deterministic fusion gate."""
    return collective_update(world, list(reviewed), min_confidence=0.5,
                             max_position_delta_m=2.0)


def reconstruct_reference_scene() -> tuple[WorldState, list[dict]]:
    """Run both camera views through perception, critic and integrator in fixed order."""
    world = WorldState("second-earth-scene-007-seed-42")
    reports: list[dict] = []
    for view in reference_camera_views():
        proposals = perception_agent(view, step=1)
        reviewed, rejected = critic_agent(proposals)
        report = integrator_agent(world, reviewed)
        report["view_id"] = view.view_id
        report["critic_rejected_observation_ids"] = rejected
        reports.append(report)
    return world, reports


def scene_summary(world: WorldState) -> dict:
    """Small deterministic acceptance summary for logs and tests."""
    return {
        "world_id": world.world_id,
        "world_step": world.step,
        "object_count": len(world.objects),
        "object_ids": sorted(world.objects),
        "source_ids": sorted({source for obj in world.objects.values()
                              for source in obj.source_ids}),
        "status": "SYNTHETIC_REFERENCE_SCENE",
    }
