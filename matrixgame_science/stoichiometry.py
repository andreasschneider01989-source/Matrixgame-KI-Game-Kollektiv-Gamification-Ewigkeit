"""Exact formula parsing and neutral-reaction stoichiometric balancing.

This module checks conservation of element atoms. It does not predict whether a
reaction is chemically feasible, fast, safe, or thermodynamically favorable.
"""
from __future__ import annotations

from dataclasses import dataclass
from fractions import Fraction
from math import gcd, lcm
import re
from typing import Sequence

# IUPAC element symbols, H through Og. Names and physical properties live in
# separately sourced datasets; this list is only a parser vocabulary.
ELEMENT_SYMBOLS = frozenset("""
H He Li Be B C N O F Ne Na Mg Al Si P S Cl Ar K Ca
Sc Ti V Cr Mn Fe Co Ni Cu Zn Ga Ge As Se Br Kr Rb Sr
Y Zr Nb Mo Tc Ru Rh Pd Ag Cd In Sn Sb Te I Xe Cs Ba
La Ce Pr Nd Pm Sm Eu Gd Tb Dy Ho Er Tm Yb Lu
Hf Ta W Re Os Ir Pt Au Hg Tl Pb Bi Po At Rn
Fr Ra Ac Th Pa U Np Pu Am Cm Bk Cf Es Fm Md No Lr
Rf Db Sg Bh Hs Mt Ds Rg Cn Nh Fl Mc Lv Ts Og
""".split())

_TOKEN_RE = re.compile(r"[A-Z][a-z]?|[0-9]+|[()]")
MAX_FORMULA_LENGTH = 1024
MAX_GROUP_DEPTH = 64
MAX_MULTIPLIER = 1_000_000
MAX_SPECIES_PER_REACTION = 32


class StoichiometryError(ValueError):
    """Base error for a malformed or non-balanceable reaction."""


class UnderdeterminedReactionError(StoichiometryError):
    """Raised when multiple independent stoichiometric solutions exist."""


@dataclass(frozen=True)
class BalancedReaction:
    """A reaction with positive integer coefficients and parsed species."""

    reactants: tuple[str, ...]
    products: tuple[str, ...]
    reactant_coefficients: tuple[int, ...]
    product_coefficients: tuple[int, ...]

    @property
    def coefficients(self) -> tuple[int, ...]:
        """Coefficients in reactant-then-product species order."""
        return self.reactant_coefficients + self.product_coefficients

    def format_equation(self, arrow: str = "->") -> str:
        """Return a compact equation; coefficients of one are omitted."""
        if arrow not in {"->", "→"}:
            raise ValueError("arrow must be '->' or '→'.")

        def render(species: tuple[str, ...], coeffs: tuple[int, ...]) -> str:
            return " + ".join(
                (f"{coefficient} " if coefficient != 1 else "") + formula
                for formula, coefficient in zip(species, coeffs)
            )

        return f"{render(self.reactants, self.reactant_coefficients)} {arrow} " \
            f"{render(self.products, self.product_coefficients)}"

    def atom_totals(self) -> tuple[dict[str, int], dict[str, int]]:
        """Return total atom counts on the reactant and product sides."""
        return (
            _side_totals(self.reactants, self.reactant_coefficients),
            _side_totals(self.products, self.product_coefficients),
        )

    def conservation_residuals(self) -> dict[str, int]:
        """Return product-minus-reactant atom counts; a balanced result is all 0."""
        left, right = self.atom_totals()
        elements = sorted(set(left) | set(right))
        return {element: right.get(element, 0) - left.get(element, 0) for element in elements}


