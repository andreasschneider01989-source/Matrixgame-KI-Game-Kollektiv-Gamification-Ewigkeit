"""Demonstrate the non-executing Matrixgame review gate."""
from matrixgame_science.language import EvidenceStatus
from matrixgame_science.safety import ActionProposal, ActionScope, review_action


proposal = ActionProposal(
    scope=ActionScope.EXTERNAL_ACTION,
    evidence_status=EvidenceStatus.HYPOTHESIS,
    explicit_user_consent=False,
    individualized_high_stakes=True,
    high_impact=True,
    reversible=False,
)
result = review_action(proposal)

print("Required review gates:")
for gate in result.requirements:
    print(f"- {gate.value}")
print("Ready for human decision:", result.ready_for_human_decision)
print("Execution authorized:", result.execution_authorized)
