import pytest

from matrixgame_science.stoichiometry import (
    ELEMENT_SYMBOLS,
    StoichiometryError,
    UnderdeterminedReactionError,
    balance_equation,
    balance_reaction,
    parse_formula,
)


def test_element_symbol_registry_contains_118_unique_symbols():
    assert len(ELEMENT_SYMBOLS) == 118


def test_parse_simple_formula():
    assert parse_formula("H2O") == {"H": 2, "O": 1}


def test_parse_nested_parentheses():
    assert parse_formula("Al2(SO4)3") == {"Al": 2, "S": 3, "O": 12}
    with pytest.raises(ValueError):
        parse_formula("K4[Fe(CN)6]")


def test_parse_multi_level_parentheses():
    assert parse_formula("Ca3(PO4)2") == {"Ca": 3, "P": 2, "O": 8}
    assert parse_formula("Mg(OH)2") == {"Mg": 1, "O": 2, "H": 2}


def test_rejects_unknown_symbols_and_unsupported_notation():
    for formula in ("Xx2", "Fe3+", "CuSO4·5H2O", "Mg(OH", "H2)", "H0", "2H2"):
        with pytest.raises((ValueError, TypeError)):
            parse_formula(formula)
    with pytest.raises(ValueError):
        parse_formula("H" + "(" * 65 + "O" + ")" * 65)
    with pytest.raises(ValueError):
        parse_formula("H" + "9" * 8)


def test_balances_water_formation():
    reaction = balance_equation("H2 + O2 -> H2O")
    assert reaction.coefficients == (2, 1, 2)
    assert reaction.format_equation() == "2 H2 + O2 -> 2 H2O"
    assert all(value == 0 for value in reaction.conservation_residuals().values())


def test_balances_iron_oxide():
    reaction = balance_equation("Fe + O2 → Fe2O3")
    assert reaction.coefficients == (4, 3, 2)


def test_balances_ammonia_synthesis():
    reaction = balance_reaction(("N2", "H2"), ("NH3",))
    assert reaction.coefficients == (1, 3, 2)


def test_balances_ethane_combustion():
    reaction = balance_equation("C2H6 + O2 -> CO2 + H2O")
    assert reaction.coefficients == (2, 7, 4, 6)


def test_ambiguous_species_set_fails_closed():
    with pytest.raises(UnderdeterminedReactionError):
        balance_equation("H2 + O2 -> H2O + H2O2")


def test_impossible_species_set_fails_closed():
    with pytest.raises(StoichiometryError):
        balance_equation("H2 + O2 -> CO2")


def test_invalid_equations_fail_closed():
    for equation in ("H2 + O2", "H2 ->", "-> H2", "H2 -> H2 -> H2", "H2 + + O2 -> H2O"):
        with pytest.raises((ValueError, TypeError)):
            balance_equation(equation)
