"""Physik-Kern für das Matrixgame-Labor: Einheiten, Kollisionen, Reichweiten.

Reuses the dimension-checked ``matrixgame_science.units`` approach where present,
but stays dependency-free so any agent (human or LLM) can import and extend it.

Erweiterbar: neue Kollisionstypen in ``resolve_collision``, neue Kräfte als
 reine Funktionen ``(state, dt) -> delta`` registrierbar über ``FORCE_REGISTRY``.
"""
from __future__ import annotations

import math
from dataclasses import dataclass, field
from typing import Callable, Dict, List, Optional, Sequence, Tuple

Vector = Tuple[float, ...]


# ---------------------------------------------------------------- Vektoren --

def v_add(a: Vector, b: Vector) -> Vector:
    return tuple(x + y for x, y in zip(a, b))


def v_sub(a: Vector, b: Vector) -> Vector:
    return tuple(x - y for x, y in zip(a, b))


def v_scale(a: Vector, s: float) -> Vector:
    return tuple(x * s for x in a)


def v_dot(a: Vector, b: Vector) -> float:
    return sum(x * y for x, y in zip(a, b))


def v_len(a: Vector) -> float:
    return math.sqrt(v_dot(a, a))


def v_norm(a: Vector, fallback: Vector = (0.0,)) -> Vector:
    length = v_len(a)
    if length < 1e-12:
        return fallback
    return tuple(x / length for x in a)


# ------------------------------------------------------------- Körper / Welt --

@dataclass
class Body:
    """Punktmasse mit Radius – Basis für alle Spiele (TD, Settler, Kanonen...)."""
    body_id: str
    position: Vector = (0.0, 0.0)
    velocity: Vector = (0.0, 0.0)
    mass: float = 1.0
    radius: float = 0.5
    restitution: float = 0.8          # 0 = hart/unelastisch, 1 = perfekt elastisch
    team: int = 0
    alive: bool = True
    tags: Dict[str, float] = field(default_factory=dict)

    def kinetic_energy(self) -> float:
        return 0.5 * self.mass * v_dot(self.velocity, self.velocity)

    def momentum(self) -> Vector:
        return v_scale(self.velocity, self.mass)


def step_kinematics(bodies: Sequence[Body], dt: float) -> None:
    """Expliziter Euler-Schritt; dt muss > 0 sein."""
    if dt <= 0:
        raise ValueError("dt must be positive")
    for b in bodies:
        if b.alive:
            b.position = v_add(b.position, v_scale(b.velocity, dt))


# Registry: agents can add gravity/wind/drag functions without touching the core.
FORCE_REGISTRY: Dict[str, Callable[[Body, float], Vector]] = {}


def register_force(name: str, fn: Callable[[Body, float], Vector]) -> None:
    FORCE_REGISTRY[name] = fn


def apply_forces(bodies: Sequence[Body], dt: float, enabled: Optional[Sequence[str]] = None) -> None:
    names = list(FORCE_REGISTRY) if enabled is None else list(enabled)
    for b in bodies:
        if not b.alive:
            continue
        accel = (0.0,) * len(b.velocity)
        for name in names:
            fn = FORCE_REGISTRY.get(name)
            if fn is None:
                raise KeyError(f"unknown force '{name}'; registered: {sorted(FORCE_REGISTRY)}")
            accel = v_add(accel, fn(b, dt))
        b.velocity = v_add(b.velocity, v_scale(accel, dt))


# ------------------------------------------------------------ Kollisionen ----

def circles_overlap(a: Body, b: Body) -> bool:
    d = v_sub(b.position, a.position)
    # compare squared distance to avoid sqrt in the broad phase
    return v_dot(d, d) <= (a.radius + b.radius) ** 2


def resolve_circle_collision(a: Body, b: Body) -> Optional[float]:
    """Elastischer Stoß zweier Kreise (Impulsverfahren).

    Returns the impulse magnitude (>= 0) or ``None`` when nothing happened.
    Positions are separated so bodies never stick together.
    """
    n = v_norm(v_sub(b.position, a.position), fallback=(1.0, 0.0))
    dist = v_len(v_sub(b.position, a.position))
    overlap = a.radius + b.radius - dist
    if overlap < 0:
        return None
    # positional correction (split by inverse mass)
    inv_a = 1.0 / a.mass if a.mass > 0 else 0.0
    inv_b = 1.0 / b.mass if b.mass > 0 else 0.0
    total_inv = inv_a + inv_b
    if total_inv == 0:
        return None
    a.position = v_sub(a.position, v_scale(n, overlap * inv_a / total_inv))
    b.position = v_add(b.position, v_scale(n, overlap * inv_b / total_inv))
    rel = v_dot(v_sub(b.velocity, a.velocity), n)
    if rel > 0:  # already separating
        return 0.0
    e = min(a.restitution, b.restitution)
    j = -(1.0 + e) * rel / total_inv
    impulse = v_scale(n, j)
    a.velocity = v_sub(a.velocity, v_scale(impulse, inv_a))
    b.velocity = v_add(b.velocity, v_scale(impulse, inv_b))
    return j


