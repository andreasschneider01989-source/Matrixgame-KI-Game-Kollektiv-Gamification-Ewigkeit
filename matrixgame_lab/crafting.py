"""Crafting: Rezepte, Ressourcen, Arbeitsbänke, Entdeckungsbaum.

Offene Datenstruktur: REZEPTE ist ein Dictionary; jede Intelligenz kann neue
Rezepte zur Laufzeit registrieren (`register_recipe`) oder als JSON laden.
"""
from __future__ import annotations

import json
from dataclasses import dataclass, field
from typing import Dict, List, Optional, Sequence, Tuple


@dataclass(frozen=True)
class Recipe:
    output: str
    count: int
    inputs: Dict[str, int]              # resource -> amount
    station: str = "hand"               # hand | bench | forge | lab | workshop
    unlock_requires: Tuple[str, ...] = ()   # previously crafted item ids
    xp: int = 10

    def can_craft(self, inventory: Dict[str, int], unlocked_stations: Sequence[str]) -> bool:
        if self.station not in unlocked_stations:
            return False
        return all(inventory.get(res, 0) >= amt for res, amt in self.inputs.items())


REZEPTE: Dict[str, Recipe] = {}


def register_recipe(r: Recipe) -> None:
    REZEPTE[r.output] = r


def _bootstrap_recipes() -> None:
    tree = ("wood", 1, {"forest": 1}, "hand")
    register_recipe(Recipe("planks", 2, {"wood": 1}))
    register_recipe(Recipe("stick", 4, {"planks": 1}))
    register_recipe(Recipe("stone", 1, {"quarry": 1}))
    register_recipe(Recipe("stone_brick", 2, {"stone": 2}, "bench"))
    register_recipe(Recipe("workbench", 1, {"planks": 4}))
    register_recipe(Recipe("forge", 1, {"stone_brick": 4, "wood": 2}, "workbench"))
    register_recipe(Recipe("iron_ingot", 1, {"iron_ore": 2, "coal": 1}, "forge"))
    register_recipe(Recipe("sword", 1, {"iron_ingot": 1, "stick": 1}, "forge",
                           unlock_requires=("iron_ingot",), xp=30))
    register_recipe(Recipe("bow", 1, {"stick": 3, "planks": 1}, "workbench", xp=25))
    register_recipe(Recipe("cannon_barrel", 1, {"iron_ingot": 4, "stone_brick": 2}, "forge", xp=60))
    register_recipe(Recipe("gunpowder", 2, {"coal": 2, "quarry": 1}, "lab", xp=40))
    register_recipe(Recipe("settler_hut", 1, {"planks": 6, "stone_brick": 3}, "workbench", xp=50))
    register_recipe(Recipe("tower", 1, {"stone_brick": 6, "planks": 2}, "workbench", xp=55))
    del tree


_bootstrap_recipes()


STATIONS: Dict[str, str] = {
    "hand": "Basis-Handwerk ohne Infrastruktur",
    "workbench": "Werkbank (craftbar)",
    "bench": "einfache Werkbank",
    "forge": "Schmiede (craftbar)",
    "lab": "Labor für Chemie/Pulver (craftbar)",
}


@dataclass
class CraftingState:
    """Inventar + freigeschaltete Stationen + Craft-Historie (für Quests/KI)."""
    inventory: Dict[str, int] = field(default_factory=dict)
    stations: List[str] = field(default_factory=lambda: ["hand"])
    history: List[dict] = field(default_factory=list)

    def gather(self, resource: str, amount: int = 1) -> None:
        self.inventory[resource] = self.inventory.get(resource, 0) + max(0, amount)

    def available_recipes(self) -> List[Recipe]:
        return [r for r in REZEPTE.values() if r.can_craft(self.inventory, self.stations)]

    def craftable_outputs(self) -> List[str]:
        return sorted(r.output for r in self.available_recipes())

    def craft(self, output: str) -> Tuple[bool, str]:
        recipe = REZEPTE.get(output)
        if recipe is None:
            return False, f"kein Rezept für '{output}'"
        if not recipe.can_craft(self.inventory, self.stations):
            missing = {k: v - self.inventory.get(k, 0) for k, v in recipe.inputs.items()
                       if self.inventory.get(k, 0) < v}
            reason = f"fehlende Ressourcen {missing}" if missing else f"Station '{recipe.station}' fehlt"
            return False, reason
        for res, amt in recipe.inputs.items():
            self.inventory[res] -= amt
        self.inventory[output] = self.inventory.get(output, 0) + recipe.count
        if output in STATIONS and output not in self.stations:
            self.stations.append(output)
        entry = {"t": "craft", "output": output, "count": recipe.count, "xp": recipe.xp}
        self.history.append(entry)
        return True, json.dumps(entry, ensure_ascii=False)

    # ---------------- LLM-friendly serialization
    def to_json(self) -> str:
        return json.dumps({"inventory": self.inventory, "stations": self.stations,
                           "history_len": len(self.history)}, ensure_ascii=False)

    @classmethod
    def from_json(cls, raw: str) -> "CraftingState":
        d = json.loads(raw)
        return cls(inventory=d.get("inventory", {}), stations=d.get("stations", ["hand"]))


def load_recipes_from_json(path: str) -> int:
    """Externe Rezept-Pakete laden – so können Community/LLM-Erweiterungen
    Recipes teilen, ohne den Kern zu forkren."""
    with open(path, "r", encoding="utf-8") as fh:
        data = json.load(fh)
    n = 0
    for item in data.get("recipes", []):
        register_recipe(Recipe(
            output=item["output"], count=item.get("count", 1),
            inputs=item["inputs"], station=item.get("station", "hand"),
            unlock_requires=tuple(item.get("unlock_requires", ())),
            xp=item.get("xp", 10)))
        n += 1
    return n
