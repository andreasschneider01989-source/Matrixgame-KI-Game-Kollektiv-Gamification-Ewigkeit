from matrixgame_science.language import EvidenceStatus
from matrixgame_science.safety import ActionProposal, ActionScope, ReviewGate, RiskLevel, review_action


def test_low_risk_information_is_not_auto_executed():
    result = review_action(ActionProposal(scope=ActionScope.INFORMATIONAL, evidence_status=EvidenceStatus.MODEL))
    assert result.requirements == ()
    assert result.ready_for_human_decision
    assert result.execution_authorized is False


def test_external_action_requires_explicit_consent():
    result = review_action(ActionProposal(scope=ActionScope.EXTERNAL_ACTION))
    assert result.requirements == (ReviewGate.EXPLICIT_USER_CONSENT,)


def test_external_sharing_of_personal_data_requires_consent():
    result = review_action(ActionProposal(scope=ActionScope.LOCAL_DRAFT, contains_personal_data=True, external_sharing=True))
    assert result.requirements == (ReviewGate.EXPLICIT_USER_CONSENT,)


def test_high_impact_irreversible_action_requires_human_review():
    result = review_action(ActionProposal(scope=ActionScope.EXTERNAL_ACTION, risk_level=RiskLevel.CRITICAL, explicit_user_consent=True, high_impact=True, reversible=False))
    assert result.requirements == (ReviewGate.HUMAN_REVIEW,)


def test_individualized_high_stakes_hypothesis_needs_evidence_and_human_review():
    result = review_action(ActionProposal(scope=ActionScope.INFORMATIONAL, evidence_status=EvidenceStatus.HYPOTHESIS, individualized_high_stakes=True))
    assert ReviewGate.INDEPENDENT_EVIDENCE_REVIEW in result.requirements
    assert ReviewGate.HUMAN_REVIEW in result.requirements


def test_high_stakes_fact_requires_independent_review_even_with_source():
    result = review_action(ActionProposal(scope=ActionScope.INFORMATIONAL, evidence_status=EvidenceStatus.FACT, sources=("source:clinical-guideline",), individualized_high_stakes=True))
    assert result.requirements == (ReviewGate.INDEPENDENT_EVIDENCE_REVIEW, ReviewGate.HUMAN_REVIEW)


def test_reviewed_high_stakes_proposal_still_does_not_authorize_execution():
    result = review_action(ActionProposal(scope=ActionScope.EXTERNAL_ACTION, risk_level=RiskLevel.HIGH, explicit_user_consent=True, individualized_high_stakes=True, evidence_status=EvidenceStatus.FACT, sources=("source:verified-record",), independent_evidence_review_complete=True, human_review_complete=True))
    assert result.ready_for_human_decision
    assert result.execution_authorized is False


def test_fact_without_source_requires_evidence_review():
    result = review_action(ActionProposal(scope=ActionScope.INFORMATIONAL, evidence_status=EvidenceStatus.FACT))
    assert result.requirements == (ReviewGate.INDEPENDENT_EVIDENCE_REVIEW,)
