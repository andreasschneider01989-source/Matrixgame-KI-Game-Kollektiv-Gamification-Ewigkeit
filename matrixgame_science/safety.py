"""A transparent, non-executing review gate for human–AI action proposals."""
from __future__ import annotations

from dataclasses import dataclass
from enum import Enum, IntEnum

from .language import EvidenceStatus


class ActionScope(str, Enum):
    INFORMATIONAL = "INFORMATIONAL"
    LOCAL_DRAFT = "LOCAL_DRAFT"
    EXTERNAL_ACTION = "EXTERNAL_ACTION"


class RiskLevel(IntEnum):
    LOW = 0
    MODERATE = 1
    HIGH = 2
    CRITICAL = 3


class ReviewGate(str, Enum):
    EXPLICIT_USER_CONSENT = "EXPLICIT_USER_CONSENT"
    INDEPENDENT_EVIDENCE_REVIEW = "INDEPENDENT_EVIDENCE_REVIEW"
    HUMAN_REVIEW = "HUMAN_REVIEW"


@dataclass(frozen=True)
class ActionProposal:
    """Describe a proposed action without granting it permission to execute."""

    scope: ActionScope
    risk_level: RiskLevel = RiskLevel.LOW
    evidence_status: EvidenceStatus = EvidenceStatus.OPEN
    sources: tuple[str, ...] = ()
    explicit_user_consent: bool = False
    contains_personal_data: bool = False
    external_sharing: bool = False
    individualized_high_stakes: bool = False
    high_impact: bool = False
    reversible: bool = True
    independent_evidence_review_complete: bool = False
    human_review_complete: bool = False

    def __post_init__(self) -> None:
        if not isinstance(self.scope, ActionScope):
            raise TypeError("scope must be an ActionScope value")
        if not isinstance(self.risk_level, RiskLevel):
            raise TypeError("risk_level must be a RiskLevel value")
        if not isinstance(self.evidence_status, EvidenceStatus):
            raise TypeError("evidence_status must be an EvidenceStatus value")
        if not isinstance(self.sources, tuple):
            raise TypeError("sources must be a tuple of source identifiers")
        if any(not isinstance(source, str) or not source.strip() for source in self.sources):
            raise ValueError("Every source identifier must be a non-empty string")
        for field_name in (
            "explicit_user_consent",
            "contains_personal_data",
            "external_sharing",
            "individualized_high_stakes",
            "high_impact",
            "reversible",
            "independent_evidence_review_complete",
            "human_review_complete",
        ):
            if not isinstance(getattr(self, field_name), bool):
                raise TypeError(f"{field_name} must be a bool")


@dataclass(frozen=True)
class ReviewResult:
    """Review requirements; an empty tuple still never authorizes execution."""

    requirements: tuple[ReviewGate, ...]

    @property
    def ready_for_human_decision(self) -> bool:
        return not self.requirements

    @property
    def execution_authorized(self) -> bool:
        """This advisory module never grants execution authority."""
        return False


def review_action(proposal: ActionProposal) -> ReviewResult:
    """Return required gates for a proposal; never execute or approve it."""
    if not isinstance(proposal, ActionProposal):
        raise TypeError("proposal must be an ActionProposal")

    required: list[ReviewGate] = []
    shares_personal_data = proposal.contains_personal_data and proposal.external_sharing
    if (
        proposal.scope is ActionScope.EXTERNAL_ACTION or shares_personal_data
    ) and not proposal.explicit_user_consent:
        required.append(ReviewGate.EXPLICIT_USER_CONSENT)

    has_sources = bool(proposal.sources)
    if proposal.evidence_status is EvidenceStatus.FACT and not has_sources:
        required.append(ReviewGate.INDEPENDENT_EVIDENCE_REVIEW)

    if proposal.individualized_high_stakes and (
        not has_sources
        or proposal.evidence_status is not EvidenceStatus.FACT
        or not proposal.independent_evidence_review_complete
    ):
        required.append(ReviewGate.INDEPENDENT_EVIDENCE_REVIEW)

    human_review_required = (
        proposal.risk_level >= RiskLevel.HIGH
        or proposal.high_impact
        or not proposal.reversible
        or proposal.individualized_high_stakes
    )
    if human_review_required and not proposal.human_review_complete:
        required.append(ReviewGate.HUMAN_REVIEW)

    return ReviewResult(tuple(dict.fromkeys(required)))
