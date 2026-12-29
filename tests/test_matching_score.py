import pytest

from matrixgame_science import MatchingWeights, matching_score


@pytest.mark.parametrize(
    ("scores", "expected"),
    [
        ((0.90, 0.70, 0.30, 0.20), 0.625),
        ((0.75, 0.80, 0.95, 0.40), 0.75),
        ((0.80, 0.60, 0.50, 1.00), 0.72),
    ],
)
def test_example_profiles(scores, expected):
    assert matching_score(*scores, consented=True) == expected


def test_absent_consent_returns_no_score_without_processing_profile():
    assert matching_score(float("nan"), 2.0, 0.0, 0.0, consented=False) is None


def test_dimensions_must_be_finite_and_normalized():
    with pytest.raises(ValueError):
        matching_score(float("nan"), 0.0, 0.0, 0.0, consented=True)
    with pytest.raises(ValueError):
        matching_score(1.01, 0.0, 0.0, 0.0, consented=True)


def test_weights_must_be_validated_and_sum_to_one():
    with pytest.raises(ValueError):
        MatchingWeights(resonance=0.5, realization=0.5, family=0.5, macro=0.0)
    with pytest.raises(ValueError):
        MatchingWeights(resonance=float("inf"))


def test_consent_must_be_explicitly_boolean():
    with pytest.raises(TypeError):
        matching_score(0.5, 0.5, 0.5, 0.5)
    with pytest.raises(TypeError):
        matching_score(0.5, 0.5, 0.5, 0.5, consented=1)
