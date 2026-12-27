"""Matrixgame tiered escalation and simulated review utilities.

Pure local reference model. No network, account access, messaging, legal advice,
or binding decisions. The Java EscalationRouter is the primary Matrix Core port.
"""
from __future__ import annotations
from dataclasses import dataclass
from enum import Enum
from typing import Tuple


class Domain(str, Enum):
    GENERAL = "GENERAL"
    TECHNICAL = "TECHNICAL"
    PLATFORM_ACCOUNT = "PLATFORM_ACCOUNT"
    EDUCATION = "EDUCATION"
    EMPLOYMENT = "EMPLOYMENT"
    CONSUMER = "CONSUMER"
    LEGAL = "LEGAL"
    HEALTH = "HEALTH"
    SAFETY = "SAFETY"
    RESEARCH = "RESEARCH"


class Tier(str, Enum):
    PERSONAL_AGENT = "PERSONAL_AGENT"
    FRONTLINE = "FRONTLINE"
    SPECIALIST = "SPECIALIST"
    TEAM_LEAD = "TEAM_LEAD"
    EXECUTIVE_REVIEW = "EXECUTIVE_REVIEW"
    INDEPENDENT_REVIEW = "INDEPENDENT_REVIEW"
    EXTERNAL_REVIEW = "EXTERNAL_REVIEW"


class Outcome(str, Enum):
    UNRESOLVED = "UNRESOLVED"
    PARTIALLY_RESOLVED = "PARTIALLY_RESOLVED"
    RESOLVED = "RESOLVED"
    APPEAL_REQUESTED = "APPEAL_REQUESTED"
    CONFLICT_OF_INTEREST = "CONFLICT_OF_INTEREST"


class RouteStatus(str, Enum):
    ROUTE = "ROUTE"
    CLOSED = "CLOSED"
    NO_FURTHER_INTERNAL_REVIEW = "NO_FURTHER_INTERNAL_REVIEW"


@dataclass(frozen=True)
class CaseSignal:
    case_id: str
    domain: Domain
    impact_level: int = 1
    complexity_level: int = 1
    uncertainty_level: int = 1
    safety_critical: bool = False
    rights_impact: bool = False
    conflict_of_interest: bool = False
    evidence_references: Tuple[str, ...] = ()

    def __post_init__(self) -> None:
        if not self.case_id.strip():
            raise ValueError("case_id must not be blank")
        for field in ("impact_level", "complexity_level", "uncertainty_level"):
            if not 1 <= getattr(self, field) <= 5:
                raise ValueError(f"{field} must be in [1,5]")


@dataclass(frozen=True)
class RoutingDecision:
    case_id: str
    target_tier: Tier
    status: RouteStatus
    reasons: Tuple[str, ...]
    human_decision_required: bool
    independent_review_available: bool
    explanation: str


