
"""Small, evidence-aware atomic and nuclear structure helpers."""
from __future__ import annotations

PROTON_MAGIC_NUMBERS = (2, 8, 20, 28, 50, 82)
NEUTRON_MAGIC_NUMBERS = (2, 8, 20, 28, 50, 82, 126)
MAGIC_NUMBERS = NEUTRON_MAGIC_NUMBERS  # Backward-compatible union/superset for display.


def electron_count(atomic_number: int, charge: int = 0) -> int:
    """Return electron count for an atom/ion; positive charge means fewer electrons."""
    if not isinstance(atomic_number, int) or isinstance(atomic_number, bool) or atomic_number < 1:
        raise ValueError("atomic_number must be a positive integer.")
    if not isinstance(charge, int) or isinstance(charge, bool):
        raise TypeError("charge must be an integer.")
    count = atomic_number - charge
    if count < 0:
        raise ValueError("Charge cannot imply a negative electron count.")
    return count


def subshell_orbital_count(azimuthal_quantum_number_l: int) -> int:
    """Number of spatial orbitals in a subshell: 2*l + 1."""
    if not isinstance(azimuthal_quantum_number_l, int) or isinstance(azimuthal_quantum_number_l, bool):
        raise TypeError("l must be a non-negative integer.")
    if azimuthal_quantum_number_l < 0:
        raise ValueError("l must be non-negative.")
    return 2 * azimuthal_quantum_number_l + 1


def subshell_capacity(azimuthal_quantum_number_l: int) -> int:
    """Maximum electron count including two spin states per orbital."""
    return 2 * subshell_orbital_count(azimuthal_quantum_number_l)


def is_traditional_magic_number(nucleon_count: int, nucleon_type: str) -> bool:
    """Check traditional shell closure for Z (protons) or N (neutrons).

    This is an index/learning aid, not a nuclear-structure predictor.
    """
    if not isinstance(nucleon_count, int) or isinstance(nucleon_count, bool) or nucleon_count < 0:
        raise ValueError("nucleon_count must be a non-negative integer.")
    normalized = str(nucleon_type).upper()
    if normalized not in {"Z", "N"}:
        raise ValueError("nucleon_type must be 'Z' or 'N', not mass number A.")
    allowed = PROTON_MAGIC_NUMBERS if normalized == "Z" else NEUTRON_MAGIC_NUMBERS
    return nucleon_count in allowed
