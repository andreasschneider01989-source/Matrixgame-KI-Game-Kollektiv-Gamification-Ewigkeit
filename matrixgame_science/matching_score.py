"""Experimental, transparent profile matching score; not a validated assessment."""
from __future__ import annotations

from dataclasses import dataclass
import math


@dataclass(frozen=True)
class MatchingWeights:
    resonance: float = 0.40
    realization: float = 0.25
    family: float = 0.20
    macro: float = 0.15

    def __post_init__(self) -> None:
        values = (self.resonance, self.realization, self.family, self.macro)
        if any(isinstance(value, bool) or not isinstance(value, (int, float)) for value in values):
            raise TypeError("Weights must be numeric values.")
        if any(not math.isfinite(value) for value in values):
            raise ValueError("Weights must be finite.")
        if any(value < 0 for value in values):
            raise ValueError("Weights must not be negative.")
        if not math.isclose(sum(values), 1.0, rel_tol=0.0, abs_tol=1e-9):
            raise ValueError("Weights must sum to 1.0.")


DEFAULT_MATCHING_WEIGHTS = MatchingWeights()


def _validate_dimension(name: str, value: float) -> float:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise TypeError(f"{name} must be a numeric value.")
    if not math.isfinite(value):
        raise ValueError(f"{name} must be finite.")
    if not 0.0 <= value <= 1.0:
        raise ValueError(f"{name} must be between 0.0 and 1.0.")
    return float(value)


def matching_score(
    resonance: float,
    realization: float,
    family: float,
    macro: float,
    *,
    consented: bool,
    weights: MatchingWeights = DEFAULT_MATCHING_WEIGHTS,
) -> float | None:
    """Return a 0–1 weighted score, or None when affirmative consent is absent."""
    if not isinstance(consented, bool):
        raise TypeError("consented must be an explicit boolean.")
    if not consented:
        return None
    if not isinstance(weights, MatchingWeights):
        raise TypeError("weights must be a MatchingWeights instance.")

    values = (
        _validate_dimension("resonance", resonance),
        _validate_dimension("realization", realization),
        _validate_dimension("family", family),
        _validate_dimension("macro", macro),
    )
    weight_values = (weights.resonance, weights.realization, weights.family, weights.macro)
    return round(sum(weight * value for weight, value in zip(weight_values, values)), 4)