def collide_all(bodies: Sequence[Body]) -> List[Tuple[str, str, float]]:
    """Schmaler Pfad O(n²) – für Laborgrößen (<~2000 Körpern) völlig ausreichend.
    Für größere Welten: spatial hash oder Sweep-and-Prune ergänzen."""
    events: List[Tuple[str, str, float]] = []
    alive = [b for b in bodies if b.alive]
    for i in range(len(alive)):
        for k in range(i + 1, len(alive)):
            a, b = alive[i], alive[k]
            if circles_overlap(a, b):
                j = resolve_circle_collision(a, b)
                if j is not None and j > 0:
                    events.append((a.body_id, b.body_id, j))
    return events


# --------------------------------------------------- Fernkampf / ballistics --

def ballistic_step(pos: Vector, vel: Vector, gravity: Vector, drag: float, dt: float) -> Tuple[Vector, Vector]:
    """Ein Simulationsschritt für Projektile (Kanonen, Türme, Pfeile).

    drag: Luftwiderstands-Koeffizient (linear, stabil für kleine dt*drag<1).
    """
    if dt * drag >= 1.0:
        raise ValueError("unstable step: dt*drag must stay below 1")
    new_vel = v_add(v_scale(vel, 1.0 - dt * drag), v_scale(gravity, dt))
    new_pos = v_add(pos, v_scale(new_vel, dt))
    return new_pos, new_vel


def projectile_hits(projectile: Body, target: Body) -> bool:
    return projectile.alive and target.alive and circles_overlap(projectile, target)


def aim_ballistic_launch(shooter: Body, target: Body, speed: float,
                         gravity: Vector, drag: float,
                         max_iterations: int = 64) -> Vector:
    """Iterative Zielhilfe: korrigiert die Abfeuerungsrichtung bis zum Einschlag.

    Reine Analysis-Hilfsfunktion – jede KI/LLM kann sie als 'aim assist'
    oder zum Kalibrieren von Turm-/Kanonenlogik verwenden.
    """
    if speed <= 0:
        raise ValueError("speed must be positive")
    dirv = v_norm(v_sub(target.position, shooter.position), fallback=(1.0, 0.0))
    best = dirv
    for _ in range(max_iterations):
        pos, vel = shooter.position, v_scale(dirv, speed)
        hit = False
        for _ in range(2000):
            pos, vel = ballistic_step(pos, vel, gravity, drag, 0.02)
            d = v_len(v_sub(pos, target.position))
            if d <= target.radius + 0.5:
                hit = True
                break
            if v_dot(vel, v_sub(target.position, pos)) < 0 and d > v_len(v_sub(target.position, shooter.position)):
                break  # moving away past the target
        if hit:
            return dirv
        # simple proportional correction toward the miss point
        miss = v_sub(target.position, pos)
        dirv = v_norm(v_add(dirv, v_scale(miss, 0.05)), fallback=best)
        best = dirv
    return best


# ------------------------------------------- Entscheidungsfindung (Utility) --

def utility_pick(options: Sequence[str], scores: Sequence[float],
                 temperature: float = 0.0, rng=None) -> str:
    """Greedy oder softmax-gewürfelte Auswahl – Grundbaustein für Agent-KI.

    temperature=0 → deterministisch (gut für Tests); höher → erforscht Optionen.
    """
    if not options or len(options) != len(scores):
        raise ValueError("options and scores must be equally long and non-empty")
    if temperature <= 0:
        return options[max(range(len(scores)), key=lambda i: scores[i])]
    m = max(scores)
    weights = [math.exp((s - m) / temperature) for s in scores]
    total = sum(weights)
    r = (rng.random() if rng is not None else _default_rng()) * total
    acc = 0.0
    for opt, w in zip(options, weights):
        acc += w
        if r <= acc:
            return opt
    return options[-1]


_rng_state = 123456789


def _default_rng() -> float:
    """Deterministischer Mini-RNG (LCG), damit Runs reproduzierbar bleiben."""
    global _rng_state
    _rng_state = (_rng_state * 1103515245 + 12345) % (1 << 31)
    return _rng_state / (1 << 31)


def set_seed(seed: int) -> None:
    global _rng_state
    _rng_state = int(seed) % (1 << 31) or 1
