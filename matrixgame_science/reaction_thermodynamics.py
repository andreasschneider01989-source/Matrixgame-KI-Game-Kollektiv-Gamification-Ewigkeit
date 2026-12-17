
"""Generic chemical reaction energetics and Arrhenius rate helper."""
from __future__ import annotations
import math
from typing import Sequence

GAS_CONSTANT_J_MOL_K = 8.31446261815324


def arrhenius_rate_constant(
    pre_exponential_factor: float,
    activation_energy_j_mol: float,
    temperature_k: float,
    gas_constant_j_mol_k: float = GAS_CONSTANT_J_MOL_K,
) -> float:
    """Return k = A*exp(-Ea/(R*T)); units of A are inherited by k."""
    prefactor, activation, temperature, gas_constant = map(float, (
        pre_exponential_factor, activation_energy_j_mol, temperature_k, gas_constant_j_mol_k,
    ))
    if any(not math.isfinite(value) for value in (prefactor, activation, temperature, gas_constant)):
        raise ValueError("Arrhenius inputs must be finite.")
    if prefactor < 0 or activation < 0 or temperature <= 0 or gas_constant <= 0:
        raise ValueError("Require A >= 0, Ea >= 0, T > 0 and R > 0.")
    return prefactor * math.exp(-activation / (gas_constant * temperature))


def reaction_enthalpy_j_mol(
    stoichiometric_coefficients: Sequence[float],
    formation_enthalpies_j_mol: Sequence[float],
) -> float:
    """Compute sum(nu_i * Delta_f H_i); reactants negative, products positive.

    Coefficients and formation enthalpies must refer to the same species order,
    phases and temperature/pressure convention.
    """
    coefficients = tuple(float(value) for value in stoichiometric_coefficients)
    enthalpies = tuple(float(value) for value in formation_enthalpies_j_mol)
    if not coefficients or len(coefficients) != len(enthalpies):
        raise ValueError("Coefficient and enthalpy sequences must be non-empty and equal length.")
    if any(not math.isfinite(value) for value in coefficients + enthalpies):
        raise ValueError("Reaction inputs must be finite.")
    return sum(coefficient * enthalpy for coefficient, enthalpy in zip(coefficients, enthalpies))


def reaction_thermal_classification(delta_h_j_mol: float, tolerance_j_mol: float = 1.0) -> str:
    """Classify reaction enthalpy sign; this does not predict reaction rate."""
    delta_h, tolerance = float(delta_h_j_mol), float(tolerance_j_mol)
    if not math.isfinite(delta_h) or not math.isfinite(tolerance) or tolerance < 0:
        raise ValueError("Enthalpy and tolerance must be finite; tolerance >= 0.")
    if delta_h < -tolerance:
        return "EXOTHERMIC"
    if delta_h > tolerance:
        return "ENDOTHERMIC"
    return "THERMONEUTRAL_WITHIN_TOLERANCE"
