import pytest

from matrixgame_science.stochastic import latin_hypercube, monte_carlo, summarize_samples


def test_monte_carlo_is_reproducible_for_fixed_seed():
    sampler = lambda rng: rng.uniform(-2.0, 4.0) + rng.gauss(0.0, 0.1)
    first = monte_carlo(sampler, sample_count=500, seed=42)
    second = monte_carlo(sampler, sample_count=500, seed=42)
    assert first == second
    assert first.sample_count == 500
    assert first.minimum <= first.mean <= first.maximum


def test_monte_carlo_reports_expected_simple_uniform_mean_range():
    summary = monte_carlo(lambda rng: rng.random(), sample_count=2000, seed=7)
    assert summary.mean == pytest.approx(0.5, abs=0.03)
    assert summary.quantiles[0][1] < summary.quantiles[-1][1]


def test_monte_carlo_rejects_bad_sample_count_and_non_finite_output():
    with pytest.raises(ValueError):
        monte_carlo(lambda rng: 1.0, sample_count=1, seed=1)
    with pytest.raises(ValueError):
        monte_carlo(lambda rng: float("nan"), sample_count=2, seed=1)


def test_latin_hypercube_is_reproducible():
    bounds = ((0.0, 1.0), (-3.0, 3.0), (10.0, 10.0))
    first = latin_hypercube(sample_count=12, bounds=bounds, seed=17)
    second = latin_hypercube(sample_count=12, bounds=bounds, seed=17)
    assert first == second
    assert all(row[2] == 10.0 for row in first)


def test_latin_hypercube_uses_every_stratum_once_per_dimension():
    count = 20
    rows = latin_hypercube(
        sample_count=count,
        bounds=((0.0, 1.0), (-2.0, 2.0)),
        seed=2026,
    )
    for column, (lower, upper) in enumerate(((0.0, 1.0), (-2.0, 2.0))):
        width = (upper - lower) / count
        strata = sorted(
            min(count - 1, int((row[column] - lower) / width))
            for row in rows
        )
        assert strata == list(range(count))


def test_latin_hypercube_rejects_invalid_bounds():
    with pytest.raises(ValueError):
        latin_hypercube(sample_count=4, bounds=((2.0, 1.0),), seed=1)
    with pytest.raises(ValueError):
        latin_hypercube(sample_count=4, bounds=((0.0, float("inf")),), seed=1)


def test_summary_uses_sample_variance_and_interpolated_quantiles():
    summary = summarize_samples((1.0, 2.0, 3.0, 4.0), quantiles=(0.0, 0.5, 1.0))
    assert summary.mean == pytest.approx(2.5)
    assert summary.sample_variance == pytest.approx(5.0 / 3.0)
    assert summary.quantiles == ((0.0, 1.0), (0.5, 2.5), (1.0, 4.0))


def test_summary_rejects_non_finite_or_empty_samples():
    with pytest.raises(ValueError):
        summarize_samples(())
    with pytest.raises(ValueError):
        summarize_samples((1.0,))
    with pytest.raises(ValueError):
        summarize_samples((1.0, float("inf")))
