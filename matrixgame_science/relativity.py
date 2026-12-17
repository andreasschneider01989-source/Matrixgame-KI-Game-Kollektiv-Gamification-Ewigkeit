
"""Weak-field clock comparisons and proper-time decay helpers."""
from __future__ import annotations
import math

SPEED_OF_LIGHT_M_S = 299_792_458.0


def weak_field_clock_rate_ratio(
    potential_m2_s2: float,
    speed_m_s: float,
    reference_potential_m2_s2: float = 0.0,
    reference_speed_m_s: float = 0.0,
) -> float:
    """Approximate target clock rate divided by a reference clock rate.

    First order: 1 + ((Phi-Phi_ref) - (v**2-v_ref**2)/2) / c**2.
    Potentials are Newtonian gravitational potential per unit mass (J/kg),
    normally negative near an attractive isolated mass. Speeds share one
    chosen weak-field coordinate frame. This is not a full GR solver.
    """
    values = tuple(map(float, (
        potential_m2_s2, speed_m_s,
        reference_potential_m2_s2, reference_speed_m_s,
    )))
    if any(not math.isfinite(value) for value in values):
        raise ValueError("Potentials and speeds must be finite.")
    potential, speed, ref_potential, ref_speed = values
    if speed < 0 or ref_speed < 0 or speed >= SPEED_OF_LIGHT_M_S or ref_speed >= SPEED_OF_LIGHT_M_S:
        raise ValueError("Speeds must be in the interval [0, c).")
    correction = (
        (potential - ref_potential)
        - 0.5 * (speed * speed - ref_speed * ref_speed)
    ) / (SPEED_OF_LIGHT_M_S ** 2)
    ratio = 1.0 + correction
    if ratio <= 0 or not math.isfinite(ratio):
        raise ValueError("Inputs are outside the approximation's meaningful domain.")
    return ratio


def proper_time_seconds(coordinate_duration_s: float, clock_rate_ratio: float) -> float:
    """Convert a coordinate interval into approximate proper time for one clock."""
    duration, ratio = float(coordinate_duration_s), float(clock_rate_ratio)
    if not math.isfinite(duration) or duration < 0:
        raise ValueError("coordinate_duration_s must be finite and non-negative.")
    if not math.isfinite(ratio) or ratio <= 0:
        raise ValueError("clock_rate_ratio must be finite and positive.")
    return duration * ratio


def decay_fraction(decay_constant_s_inv: float, proper_duration_s: float) -> float:
    """Fraction decayed under N(tau)=N0*exp(-lambda*tau), using proper time."""
    decay_constant, duration = map(float, (decay_constant_s_inv, proper_duration_s))
    if not math.isfinite(decay_constant) or decay_constant < 0:
        raise ValueError("decay_constant_s_inv must be finite and non-negative.")
    if not math.isfinite(duration) or duration < 0:
        raise ValueError("proper_duration_s must be finite and non-negative.")
    return -math.expm1(-decay_constant * duration)
