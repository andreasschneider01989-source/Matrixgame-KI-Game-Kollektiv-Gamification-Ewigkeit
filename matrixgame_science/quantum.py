"""Small dependency-free state-vector simulator for learning quantum circuits.

This is a reference model for pure states and ideal gates, not a hardware
backend, noisy-device simulator, density-matrix engine, or QEC simulator.
Qubit index 0 is the most-significant (leftmost) bit in basis-state labels.
"""
from __future__ import annotations

import math
import random
from collections import Counter
from typing import Iterable, Sequence

SQRT2_INV = 1.0 / math.sqrt(2.0)

HADAMARD = (
    (SQRT2_INV, SQRT2_INV),
    (SQRT2_INV, -SQRT2_INV),
)
PAULI_X = (
    (0.0, 1.0),
    (1.0, 0.0),
)
PAULI_Z = (
    (1.0, 0.0),
    (0.0, -1.0),
)


def normalize_state(amplitudes: Iterable[complex | float]) -> tuple[complex, ...]:
    """Return a normalized state vector from nonzero finite amplitudes."""
    try:
        values = tuple(complex(value) for value in amplitudes)
    except (TypeError, ValueError, OverflowError) as exc:
        raise ValueError("Amplitudes must be finite numeric values.") from exc
    if len(values) < 2 or len(values) & (len(values) - 1):
        raise ValueError("A state vector must have a power-of-two length >= 2.")
    if any(not (math.isfinite(value.real) and math.isfinite(value.imag)) for value in values):
        raise ValueError("Amplitudes must be finite.")
    norm_squared = sum(abs(value) ** 2 for value in values)
    if not math.isfinite(norm_squared) or norm_squared <= 0.0:
        raise ValueError("The state vector must have a finite, nonzero norm.")
    norm = math.sqrt(norm_squared)
    return tuple(value / norm for value in values)


def basis_state(n_qubits: int, basis_index: int = 0) -> tuple[complex, ...]:
    """Create |basis_index> for n_qubits; qubit 0 is the leftmost bit."""
    if isinstance(n_qubits, bool) or not isinstance(n_qubits, int) or n_qubits < 1:
        raise ValueError("n_qubits must be a positive integer.")
    size = 1 << n_qubits
    if isinstance(basis_index, bool) or not isinstance(basis_index, int) or not 0 <= basis_index < size:
        raise ValueError("basis_index must be an integer in the state-vector range.")
    result = [0j] * size
    result[basis_index] = 1.0 + 0j
    return tuple(result)


def _validated_state(state: Sequence[complex | float]) -> tuple[complex, ...]:
    try:
        values = tuple(complex(value) for value in state)
    except (TypeError, ValueError, OverflowError) as exc:
        raise ValueError("State entries must be finite numeric values.") from exc
    if len(values) < 2 or len(values) & (len(values) - 1):
        raise ValueError("State length must be a power of two >= 2.")
    if any(not (math.isfinite(value.real) and math.isfinite(value.imag)) for value in values):
        raise ValueError("State entries must be finite.")
    norm_squared = sum(abs(value) ** 2 for value in values)
    if not math.isclose(norm_squared, 1.0, rel_tol=1e-9, abs_tol=1e-9):
        raise ValueError("State vector must be normalized (squared norm = 1).")
    return values


def _qubit_mask(n_qubits: int, qubit: int) -> int:
    if isinstance(qubit, bool) or not isinstance(qubit, int) or not 0 <= qubit < n_qubits:
        raise ValueError("qubit index is outside the state-vector range.")
    return 1 << (n_qubits - 1 - qubit)


def _unitary_2x2(matrix: Sequence[Sequence[complex | float]]) -> tuple[tuple[complex, complex], ...]:
    try:
        rows = tuple(tuple(complex(value) for value in row) for row in matrix)
    except (TypeError, ValueError, OverflowError) as exc:
        raise ValueError("Gate must be a finite 2x2 numeric matrix.") from exc
    if len(rows) != 2 or any(len(row) != 2 for row in rows):
        raise ValueError("Gate must be a 2x2 matrix.")
    if any(not (math.isfinite(value.real) and math.isfinite(value.imag)) for row in rows for value in row):
        raise ValueError("Gate entries must be finite.")
    # Check U†U = I (orthonormal columns).
    for left in range(2):
        for right in range(2):
            inner = sum(rows[k][left].conjugate() * rows[k][right] for k in range(2))
            expected = 1.0 + 0j if left == right else 0j
            if not (math.isclose(inner.real, expected.real, abs_tol=1e-9)
                    and math.isclose(inner.imag, expected.imag, abs_tol=1e-9)):
                raise ValueError("Gate matrix must be unitary.")
    return rows  # type: ignore[return-value]


