"""Spatial grid helpers for explicit local-neighbour topology.

The 2*n directional count is a graph/grid convention. It is not a physical
law of entropy or a claim that real space has only these interactions.
"""
from __future__ import annotations

from collections.abc import Sequence


Point3D = tuple[int, int, int]
Shape3D = tuple[int, int, int]

_DIRECTIONS_3D: tuple[Point3D, ...] = (
    (-1, 0, 0),
    (1, 0, 0),
    (0, -1, 0),
    (0, 1, 0),
    (0, 0, -1),
    (0, 0, 1),
)


def orthogonal_direction_count(dimensions: int) -> int:
    """Return 2*n axis-aligned direction slots for an n-dimensional grid."""
    if isinstance(dimensions, bool) or not isinstance(dimensions, int) or dimensions < 1:
        raise ValueError("dimensions must be a positive integer.")
    return 2 * dimensions


def _integer_triple(values: Sequence[int], name: str) -> Point3D:
    try:
        triple = tuple(values)
    except TypeError as exc:
        raise ValueError(f"{name} must be a sequence of three integers.") from exc
    if len(triple) != 3:
        raise ValueError(f"{name} must contain exactly three integers.")
    if any(isinstance(value, bool) or not isinstance(value, int) for value in triple):
        raise ValueError(f"{name} must contain exactly three integers.")
    return triple  # type: ignore[return-value]


def orthogonal_neighbors_3d(
    point: Sequence[int],
    shape: Sequence[int],
) -> tuple[Point3D, ...]:
    """Return in-bounds axis-aligned neighbours of a 3D integer-grid point.

    The output order is deterministic: -x, +x, -y, +y, -z, +z.
    A point in the interior has six neighbours; boundary points have fewer.
    """
    coordinates = _integer_triple(point, "point")
    dimensions = _integer_triple(shape, "shape")
    if any(size < 1 for size in dimensions):
        raise ValueError("shape dimensions must all be positive.")
    if any(value < 0 or value >= size for value, size in zip(coordinates, dimensions)):
        raise ValueError("point coordinates must lie inside the grid shape.")

    neighbours: list[Point3D] = []
    for dx, dy, dz in _DIRECTIONS_3D:
        candidate = (
            coordinates[0] + dx,
            coordinates[1] + dy,
            coordinates[2] + dz,
        )
        if all(0 <= value < size for value, size in zip(candidate, dimensions)):
            neighbours.append(candidate)
    return tuple(neighbours)
