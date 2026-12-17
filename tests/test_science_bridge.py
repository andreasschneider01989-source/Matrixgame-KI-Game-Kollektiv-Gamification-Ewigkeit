
import json
import math
from pathlib import Path

import pytest

from matrixgame_science.atomic_structure import (
    MAGIC_NUMBERS, electron_count, is_traditional_magic_number,
    subshell_capacity, subshell_orbital_count,
)
from matrixgame_science.reaction_thermodynamics import (
    arrhenius_rate_constant, reaction_enthalpy_j_mol, reaction_thermal_classification,
)
from matrixgame_science.relativity import (
    decay_fraction, proper_time_seconds, weak_field_clock_rate_ratio,
)
from matrixgame_science.spatial_physics import (
    inverse_power_acceleration, project_4d_to_3d, rotate_4d,
)


def magnitude(vector):
    return math.sqrt(sum(value * value for value in vector))


@pytest.mark.parametrize("dimensions,expected_power", [(2, 1), (3, 2), (4, 3)])
def test_inverse_power_field_scales_by_spatial_dimension(dimensions, expected_power):
    source = (0.0,) * dimensions
    at_r = inverse_power_acceleration((2.0,) + (0.0,) * (dimensions - 1), source, 10.0, 1.0, dimensions)
    at_2r = inverse_power_acceleration((4.0,) + (0.0,) * (dimensions - 1), source, 10.0, 1.0, dimensions)
    assert magnitude(at_r) / magnitude(at_2r) == pytest.approx(2.0 ** expected_power)


def test_inverse_power_field_rotational_invariance():
    vector_a = inverse_power_acceleration((2.0, 1.0, 0.0), (0.0, 0.0, 0.0), 9.0, 1.0, 3)
    vector_b = inverse_power_acceleration((1.0, -2.0, 0.0), (0.0, 0.0, 0.0), 9.0, 1.0, 3)
    assert magnitude(vector_a) == pytest.approx(magnitude(vector_b))


def test_4d_rotation_preserves_norm_and_is_reversible():
    point = (1.0, 2.0, 3.0, 4.0)
    rotated = rotate_4d(point, (0, 3), math.pi / 3)
    restored = rotate_4d(rotated, (0, 3), -math.pi / 3)
    assert magnitude(rotated) == pytest.approx(magnitude(point))
    assert restored == pytest.approx(point)


def test_4d_projection_uses_depth_coordinate():
    assert project_4d_to_3d((2.0, 4.0, 6.0, 0.0), 4.0, 2.0) == pytest.approx((1.0, 2.0, 3.0))
    with pytest.raises(ValueError):
        project_4d_to_3d((1.0, 1.0, 1.0, 4.0), 4.0, 1.0)


def test_clock_higher_potential_runs_faster():
    high = weak_field_clock_rate_ratio(-5.0e7, 0.0, -6.0e7, 0.0)
    assert high > 1.0


def test_clock_higher_speed_runs_slower():
    fast = weak_field_clock_rate_ratio(0.0, 30_000.0, 0.0, 0.0)
    assert fast < 1.0


def test_proper_time_and_decay():
    ratio = weak_field_clock_rate_ratio(0.0, 0.0, 0.0, 0.0)
    elapsed = proper_time_seconds(1000.0, ratio)
    assert elapsed == pytest.approx(1000.0)
    assert decay_fraction(0.001, elapsed) == pytest.approx(1.0 - math.exp(-1.0))


def test_atomic_electron_and_subshell_counts():
    assert electron_count(8) == 8
    assert electron_count(8, charge=-2) == 10
    assert electron_count(11, charge=1) == 10
    assert [subshell_capacity(ell) for ell in range(4)] == [2, 6, 10, 14]
    assert subshell_orbital_count(1) == 3


def test_nuclear_magic_numbers_apply_to_z_or_n_not_a():
    assert MAGIC_NUMBERS == (2, 8, 20, 28, 50, 82, 126)
    assert is_traditional_magic_number(8, "Z")
    assert is_traditional_magic_number(8, "N")
    assert is_traditional_magic_number(126, "N")
    assert not is_traditional_magic_number(126, "Z")
    with pytest.raises(ValueError):
        is_traditional_magic_number(56, "A")


def test_arrhenius_temperature_and_activation_trends():
    slow = arrhenius_rate_constant(1.0e10, 80_000.0, 300.0)
    warm = arrhenius_rate_constant(1.0e10, 80_000.0, 350.0)
    lower_barrier = arrhenius_rate_constant(1.0e10, 60_000.0, 300.0)
    assert warm > slow
    assert lower_barrier > slow


def test_reaction_enthalpy_sign_convention():
    delta_h = reaction_enthalpy_j_mol((-1.0, -0.5, 1.0), (0.0, 0.0, -285_830.0))
    assert delta_h == pytest.approx(-285_830.0)
    assert reaction_thermal_classification(delta_h) == "EXOTHERMIC"
    assert reaction_thermal_classification(178_300.0) == "ENDOTHERMIC"
    assert reaction_thermal_classification(0.2, 1.0) == "THERMONEUTRAL_WITHIN_TOLERANCE"


@pytest.mark.parametrize("call", [
    lambda: electron_count(0),
    lambda: electron_count(1, charge=3),
    lambda: subshell_capacity(-1),
    lambda: arrhenius_rate_constant(1.0, 1000.0, 0.0),
    lambda: reaction_enthalpy_j_mol((1.0,), ()),
    lambda: weak_field_clock_rate_ratio(0.0, 299_792_458.0),
    lambda: inverse_power_acceleration((0.0, 0.0), (0.0, 0.0), 1.0, 1.0, 2),
])
def test_invalid_inputs_fail_closed(call):
    with pytest.raises((ValueError, TypeError)):
        call()


def test_element_reference_dataset_is_valid_and_traceable():
    dataset_path = (
        Path(__file__).resolve().parents[1]
        / "data" / "chemistry" / "element_reference_v1.json"
    )
    dataset = json.loads(dataset_path.read_text(encoding="utf-8"))
    atomic_numbers = [item["atomic_number"] for item in dataset["elements"]]
    assert len(atomic_numbers) == len(set(atomic_numbers))
    assert dataset["sources"]
    assert all(item["symbol"] and item["name"] for item in dataset["elements"])
    assert all(item["evidence_status"] == "SOURCE_LINKED" for item in dataset["elements"])
    assert all(item["atomic_weight_source_id"] and item["density_source_id"] for item in dataset["elements"])
    assert "license_and_reuse_note" in dataset
