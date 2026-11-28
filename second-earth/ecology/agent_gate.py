"""Quest 009: proposal-only boundary for collective ecosystem agents."""
from __future__ import annotations

from dataclasses import dataclass

from ecology.water_cycle import EcosystemState, WaterCycleParameters


@dataclass(frozen=True)
class EcosystemProposal:
    proposal_id: str
    candidate_state: EcosystemState
    source_agent: str

    def __post_init__(self) -> None:
        if not self.proposal_id.strip() or not self.source_agent.strip():
            raise ValueError("proposal_id and source_agent must be non-empty")


def apply_reviewed_proposal(
    current_state: EcosystemState,
    proposal: EcosystemProposal,
    parameters: WaterCycleParameters,
    *,
    approved: bool,
) -> EcosystemState:
    """Return the candidate only after explicit approval; never mutate state."""
    if not approved:
        return current_state
    candidate = proposal.candidate_state
    if candidate.soil_water_m3 > parameters.soil_capacity_m3:
        raise ValueError("proposal exceeds soil water capacity")
    if candidate.surface_water_m3 > parameters.surface_capacity_m3:
        raise ValueError("proposal exceeds surface water capacity")
    return candidate
