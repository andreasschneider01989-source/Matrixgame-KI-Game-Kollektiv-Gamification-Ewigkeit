import unittest
from escalation_router import (
    CaseSignal, Domain, EscalationRouter, Outcome, Tier, RouteStatus,
    ReviewBundle, ReviewFinding, TribunalSimulation,
)


class EscalationRouterTests(unittest.TestCase):
    def setUp(self):
        self.case = CaseSignal("case-1", Domain.GENERAL, 2, 2, 2)

    def test_normal_flow(self):
        self.assertEqual(EscalationRouter.initial_route(self.case).target_tier, Tier.PERSONAL_AGENT)
        self.assertEqual(EscalationRouter.next_route(self.case, Tier.PERSONAL_AGENT, Outcome.UNRESOLVED).target_tier, Tier.FRONTLINE)
        self.assertEqual(EscalationRouter.next_route(self.case, Tier.FRONTLINE, Outcome.UNRESOLVED).target_tier, Tier.SPECIALIST)

    def test_hard_gates(self):
        rights = CaseSignal("rights", Domain.EDUCATION, 4, 3, 3, rights_impact=True)
        safety = CaseSignal("safety", Domain.SAFETY, 5, 3, 2, safety_critical=True)
        conflict = CaseSignal("conflict", Domain.GENERAL, 2, 2, 2, conflict_of_interest=True)
        self.assertEqual(EscalationRouter.initial_route(rights).target_tier, Tier.SPECIALIST)
        self.assertEqual(EscalationRouter.initial_route(safety).target_tier, Tier.SPECIALIST)
        self.assertEqual(EscalationRouter.initial_route(conflict).target_tier, Tier.INDEPENDENT_REVIEW)

    def test_appeal_and_close(self):
        appeal = EscalationRouter.next_route(self.case, Tier.FRONTLINE, Outcome.APPEAL_REQUESTED)
        closed = EscalationRouter.next_route(self.case, Tier.FRONTLINE, Outcome.RESOLVED)
        self.assertEqual(appeal.target_tier, Tier.INDEPENDENT_REVIEW)
        self.assertEqual(closed.status, RouteStatus.CLOSED)

    def test_external_boundary(self):
        self.assertEqual(
            EscalationRouter.next_route(self.case, Tier.EXTERNAL_REVIEW, Outcome.UNRESOLVED).status,
            RouteStatus.NO_FURTHER_INTERNAL_REVIEW,
        )

    def test_out_of_range_rejected(self):
        with self.assertRaises(ValueError):
            CaseSignal("bad", Domain.GENERAL, 6, 2, 2)


class TribunalSimulationTests(unittest.TestCase):
    def test_conflict_requires_recusal(self):
        b = ReviewBundle("c", "claimant view", "respondent view", ("evidence://1",), True, True, True, True)
        self.assertEqual(TribunalSimulation.review(b).finding, ReviewFinding.RECUSAL_REQUIRED)

    def test_incomplete_record_is_not_decided(self):
        b = ReviewBundle("c", "claimant view", "respondent view", (), True, False, False, False)
        result = TribunalSimulation.review(b)
        self.assertEqual(result.finding, ReviewFinding.INSUFFICIENT_RECORD)
        self.assertGreater(len(result.missing_process_steps), 0)

    def test_complete_record_is_not_a_simulated_win(self):
        b = ReviewBundle("c", "claimant view", "respondent view", ("evidence://1",), True, True, False, True)
        self.assertEqual(TribunalSimulation.review(b).finding, ReviewFinding.REMANDED)


if __name__ == "__main__":
    unittest.main()
