"""Small runnable demonstration of the exact stoichiometry engine."""
from matrixgame_science.stoichiometry import balance_equation


def main() -> None:
    examples = (
        "H2 + O2 -> H2O",
        "Fe + O2 -> Fe2O3",
        "N2 + H2 -> NH3",
        "C2H6 + O2 -> CO2 + H2O",
    )
    print("MATRIXGAME CHEMISTRY LAB — STOICHIOMETRY 0.1")
    for equation in examples:
        balanced = balance_equation(equation)
        print(f"{equation:34} => {balanced.format_equation()}")
        print(f"  atom conservation residuals: {balanced.conservation_residuals()}")


if __name__ == "__main__":
    main()
