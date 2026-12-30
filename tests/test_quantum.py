import math

import pytest

from matrixgame_science.quantum import (
    HADAMARD,
    PAULI_X,
    PAULI_Z,
    apply_cnot,
    apply_h,
    apply_single_qubit_gate,
    apply_x,
    apply_z,
    basis_state,
    measure_counts,
    measurement_probabilities,
    normalize_state,
)


def test_normalize_state_and_reject_zero_vector():
    state = normalize_state((3, 4j))
    assert sum(abs(value) ** 2 for value in state) == pytest.approx(1.0)
    assert abs(state[0]) == pytest.approx(0.6)
    assert abs(state[1]) == pytest.approx(0.8)
    with pytest.raises(ValueError):
        normalize_state((0, 0))


def test_basis_state_validates_dimensions_and_index():
    assert basis_state(2, 2) == (0j, 0j, (1 + 0j), 0j)
    with pytest.raises(ValueError):
        basis_state(0)
    with pytest.raises(ValueError):
        basis_state(2, 4)


def test_born_rule_uses_squared_amplitude_magnitudes():
    state = normalize_state((math.sqrt(0.75), 0.5))
    assert measurement_probabilities(state) == pytest.approx((0.75, 0.25))


def test_hadamard_creates_equal_superposition():
    state = apply_h(basis_state(1))
    assert measurement_probabilities(state) == pytest.approx((0.5, 0.5))


def test_relative_phase_changes_later_hadamard_result():
    plus = apply_h(basis_state(1))
    minus = apply_z(plus)
    assert measurement_probabilities(plus) == pytest.approx((0.5, 0.5))
    assert measurement_probabilities(minus) == pytest.approx((0.5, 0.5))
    final = apply_h(minus)
    assert measurement_probabilities(final) == pytest.approx((0.0, 1.0))


def test_h_z_h_circuit_has_deterministic_one_output():
    state = basis_state(1)
    state = apply_h(state)
    state = apply_z(state)
    state = apply_h(state)
    assert measurement_probabilities(state) == pytest.approx((0.0, 1.0))
    assert measure_counts(state, shots=32, seed=7) == {"1": 32}


def test_bell_pair_has_correlated_joint_measurements():
    state = apply_h(basis_state(2), qubit=0)
    state = apply_cnot(state, control=0, target=1)
    assert measurement_probabilities(state) == pytest.approx((0.5, 0.0, 0.0, 0.5))
    counts = measure_counts(state, shots=512, seed=42)
    assert set(counts).issubset({"00", "11"})
    assert sum(counts.values()) == 512
    assert abs(counts.get("00", 0) - counts.get("11", 0)) < 80


def test_pauli_gates_are_involutions():
    initial = normalize_state((1 + 2j, 3 - 1j))
    assert apply_x(apply_x(initial)) == pytest.approx(initial)
    assert apply_z(apply_z(initial)) == pytest.approx(initial)
    assert apply_h(apply_h(initial)) == pytest.approx(initial)


def test_single_qubit_unitary_preserves_norm_for_complex_gate():
    s_gate = ((1, 0), (0, 1j))
    state = apply_single_qubit_gate(normalize_state((1, 1)), s_gate, 0)
    assert sum(abs(value) ** 2 for value in state) == pytest.approx(1.0)


def test_reject_non_unitary_gate_and_invalid_cnot():
    state = basis_state(2)
    with pytest.raises(ValueError):
        apply_single_qubit_gate(state, ((1, 1), (0, 1)), 0)
    with pytest.raises(ValueError):
        apply_cnot(state, control=0, target=0)


def test_measurement_sampling_is_seed_reproducible():
    state = apply_h(basis_state(1))
    assert measure_counts(state, 100, seed=123) == measure_counts(state, 100, seed=123)
    assert sum(measure_counts(state, 100, seed=123).values()) == 100
