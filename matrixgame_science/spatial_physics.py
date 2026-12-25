
"""Bounded mathematical spatial models for Matrixgame."""
from __future__ import annotations
import math
from typing import Sequence


def _finite_vector(values: Sequence[float], name: str, dimensions: int) -> tuple[float, ...]:
    vector = tuple(float(value) for value in values)
    if len(vector) != dimensions:
        raise ValueError(f"{name} must contain exactly {dimensions} coordinates.")
    if any(not math.isfinite(value) for value in vector):
        raise ValueError(f"{name} coordinates must be finite.")
    return vector


def inverse_power_acceleration(
    position: Sequence[float],
    source_position: Sequence[float],
    reference_acceleration_m_s2: float,
    reference_distance_m: float,
    spatial_dimensions: int,
) -> tuple[float, ...]:
    """Isotropic point-source field with magnitude proportional to r**(1-D).

    The field is normalized to the supplied reference acceleration at the
    supplied reference distance. This Gauss-law-inspired D-dimensional model
    does not reuse the 3D SI gravitational constant in other dimensions.
    """
    if not isinstance(spatial_dimensions, int) or isinstance(spatial_dimensions, bool):
        raise TypeError("spatial_dimensions must be an integer.")
    if spatial_dimensions < 2 or spatial_dimensions > 16:
        raise ValueError("spatial_dimensions must be between 2 and 16.")
    point = _finite_vector(position, "position", spatial_dimensions)
    source = _finite_vector(source_position, "source_position", spatial_dimensions)
    a_ref, r_ref = float(reference_acceleration_m_s2), float(reference_distance_m)
    if not math.isfinite(a_ref) or a_ref < 0:
        raise ValueError("reference_acceleration_m_s2 must be finite and non-negative.")
    if not math.isfinite(r_ref) or r_ref <= 0:
        raise ValueError("reference_distance_m must be finite and positive.")
    delta = tuple(s - p for p, s in zip(point, source))
    radius_sq = sum(component * component for component in delta)
    if radius_sq == 0:
        raise ValueError("Field is undefined at the point source.")
    radius = math.sqrt(radius_sq)
    magnitude = a_ref * (r_ref / radius) ** (spatial_dimensions - 1)
    return tuple(magnitude * component / radius for component in delta)


def rotate_4d(
    vector: Sequence[float],
    plane: tuple[int, int],
    angle_radians: float,
) -> tuple[float, float, float, float]:
    """Rotate a 4D vector in the plane selected by two coordinate indices."""
    point = _finite_vector(vector, "vector", 4)
    if len(plane) != 2 or plane[0] == plane[1]:
        raise ValueError("plane must contain two distinct coordinate indices.")
    i, j = plane
    if not (0 <= i < 4 and 0 <= j < 4):
        raise ValueError("plane indices must be between 0 and 3.")
    angle = float(angle_radians)
    if not math.isfinite(angle):
        raise ValueError("angle_radians must be finite.")
    result = list(point)
    cosine, sine = math.cos(angle), math.sin(angle)
    result[i] = cosine * point[i] - sine * point[j]
    result[j] = sine * point[i] + cosine * point[j]
    return tuple(result)


def project_4d_to_3d(
    vector: Sequence[float],
    camera_distance: float = 4.0,
    focal_length: float = 1.0,
) -> tuple[float, float, float]:
    """Perspective-project (x, y, z, w) into 3D using depth=camera_distance-w."""
    point = _finite_vector(vector, "vector", 4)
    distance, focal = float(camera_distance), float(focal_length)
    if not math.isfinite(distance) or not math.isfinite(focal) or focal <= 0:
        raise ValueError("camera_distance must be finite and focal_length positive.")
    depth = distance - point[3]
    if depth <= 0:
        raise ValueError("Point lies on or behind the projection plane.")
    scale = focal / depth
    return (point[0] * scale, point[1] * scale, point[2] * scale)
