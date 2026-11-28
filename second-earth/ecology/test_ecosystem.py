import unittest

from ecology.agent_gate import EcosystemProposal, apply_reviewed_proposal
from ecology.water_cycle import (
    BALANCE_TOLERANCE_M3,
    EcosystemState,
    StepForcing,
    WaterCycleParameters,
    run_reference_experiment,
    step_ecosystem,
)


def parameters():
    return WaterCycleParameters(
        soil_capacity_m3=0.010,
        surface_capacity_m3=0.003,
        field_capacity_m3=0.008,
        infiltration_capacity_m3_per_step=0.002,
        drainage_capacity_m3_per_step=0.0005,
        evapotranspiration_capacity_m3_per_step=0.0003,
        max_growth_kg_per_step=0.020,
    )


class Quest009EcosystemTests(unittest.TestCase):
    def test_reference_experiment_is_deterministic(self):
        self.assertEqual(run_reference_experiment(), run_reference_experiment())

    def test_every_reference_step_closes_budget_and_keeps_stores_nonnegative(self):
        experiment = run_reference_experiment()
        for record in experiment["steps"]:
            budget = record["budget"]
            state = record["state"]
            self.assertLessEqual(
                abs(budget["balance_residual_m3"]), BALANCE_TOLERANCE_M3
            )
            self.assertGreaterEqual(state["soil_water_m3"], 0.0)
            self.assertGreaterEqual(state["surface_water_m3"], 0.0)
            self.assertGreaterEqual(state["biomass_kg"], 0.0)

    def test_water_budget_closes_with_internal_infiltration_transfer(self):
        state = EcosystemState(0.004, 0.001, 0.1)
        next_state, budget = step_ecosystem(
            state, StepForcing(0.004, 0.8), parameters()
        )
        self.assertLessEqual(abs(budget.balance_residual_m3), BALANCE_TOLERANCE_M3)
        self.assertAlmostEqual(
            budget.initial_storage_m3 + budget.rainfall_in_m3,
            budget.final_storage_m3 + budget.runoff_out_m3
            + budget.drainage_out_m3 + budget.evapotranspiration_out_m3,
            places=12,
        )
        self.assertGreaterEqual(next_state.soil_water_m3, 0.0)
        self.assertGreaterEqual(next_state.surface_water_m3, 0.0)

    def test_dry_limiting_condition_has_zero_growth(self):
        state = EcosystemState(0.0, 0.0, 0.1)
        next_state, budget = step_ecosystem(
            state, StepForcing(0.0, 1.0), parameters()
        )
        self.assertEqual(budget.plant_growth_kg, 0.0)
        self.assertEqual(next_state.biomass_kg, state.biomass_kg)

    def test_wet_condition_with_light_has_positive_growth(self):
        state = EcosystemState(0.006, 0.0, 0.1)
        next_state, budget = step_ecosystem(
            state, StepForcing(0.0, 1.0), parameters()
        )
        self.assertGreater(budget.plant_growth_kg, 0.0)
        self.assertGreater(next_state.biomass_kg, state.biomass_kg)

    def test_rejected_agent_proposal_cannot_change_committed_state(self):
        current = EcosystemState(0.004, 0.001, 0.1)
        proposal = EcosystemProposal(
            "proposal-001", EcosystemState(0.009, 0.0, 0.9), "agent-a"
        )
        result = apply_reviewed_proposal(
            current, proposal, parameters(), approved=False
        )
        self.assertIs(result, current)
        self.assertEqual(result, EcosystemState(0.004, 0.001, 0.1))

    def test_approved_agent_proposal_returns_validated_candidate(self):
        current = EcosystemState(0.004, 0.001, 0.1)
        candidate = EcosystemState(0.006, 0.0, 0.2)
        proposal = EcosystemProposal("proposal-002", candidate, "agent-b")
        result = apply_reviewed_proposal(
            current, proposal, parameters(), approved=True
        )
        self.assertIs(result, candidate)
        self.assertEqual(current, EcosystemState(0.004, 0.001, 0.1))

    def test_invalid_water_capacity_and_forcing_are_rejected(self):
        with self.assertRaises(ValueError):
            WaterCycleParameters(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        with self.assertRaises(ValueError):
            StepForcing(0.0, 1.1)
        with self.assertRaises(ValueError):
            EcosystemState(-0.1, 0.0, 0.0)


if __name__ == "__main__":
    unittest.main()