def apply_single_qubit_gate(
    state: Sequence[complex | float],
    matrix: Sequence[Sequence[complex | float]],
    qubit: int,
) -> tuple[complex, ...]:
    """Apply a validated 2x2 unitary to one qubit (index 0 is leftmost)."""
    values = _validated_state(state)
    n_qubits = (len(values)).bit_length() - 1
    mask = _qubit_mask(n_qubits, qubit)
    gate = _unitary_2x2(matrix)
    result = list(values)
    for zero_index in range(len(values)):
        if zero_index & mask:
            continue
        one_index = zero_index | mask
        zero_value, one_value = values[zero_index], values[one_index]
        result[zero_index] = gate[0][0] * zero_value + gate[0][1] * one_value
        result[one_index] = gate[1][0] * zero_value + gate[1][1] * one_value
    return tuple(result)


def apply_h(state: Sequence[complex | float], qubit: int = 0) -> tuple[complex, ...]:
    """Apply a Hadamard gate."""
    return apply_single_qubit_gate(state, HADAMARD, qubit)


def apply_x(state: Sequence[complex | float], qubit: int = 0) -> tuple[complex, ...]:
    """Apply a Pauli-X (bit-flip) gate."""
    return apply_single_qubit_gate(state, PAULI_X, qubit)


def apply_z(state: Sequence[complex | float], qubit: int = 0) -> tuple[complex, ...]:
    """Apply a Pauli-Z (phase-flip) gate."""
    return apply_single_qubit_gate(state, PAULI_Z, qubit)


def apply_cnot(
    state: Sequence[complex | float],
    control: int,
    target: int,
) -> tuple[complex, ...]:
    """Apply CNOT; flip target iff control is 1."""
    values = _validated_state(state)
    n_qubits = len(values).bit_length() - 1
    control_mask = _qubit_mask(n_qubits, control)
    target_mask = _qubit_mask(n_qubits, target)
    if control == target:
        raise ValueError("CNOT control and target must be different qubits.")
    result = list(values)
    for zero_target_index in range(len(values)):
        if (zero_target_index & control_mask) and not (zero_target_index & target_mask):
            one_target_index = zero_target_index | target_mask
            result[zero_target_index] = values[one_target_index]
            result[one_target_index] = values[zero_target_index]
    return tuple(result)


def measurement_probabilities(state: Sequence[complex | float]) -> tuple[float, ...]:
    """Return Born probabilities in computational-basis index order."""
    values = _validated_state(state)
    return tuple(abs(value) ** 2 for value in values)


def measure_counts(
    state: Sequence[complex | float],
    shots: int,
    seed: int = 0,
) -> dict[str, int]:
    """Sample identically prepared copies; this does not model hardware randomness.

    The seeded PRNG makes local educational runs reproducible. It is not a
    quantum random-number generator and does not mutate the supplied state.
    """
    values = _validated_state(state)
    if isinstance(shots, bool) or not isinstance(shots, int) or shots < 1:
        raise ValueError("shots must be a positive integer.")
    probabilities = measurement_probabilities(values)
    n_qubits = len(values).bit_length() - 1
    cumulative: list[float] = []
    running = 0.0
    for probability in probabilities:
        running += probability
        cumulative.append(running)
    rng = random.Random(seed)
    counts: Counter[str] = Counter()
    for _ in range(shots):
        draw = rng.random()
        outcome = len(values) - 1
        for index, boundary in enumerate(cumulative):
            if draw < boundary:
                outcome = index
                break
        counts[format(outcome, f"0{n_qubits}b")] += 1
    return dict(sorted(counts.items()))
