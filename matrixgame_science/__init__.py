"""Testable scientific model primitives for Matrixgame."""
from .atomic_structure import MAGIC_NUMBERS, electron_count, is_traditional_magic_number, subshell_capacity, subshell_orbital_count
from .biology import replicator_step
from .chemistry import michaelis_menten_rate
from .mathematics import shannon_entropy, softmax
from .physics import constant_acceleration_step, gravitational_acceleration, kinetic_energy, relative_position
from .psychology import decision_probabilities
from .reaction_thermodynamics import arrhenius_rate_constant, reaction_enthalpy_j_mol, reaction_thermal_classification
from .relativity import decay_fraction, proper_time_seconds, weak_field_clock_rate_ratio
from .spatial_physics import inverse_power_acceleration, project_4d_to_3d, rotate_4d
from .stoichiometry import (BalancedReaction, StoichiometryError, UnderdeterminedReactionError, balance_equation, balance_reaction, parse_formula)
from .units import ACCELERATION, CONCENTRATION, DIMENSIONLESS, ENERGY, FORCE, LENGTH, MASS, TIME, VELOCITY, Dimension, Quantity

__all__ = [
    "ACCELERATION", "CONCENTRATION", "DIMENSIONLESS", "ENERGY", "FORCE",
    "LENGTH", "MASS", "TIME", "VELOCITY", "Dimension", "Quantity",
    "MAGIC_NUMBERS", "BalancedReaction", "StoichiometryError", "UnderdeterminedReactionError",
    "arrhenius_rate_constant", "balance_equation", "balance_reaction", "constant_acceleration_step",
    "decay_fraction", "decision_probabilities", "electron_count",
    "gravitational_acceleration", "inverse_power_acceleration", "is_traditional_magic_number",
    "kinetic_energy", "michaelis_menten_rate", "parse_formula", "proper_time_seconds",
    "project_4d_to_3d", "reaction_enthalpy_j_mol", "reaction_thermal_classification",
    "relative_position", "replicator_step", "rotate_4d", "shannon_entropy",
    "softmax", "subshell_capacity", "subshell_orbital_count", "weak_field_clock_rate_ratio",
]