def parse_formula(formula: str) -> dict[str, int]:
    """Parse a neutral chemical formula, including nested parentheses.

    Examples: H2O -> {H: 2, O: 1}; Al2(SO4)3 -> {Al: 2, S: 3, O: 12}.
    Ionic charges, isotope prefixes, hydrate separators and dot adducts are not
    part of this first grammar and are rejected rather than silently ignored.
    """
    if not isinstance(formula, str):
        raise TypeError("formula must be a string.")
    text = formula.strip()
    if not text:
        raise ValueError("formula must not be empty.")
    if len(text) > MAX_FORMULA_LENGTH:
        raise ValueError(f"formula exceeds the {MAX_FORMULA_LENGTH}-character limit.")

    tokens = _TOKEN_RE.findall(text)
    if not tokens or "".join(tokens) != text:
        raise ValueError(f"Unsupported character or notation in formula: {formula!r}")

    position = 0

    def multiplier() -> int:
        nonlocal position
        if position < len(tokens) and tokens[position].isdigit():
            value = int(tokens[position])
            position += 1
            if value <= 0 or value > MAX_MULTIPLIER:
                raise ValueError(
                    f"Subscripts and group multipliers must be between 1 and {MAX_MULTIPLIER}."
                )
            return value
        return 1

    def parse_group(expect_close: bool, depth: int = 0) -> dict[str, int]:
        nonlocal position
        if depth > MAX_GROUP_DEPTH:
            raise ValueError(f"Formula nesting exceeds the {MAX_GROUP_DEPTH}-group limit.")
        counts: dict[str, int] = {}
        saw_component = False

        while position < len(tokens):
            token = tokens[position]
            if token == ")":
                if not expect_close:
                    raise ValueError("Unmatched closing parenthesis in formula.")
                if not saw_component:
                    raise ValueError("Empty parentheses are not a chemical group.")
                position += 1
                return counts

            if token == "(":
                position += 1
                nested = parse_group(True, depth + 1)
                factor = multiplier()
                for symbol, count in nested.items():
                    counts[symbol] = counts.get(symbol, 0) + count * factor
                saw_component = True
                continue

            if token.isdigit():
                raise ValueError("A formula component must begin with an element or '('.")

            if token not in ELEMENT_SYMBOLS:
                raise ValueError(f"Unknown element symbol: {token}")

            position += 1
            factor = multiplier()
            counts[token] = counts.get(token, 0) + factor
            saw_component = True

        if expect_close:
            raise ValueError("Missing closing parenthesis in formula.")
        if not saw_component:
            raise ValueError("formula must contain at least one element.")
        return counts

    result = parse_group(False)
    if position != len(tokens):
        raise ValueError("Unexpected trailing formula tokens.")
    return result


