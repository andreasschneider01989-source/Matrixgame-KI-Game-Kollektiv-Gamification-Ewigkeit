"""Matrixgame Lab – wiederverwendbare Gamifizierungs-Basis (Open Source, MIT).

Kerne:
* ``physics``      – Kollisionen, Ballistik, Utility-Entscheidungen
* ``units``        – Nahkampf/Fernkampf, Moral, Status, XP
* ``gamification`` – Achievements, Quests, Streaks, verantwortungsvolle Kurven
* ``crafting``     – Rezepte, Stationen, JSON-Erweiterbarkeit
* ``modes``        – Settler, Tower Defense, Kanonen-Duell, Nahkampf
* ``realtime``     – Advisor-Protokoll für LLM-Agenten + Event-Ledger

Startpunkt für Intelligenzen: `from matrixgame_lab import quickstart`.
Details & Roadmap: docs/MATRIXGAME_LAB.md und matrixgame_lab/AGENT_PLAYBOOK.md
"""
from .crafting import CraftingState, Recipe, REZEPTE, register_recipe
from .gamification import (ACHIEVEMENTS, Achievement, PlayerState, Quest,
                           diminishing_reward, level_from_xp, xp_for_level)
from .modes import (CannonDuelWorld, MeleeSkirmishWorld, MODES, SettlerWorld,
                    TowerDefenseWorld)
from .physics import Body, collide_all, register_force, utility_pick
from .realtime import ACTION_LIBRARY, GameSession, HeuristicAdvisor, register_action
from .units import STATUS_REGISTRY, Unit, WEAPON_TYPES, auto_combat_round


def quickstart(mode: str = "settler", player_id: str = "guest"):
    """Einzeiler für Menschen und Maschinen: Session inkl. Beispiel-Advisor."""
    session = GameSession(mode=mode, player=PlayerState(player_id=player_id))
    session.attach_advisor(HeuristicAdvisor())
    return session


__all__ = [
    "ACHIEVEMENTS", "ACTION_LIBRARY", "Achievement", "Body", "CannonDuelWorld",
    "CraftingState", "GameSession", "HeuristicAdvisor", "MODES",
    "MeleeSkirmishWorld", "PlayerState", "Quest", "Recipe", "REZEPTE", "SettlerWorld",
    "STATUS_REGISTRY", "TowerDefenseWorld", "Unit", "WEAPON_TYPES",
    "auto_combat_round", "collide_all", "diminishing_reward", "level_from_xp",
    "quickstart", "register_action", "register_force", "register_recipe",
    "utility_pick", "xp_for_level",
]