class EscalationRouter:
    ORDER = (
        Tier.PERSONAL_AGENT, Tier.FRONTLINE, Tier.SPECIALIST, Tier.TEAM_LEAD,
        Tier.EXECUTIVE_REVIEW, Tier.INDEPENDENT_REVIEW, Tier.EXTERNAL_REVIEW,
    )

    @classmethod
    def initial_route(cls, signal: CaseSignal) -> RoutingDecision:
        if signal.safety_critical:
            return cls._route(signal, Tier.SPECIALIST,
                              "Safety-critical indicator: route directly to qualified human review.",
                              "The agent may organize information; a qualified human specialist must assess the matter.")
        if signal.conflict_of_interest:
            return cls._route(signal, Tier.INDEPENDENT_REVIEW,
                              "Potential conflict of interest: independent review is preferred.",
                              "Do not route through a person whose impartiality may reasonably be questioned.")
        if signal.rights_impact or signal.domain is Domain.LEGAL:
            return cls._route(signal, Tier.SPECIALIST,
                              "Potential legal or fundamental-rights impact: skip generic triage.",
                              "Route to a qualified human specialist; this workflow does not provide legal advice.")
        if signal.impact_level >= 4 and signal.complexity_level >= 4:
            return cls._route(signal, Tier.SPECIALIST,
                              "High impact and high complexity: specialist triage avoids repeated frontline transfers.",
                              "Specialist assessment is recommended; an accountable human retains decision authority.")
        return cls._route(signal, Tier.PERSONAL_AGENT,
                          "No hard-gate indicator: personal agent may summarize and prepare the request.",
                          "The personal agent may summarize and draft; it cannot bind an organization or another party.")

    @classmethod
    def next_route(cls, signal: CaseSignal, current_tier: Tier, outcome: Outcome) -> RoutingDecision:
        if outcome is Outcome.RESOLVED:
            return RoutingDecision(signal.case_id, current_tier, RouteStatus.CLOSED,
                                   ("An authorized reviewer recorded the case as resolved.",),
                                   False, True, "New evidence or a permitted appeal may reopen review.")
        if current_tier is Tier.EXTERNAL_REVIEW:
            return RoutingDecision(signal.case_id, current_tier, RouteStatus.NO_FURTHER_INTERNAL_REVIEW,
                                   ("The configured escalation path has reached its external review boundary.",),
                                   True, False, "The user chooses any available formal route and independently checks real-world deadlines.")
        if outcome in (Outcome.APPEAL_REQUESTED, Outcome.CONFLICT_OF_INTEREST):
            target = (Tier.INDEPENDENT_REVIEW
                      if cls.ORDER.index(current_tier) < cls.ORDER.index(Tier.INDEPENDENT_REVIEW)
                      else Tier.EXTERNAL_REVIEW)
            return cls._route(signal, target,
                              "An independent review or conflict-of-interest route was explicitly requested.",
                              "Show the applicable procedure and deadlines; filing remains the participant's decision.")
        target = cls.ORDER[min(cls.ORDER.index(current_tier) + 1, len(cls.ORDER) - 1)]
        why = ("The prior reviewer recorded only a partial resolution."
               if outcome is Outcome.PARTIALLY_RESOLVED
               else "The prior reviewer recorded the case as unresolved.")
        return cls._route(signal, target, why,
                          "Advance one tier and carry the rationale and evidence references forward.")

    @staticmethod
    def _route(signal: CaseSignal, target: Tier, reason: str, explanation: str) -> RoutingDecision:
        return RoutingDecision(signal.case_id, target, RouteStatus.ROUTE, (reason,),
                               True, target is not Tier.EXTERNAL_REVIEW, explanation)


class ReviewFinding(str, Enum):
    REMANDED = "REMANDED"
    INSUFFICIENT_RECORD = "INSUFFICIENT_RECORD"
    RECUSAL_REQUIRED = "RECUSAL_REQUIRED"


@dataclass(frozen=True)
class ReviewBundle:
    case_id: str
    claimant_position: str
    respondent_position: str
    evidence_references: Tuple[str, ...]
    claimant_heard: bool
    respondent_heard: bool
    reviewer_conflict_declared: bool
    reasons_recorded: bool


@dataclass(frozen=True)
class SimulatedReviewResult:
    finding: ReviewFinding
    missing_process_steps: Tuple[str, ...]
    note: str


