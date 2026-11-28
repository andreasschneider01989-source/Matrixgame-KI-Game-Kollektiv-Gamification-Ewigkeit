"""Quest 008: small deterministic rigid-box physics reference model.

This is deliberately not a general-purpose physics engine. It models gravity
along world -Y, a flat ground plane, and vertical contacts between axis-aligned
boxes whose X/Z footprints overlap. Integration uses semi-implicit Euler and
a fixed time step. All quantities use SI units.
"""
from __future__ import annotations

from dataclasses import dataclass, field
import math


Vector3 = tuple[float, float, float]
GROUND_CONTACT_TOLERANCE_M = 1e-10


def _finite_vector(value: Vector3, name: str) -> None:
    if len(value) != 3 or not all(math.isfinite(float(v)) for v in value):
        raise ValueError(f"{name} must contain three finite numbers")


@dataclass
class RigidBox:
    body_id: str
    position_m: Vector3
    half_extents_m: Vector3
    mass_kg: float
    velocity_m_s: Vector3 = (0.0, 0.0, 0.0)
    restitution: float = 0.0

    def __post_init__(self) -> None:
        if not self.body_id.strip():
            raise ValueError("body_id must be non-empty")
        _finite_vector(self.position_m, "position_m")
        _finite_vector(self.half_extents_m, "half_extents_m")
        _finite_vector(self.velocity_m_s, "velocity_m_s")
        if any(v <= 0 for v in self.half_extents_m):
            raise ValueError("half_extents_m must be positive")
        if not math.isfinite(self.mass_kg) or self.mass_kg <= 0:
            raise ValueError("mass_kg must be finite and positive")
        if not math.isfinite(self.restitution) or not 0 <= self.restitution <= 1:
            raise ValueError("restitution must be in [0, 1]")


@dataclass
class PhysicsWorld:
    bodies: dict[str, RigidBox]
    gravity_m_s2: Vector3 = (0.0, -9.81, 0.0)
    fixed_dt_s: float = 1.0 / 60.0
    ground_y_m: float = 0.0
    step_count: int = 0
    events: list[dict] = field(default_factory=list)

    def __post_init__(self) -> None:
        _finite_vector(self.gravity_m_s2, "gravity_m_s2")
        if not math.isfinite(self.fixed_dt_s) or self.fixed_dt_s <= 0:
            raise ValueError("fixed_dt_s must be finite and positive")
        if not math.isfinite(self.ground_y_m):
            raise ValueError("ground_y_m must be finite")
        if len(self.bodies) != len(set(self.bodies)):
            raise ValueError("body IDs must be unique")
        if any(key != body.body_id for key, body in self.bodies.items()):
            raise ValueError("body dictionary keys must match body IDs")

    def step(self, count: int = 1) -> None:
        """Advance exactly count fixed steps; iteration order is stable by body ID."""
        if not isinstance(count, int) or count < 0:
            raise ValueError("count must be a non-negative integer")
        for _ in range(count):
            dt = self.fixed_dt_s
            for body_id in sorted(self.bodies):
                body = self.bodies[body_id]
                vx, vy, vz = body.velocity_m_s
                gx, gy, gz = self.gravity_m_s2
                vx, vy, vz = vx + gx * dt, vy + gy * dt, vz + gz * dt
                px, py, pz = body.position_m
                body.velocity_m_s = (vx, vy, vz)
                body.position_m = (px + vx * dt, py + vy * dt, pz + vz * dt)

            self._resolve_ground_contacts()
            self._resolve_vertical_box_contacts()
            # Box positional correction must not push a ground-supported body
            # through the ground plane. The next step starts from valid support.
            self._resolve_ground_contacts()
            self.step_count += 1

    def _is_ground_supported(self, body: RigidBox) -> bool:
        """Whether the ground currently supports this body against downward motion."""
        bottom_y = body.position_m[1] - body.half_extents_m[1]
        return (
            bottom_y <= self.ground_y_m + GROUND_CONTACT_TOLERANCE_M
            and body.velocity_m_s[1] <= 0.0
        )

    def _resolve_ground_contacts(self) -> None:
        for body_id in sorted(self.bodies):
            body = self.bodies[body_id]
            x, y, z = body.position_m
            hx, hy, hz = body.half_extents_m
            if y - hy < self.ground_y_m:
                body.position_m = (x, self.ground_y_m + hy, z)
                vy = body.velocity_m_s[1]
                if vy < 0:
                    body.velocity_m_s = (
                        body.velocity_m_s[0], -vy * body.restitution,
                        body.velocity_m_s[2],
                    )
                self.events.append({"type": "ground_contact", "body_id": body_id,
                                    "step": self.step_count + 1})

    def _resolve_vertical_box_contacts(self) -> None:
        ids = sorted(self.bodies)
        for index, first_id in enumerate(ids):
            for second_id in ids[index + 1:]:
                first, second = self.bodies[first_id], self.bodies[second_id]
                ax, ay, az = first.position_m
                bx, by, bz = second.position_m
                ahx, ahy, ahz = first.half_extents_m
                bhx, bhy, bhz = second.half_extents_m
                overlap_x = ahx + bhx - abs(ax - bx)
                overlap_y = ahy + bhy - abs(ay - by)
                overlap_z = ahz + bhz - abs(az - bz)
                if overlap_x <= 0 or overlap_y <= 0 or overlap_z <= 0:
                    continue

                # Quest 008 resolves only the vertical contact axis. A body
                # resting on the ground acts as an immovable support on this axis.
                normal = 1.0 if by >= ay else -1.0
                inv_a = 0.0 if self._is_ground_supported(first) else 1.0 / first.mass_kg
                inv_b = 0.0 if self._is_ground_supported(second) else 1.0 / second.mass_kg
                inv_sum = inv_a + inv_b
                if inv_sum <= 0.0:
                    # Both bodies are constrained by the ground; this simplified
                    # vertical-only solver cannot resolve their lateral overlap.
                    continue

                correction = overlap_y / inv_sum
                first.position_m = (ax, ay - normal * correction * inv_a, az)
                second.position_m = (bx, by + normal * correction * inv_b, bz)

                relative_v = (second.velocity_m_s[1] - first.velocity_m_s[1]) * normal
                if relative_v < 0:
                    restitution = min(first.restitution, second.restitution)
                    impulse = -(1.0 + restitution) * relative_v / inv_sum
                    first.velocity_m_s = (
                        first.velocity_m_s[0],
                        first.velocity_m_s[1] - normal * impulse * inv_a,
                        first.velocity_m_s[2],
                    )
                    second.velocity_m_s = (
                        second.velocity_m_s[0],
                        second.velocity_m_s[1] + normal * impulse * inv_b,
                        second.velocity_m_s[2],
                    )
                self.events.append({
                    "type": "box_contact", "body_ids": [first_id, second_id],
                    "step": self.step_count + 1,
                })

    def snapshot(self) -> dict:
        return {
            "step_count": self.step_count,
            "fixed_dt_s": self.fixed_dt_s,
            "gravity_m_s2": list(self.gravity_m_s2),
            "ground_y_m": self.ground_y_m,
            "bodies": {
                key: {
                    "position_m": list(body.position_m),
                    "velocity_m_s": list(body.velocity_m_s),
                    "mass_kg": body.mass_kg,
                    "half_extents_m": list(body.half_extents_m),
                    "restitution": body.restitution,
                }
                for key, body in sorted(self.bodies.items())
            },
            "events": list(self.events),
            "status": "SYNTHETIC_DETERMINISTIC_PHYSICS",
        }
