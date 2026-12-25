
"""Small deterministic demonstration of the Matrixgame Science Bridge."""
from matrixgame_science.atomic_structure import electron_count, subshell_capacity
from matrixgame_science.reaction_thermodynamics import (
    arrhenius_rate_constant, reaction_enthalpy_j_mol, reaction_thermal_classification,
)
from matrixgame_science.relativity import weak_field_clock_rate_ratio
from matrixgame_science.spatial_physics import inverse_power_acceleration, project_4d_to_3d, rotate_4d


def main():
    print("p-subshell capacity:", subshell_capacity(1))
    print("O2- electron count:", electron_count(8, charge=-2))
    for dimension in (2, 3, 4):
        acceleration = inverse_power_acceleration(
            (2.0,) + (0.0,) * (dimension - 1),
            (0.0,) * dimension, 10.0, 1.0, dimension,
        )
        print(f"{dimension}D model acceleration:", acceleration)
    rotated = rotate_4d((1.0, 0.0, 0.0, 1.0), (0, 3), 0.5)
    print("4D rotated point:", rotated)
    print("4D -> 3D perspective:", project_4d_to_3d(rotated))
    rate = arrhenius_rate_constant(1.0e10, 75_000.0, 298.15)
    print("Illustrative Arrhenius rate constant:", rate)
    water_formation = reaction_enthalpy_j_mol((-1.0, -0.5, 1.0), (0.0, 0.0, -285_830.0))
    print("Water formation enthalpy (J/mol):", water_formation)
    print("Reaction class:", reaction_thermal_classification(water_formation))
    high_clock = weak_field_clock_rate_ratio(-5.0e7, 0.0, -6.0e7, 0.0)
    print("Higher-potential clock-rate ratio:", high_clock)


if __name__ == "__main__":
    main()