class TribunalSimulation:
    """Checks procedural completeness; it never predicts or issues a real judgment."""

    @staticmethod
    def review(bundle: ReviewBundle) -> SimulatedReviewResult:
        if bundle.reviewer_conflict_declared:
            return SimulatedReviewResult(ReviewFinding.RECUSAL_REQUIRED,
                                         ("appoint an independent reviewer",),
                                         "Simulation only: reviewer conflict requires recusal.")
        missing = []
        if not bundle.claimant_position.strip():
            missing.append("record claimant position")
        if not bundle.respondent_position.strip():
            missing.append("record respondent position")
        if not bundle.claimant_heard:
            missing.append("offer claimant an opportunity to respond")
        if not bundle.respondent_heard:
            missing.append("offer respondent an opportunity to respond")
        if not bundle.evidence_references:
            missing.append("identify evidence and provenance")
        if not bundle.reasons_recorded:
            missing.append("record reasons and uncertainty")
        if missing:
            return SimulatedReviewResult(ReviewFinding.INSUFFICIENT_RECORD, tuple(missing),
                                         "The simulation cannot assess merits from an incomplete record.")
        return SimulatedReviewResult(ReviewFinding.REMANDED,
                                     ("independent human merits review",),
                                     "Checklist complete; simulation deliberately does not decide the real dispute.")        if signal.impact_level >= 4 and signal.complexity_level >= 4:
            return cls._route(signal, Tier.SPECIALIST,
                              "High impact and high complexity: specialist triage avoids repeated frontline transfers.",
                              "Specialist assessment is recommended; an accountable human retains decision authority.")
        return cls._route(signal, Tier.PERSONAL_AGENT,
                          "No hard-gate indicator: personal agent may summarize and prepare the request.",
                          "The personal agent may summarize and draft; it cannot bind an organization or another party.")

    @classmethod
    def next_route(cls, signal: CaseSignal, current_tier: Tier, outcome: Outcome) -> RoutingDecision:
        if outcome is Outcome.RESOLVED:
            return RoutingDecision(signal.case_id, current_tier, RouteStatus.CLOSED,
                                   ("An authorized reviewer recorded the case as resolved.",),
                                   False, True, "New evidence or a permitted appeal may reopen review.")
        if current_tier is Tier.EXTERNAL_REVIEW:
            return RoutingDecision(signal.case_id, current_tier, RouteStatus.NO_FURTHER_INTERNAL_REVIEW,
                                   ("The configured escalation path has reached its external review boundary.",),
                                   True, False, "The user chooses any available formal route and independently checks real-world deadlines.")
        if outcome in (Outcome.APPEAL_REQUESTED, Outcome.CONFLICT_OF_INTEREST):
            target = (Tier.INDEPENDENT_REVIEW
                      if cls.ORDER.index(current_tier) < cls.ORDER.index(Tier.INDEPENDENT_REVIEW)
                      else Tier.EXTERNAL_REVIEW)
            return cls._route(signal, target,
                              "An independent review or conflict-of-interest route was explicitly requested.",
                              "Show the applicable procedure and deadlines; filing remains the participant's decision.")
        target = cls.ORDER[min(cls.ORDER.index(current_tier) + 1, len(cls.ORDER) - 1)]
        why = ("The prior reviewer recorded only a partial resolution."
               if outcome is Outcome.PARTIALLY_RESOLVED
               else "The prior reviewer recorded the case as unresolved.")
        return cls._route(signal, target, why,
                          "Advance one tier and carry the rationale and evidence references forward.")

    @staticmethod
    def _route(signal: CaseSignal, target: Tier, reason: str, explanation: str) -> RoutingDecision:
        return RoutingDecision(signal.case_id, target, RouteStatus.ROUTE, (reason,),
                               True, target is not Tier.EXTERNAL_REVIEW, explanation)


class ReviewFinding(str, Enum):
    REMANDED = "REMANDED"
    INSUFFICIENT_RECORD = "INSUFFICIENT_RECORD"
    RECUSAL_REQUIRED = "RECUSAL_REQUIRED"


@dataclass(frozen=True)
class ReviewBundle:
    case_id: str
    claimant_position: str
    respondent_position: str
    evidence_references: Tuple[str, ...]
    claimant_heard: bool
    respondent_heard: bool
    reviewer_conflict_declared: bool
    reasons_recorded: bool


@dataclass(frozen=True)
class SimulatedReviewResult:
    finding: ReviewFinding
    missing_process_steps: Tuple[str, ...]
    note: str


class TribunalSimulation:
    """Checks procedural completeness; it never predicts or issues a real judgment."""

    @staticmethod
    def review(bundle: ReviewBundle) -> SimulatedReviewResult:
        if bundle.reviewer_conflict_declared:
            return SimulatedReviewResult(ReviewFinding.RECUSAL_REQUIRED,
                                         ("appoint an independent reviewer",),
                                         "Simulation only: reviewer conflict requires recusal.")
        missing = []
        if not bundle.claimant_position.strip():
            missing.append("record claimant position")
        if not bundle.respondent_position.strip():
            missing.append("record respondent position")
        if not bundle.claimant_heard:
            missing.append("offer claimant an opportunity to respond")
        if not bundle.respondent_heard:
            missing.append("offer respondent an opportunity to respond")
        if not bundle.evidence_references:
            missing.append("identify evidence and provenance")
        if not bundle.reasons_recorded:
            missing.append("record reasons and uncertainty")
        if missing:
            return SimulatedReviewResult(ReviewFinding.INSUFFICIENT_RECORD, tuple(missing),
                                         "The simulation cannot assess merits from an incomplete record.")
        return SimulatedReviewResult(ReviewFinding.REMANDED,
                                     ("independent human merits review",),
                                     "Checklist complete; simulation deliberately does not decide the real dispute.")
