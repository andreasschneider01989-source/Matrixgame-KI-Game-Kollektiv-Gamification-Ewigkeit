"""Reproducible stochastic experiment helpers for Matrixgame.

These utilities quantify uncertainty in explicit model inputs. They do not
make a model empirically valid or turn a scenario distribution into a forecast.
The runtime implementation uses only the Python standard library.
"""
from __future__ import annotations

from dataclasses import dataclass
import math
import random
from typing import Callable, Iterable, Sequence


@dataclass(frozen=True)
class SampleSummary:
    """Descriptive summary of finite scalar samples.

    Quantiles use linear interpolation at position (n - 1) * q.
    Variance is the unbiased sample variance (denominator n - 1).
    """

    sample_count: int
    seed: int | None
    mean: float
    sample_variance: float
    standard_error: float
    minimum: float
    maximum: float
    quantiles: tuple[tuple[float, float], ...]


def _validate_sample_count(value: int, minimum: int = 2) -> None:
    if isinstance(value, bool) or not isinstance(value, int) or value < minimum:
        raise ValueError(f"sample_count must be an integer >= {minimum}.")


def _finite_sample_values(values: Iterable[float]) -> list[float]:
    result: list[float] = []
    for value in values:
        if isinstance(value, bool):
            raise ValueError("Samples must be finite real numbers, not booleans.")
        number = float(value)
        if not math.isfinite(number):
            raise ValueError("Every sample must be finite.")
        result.append(number)
    if not result:
        raise ValueError("At least one sample is required.")
    return result


def _validate_quantiles(quantiles: Sequence[float]) -> tuple[float, ...]:
    values = tuple(float(q) for q in quantiles)
    if not values:
        raise ValueError("At least one quantile is required.")
    if any(not math.isfinite(q) or q < 0.0 or q > 1.0 for q in values):
        raise ValueError("Quantiles must be finite values in [0, 1].")
    if tuple(sorted(values)) != values:
        raise ValueError("Quantiles must be sorted in ascending order.")
    return values


def _linear_quantile(sorted_values: Sequence[float], q: float) -> float:
    position = (len(sorted_values) - 1) * q
    lower = int(math.floor(position))
    upper = int(math.ceil(position))
    if lower == upper:
        return sorted_values[lower]
    fraction = position - lower
    return sorted_values[lower] + (sorted_values[upper] - sorted_values[lower]) * fraction


def summarize_samples(
    samples: Iterable[float],
    *,
    seed: int | None = None,
    quantiles: Sequence[float] = (0.05, 0.50, 0.95),
) -> SampleSummary:
    """Summarize already-generated samples without changing or resampling them."""
    values = _finite_sample_values(samples)
    if len(values) < 2:
        raise ValueError("At least two samples are required to estimate variance.")
    requested = _validate_quantiles(quantiles)
    sorted_values = sorted(values)

    # Welford's online algorithm keeps the variance calculation stable.
    count = 0
    mean = 0.0
    sum_squared_deviations = 0.0
    for value in values:
        count += 1
        delta = value - mean
        mean += delta / count
        sum_squared_deviations += delta * (value - mean)

    variance = sum_squared_deviations / (count - 1)
    standard_error = math.sqrt(variance / count)

    return SampleSummary(
        sample_count=count,
        seed=seed,
        mean=mean,
        sample_variance=variance,
        standard_error=standard_error,
        minimum=sorted_values[0],
        maximum=sorted_values[-1],
        quantiles=tuple((q, _linear_quantile(sorted_values, q)) for q in requested),
    )


def monte_carlo(
    sampler: Callable[[random.Random], float],
    *,
    sample_count: int,
    seed: int,
    quantiles: Sequence[float] = (0.05, 0.50, 0.95),
) -> SampleSummary:
    """Run a seeded Monte Carlo experiment using a caller-supplied sampler.

    The sampler receives a private random.Random instance. It should draw only
    the uncertain quantities defined by the experiment and return one scalar
    output. Use the same seed and model version to reproduce the run.
    """
    _validate_sample_count(sample_count)
    if isinstance(seed, bool) or not isinstance(seed, int):
        raise ValueError("seed must be an integer.")
    if not callable(sampler):
        raise TypeError("sampler must be callable.")

    rng = random.Random(seed)
    values: list[float] = []
    for _ in range(sample_count):
        result = sampler(rng)
        if isinstance(result, bool):
            raise ValueError("Sampler must return a finite real number, not a boolean.")
        number = float(result)
        if not math.isfinite(number):
            raise ValueError("Sampler returned a non-finite result.")
        values.append(number)

    return summarize_samples(values, seed=seed, quantiles=quantiles)


def latin_hypercube(
    *,
    sample_count: int,
    bounds: Sequence[tuple[float, float]],
    seed: int,
) -> tuple[tuple[float, ...], ...]:
    """Generate a seeded Latin-hypercube design over continuous input bounds.

    Each non-constant parameter range is divided into sample_count equal strata;
    exactly one point is sampled from every stratum in every dimension.
    Returned rows are samples and columns follow the order of bounds.
    """
    _validate_sample_count(sample_count, minimum=1)
    if isinstance(seed, bool) or not isinstance(seed, int):
        raise ValueError("seed must be an integer.")
    if not bounds:
        raise ValueError("At least one parameter bound is required.")

    validated: list[tuple[float, float]] = []
    for index, pair in enumerate(bounds):
        if len(pair) != 2:
            raise ValueError(f"bounds[{index}] must contain (lower, upper).")
        lower, upper = float(pair[0]), float(pair[1])
        if not math.isfinite(lower) or not math.isfinite(upper) or lower > upper:
            raise ValueError(f"bounds[{index}] must be finite with lower <= upper.")
        validated.append((lower, upper))

    rng = random.Random(seed)
    columns: list[list[float]] = []
    for lower, upper in validated:
        if lower == upper:
            columns.append([lower] * sample_count)
            continue
        strata = list(range(sample_count))
        rng.shuffle(strata)
        width = (upper - lower) / sample_count
        columns.append([
            lower + (stratum + rng.random()) * width
            for stratum in strata
        ])

    return tuple(
        tuple(columns[column][row] for column in range(len(columns)))
        for row in range(sample_count)
    )