def balance_reaction(reactants: Sequence[str], products: Sequence[str]) -> BalancedReaction:
    """Balance a neutral reaction using an exact rational null-space method.

    One matrix row is created per element and one column per species. Reactant
    counts are negative and product counts positive. The coefficient vector c
    must satisfy A*c = 0. Exact Fraction-based RREF avoids floating-point
    rounding. This MVP accepts only a one-dimensional null space with one
    strictly positive solution (up to scale); ambiguous cases fail closed.
    """
    left_species = _validate_species_sequence(reactants, "reactants")
    right_species = _validate_species_sequence(products, "products")
    all_species = left_species + right_species
    if len(all_species) > MAX_SPECIES_PER_REACTION:
        raise ValueError(f"A reaction may contain at most {MAX_SPECIES_PER_REACTION} species.")

    parsed = [parse_formula(species) for species in all_species]
    elements = sorted({element for item in parsed for element in item})
    n_reactants = len(left_species)

    matrix = []
    for element in elements:
        row = []
        for index, composition in enumerate(parsed):
            count = composition.get(element, 0)
            row.append(Fraction(-count if index < n_reactants else count))
        matrix.append(row)

    reduced, pivot_columns = _reduced_row_echelon_form(matrix)
    free_columns = [column for column in range(len(all_species)) if column not in pivot_columns]
    if not free_columns:
        raise StoichiometryError("The reaction has no non-zero stoichiometric solution.")
    if len(free_columns) != 1:
        raise UnderdeterminedReactionError(
            "The reaction has multiple independent balancing solutions; specify a narrower species set."
        )

    free_column = free_columns[0]
    vector = [Fraction(0) for _ in all_species]
    vector[free_column] = Fraction(1)
    for row_index, pivot_column in enumerate(pivot_columns):
        vector[pivot_column] = -reduced[row_index][free_column]

    if any(value == 0 for value in vector):
        raise StoichiometryError("At least one listed species would receive a zero coefficient.")
    if all(value < 0 for value in vector):
        vector = [-value for value in vector]
    elif not all(value > 0 for value in vector):
        raise StoichiometryError("No balance with strictly positive coefficients exists for these species.")

    denominator_lcm = 1
    for value in vector:
        denominator_lcm = lcm(denominator_lcm, value.denominator)
    integer_vector = [int(value * denominator_lcm) for value in vector]
    common_factor = 0
    for value in integer_vector:
        common_factor = gcd(common_factor, value)
    coefficients = tuple(value // common_factor for value in integer_vector)

    result = BalancedReaction(
        reactants=left_species,
        products=right_species,
        reactant_coefficients=coefficients[:n_reactants],
        product_coefficients=coefficients[n_reactants:],
    )
    if any(result.conservation_residuals().values()):
        raise ArithmeticError("Internal error: calculated coefficients do not conserve atoms.")
    return result


def balance_equation(equation: str) -> BalancedReaction:
    """Parse and balance an unweighted neutral equation using -> or →."""
    if not isinstance(equation, str):
        raise TypeError("equation must be a string.")
    has_ascii, has_unicode = "->" in equation, "→" in equation
    if has_ascii == has_unicode:
        raise ValueError("Provide exactly one reaction arrow: '->' or '→'.")
    arrow = "->" if has_ascii else "→"
    sides = equation.split(arrow)
    if len(sides) != 2:
        raise ValueError("A reaction equation must contain exactly one arrow.")

    def split_side(side: str, side_name: str) -> tuple[str, ...]:
        items = tuple(part.strip() for part in side.split("+"))
        if not items or any(not item for item in items):
            raise ValueError(f"{side_name} must contain one or more formulas separated by '+'.")
        return items

    return balance_reaction(split_side(sides[0], "reactants"), split_side(sides[1], "products"))


def _validate_species_sequence(species: Sequence[str], name: str) -> tuple[str, ...]:
    if isinstance(species, (str, bytes)):
        raise TypeError(f"{name} must be a sequence of formula strings, not one string.")
    values = tuple(species)
    if not values or any(not isinstance(value, str) or not value.strip() for value in values):
        raise ValueError(f"{name} must contain one or more non-empty formula strings.")
    return tuple(value.strip() for value in values)


def _reduced_row_echelon_form(matrix: list[list[Fraction]]) -> tuple[list[list[Fraction]], list[int]]:
    if not matrix:
        raise ValueError("A stoichiometric matrix must contain at least one element row.")
    rows = [list(row) for row in matrix]
    column_count = len(rows[0])
    pivot_columns: list[int] = []
    pivot_row = 0

    for column in range(column_count):
        pivot = next((r for r in range(pivot_row, len(rows)) if rows[r][column] != 0), None)
        if pivot is None:
            continue
        rows[pivot_row], rows[pivot] = rows[pivot], rows[pivot_row]
        pivot_value = rows[pivot_row][column]
        rows[pivot_row] = [value / pivot_value for value in rows[pivot_row]]

        for row_index in range(len(rows)):
            if row_index == pivot_row:
                continue
            factor = rows[row_index][column]
            if factor:
                rows[row_index] = [
                    value - factor * pivot_entry
                    for value, pivot_entry in zip(rows[row_index], rows[pivot_row])
                ]

        pivot_columns.append(column)
        pivot_row += 1
        if pivot_row == len(rows):
            break

    return rows, pivot_columns


def _side_totals(species: tuple[str, ...], coefficients: tuple[int, ...]) -> dict[str, int]:
    totals: dict[str, int] = {}
    for formula, coefficient in zip(species, coefficients):
        for element, count in parse_formula(formula).items():
            totals[element] = totals.get(element, 0) + count * coefficient
    return totals
