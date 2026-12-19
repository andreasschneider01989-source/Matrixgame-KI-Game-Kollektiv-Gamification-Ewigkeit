import json
from pathlib import Path

import pytest

from matrixgame_science.iop import (
    DecisionCandidate,
    DecisionObjective,
    InputSignal,
    Measurement,
    evaluate_pareto_set,
    regression_metrics,
    validate_input_vector,
)


def signal(**overrides):
    values = {
        "signal_id": "weather-darmstadt-001",
        "modality": "gridded_environment",
        "evidence_class": "gridded_reanalysis",
        "source_id": "openmeteo_era5_v1",
        "observed_at": "2025-04-01",
        "ingested_at": "2026-12-19T06:00:00Z",
        "data_classification": "public",
        "sharing_scope": "public_authorized",
        "quality_status": "schema_validated",
        "measurements": (
            Measurement("precipitation", 2.4, "mm"),
            Measurement("temperature_mean", 12.1, "°C"),
        ),
        "licence_id": "CC-BY-4.0",
        "rights_ref": "https://open-meteo.com/en/license",
    }
    values.update(overrides)
    return InputSignal(**values)


def test_input_vector_preserves_validated_signal_ids():
    assert validate_input_vector((signal(),)) == ("weather-darmstadt-001",)


def test_duplicate_signal_ids_are_rejected():
    with pytest.raises(ValueError, match="IDs must be unique"):
        validate_input_vector((signal(), signal()))


def test_missing_value_requires_explicit_reason():
    with pytest.raises(ValueError, match="missing_reason"):
        Measurement("rainfall", None, "mm").validate()


def test_numeric_value_requires_finite_number():
    with pytest.raises(ValueError, match="finite"):
        Measurement("rainfall", float("nan"), "mm").validate()


def test_user_feedback_is_not_mislabeled_as_sensor_data():
    feedback = signal(
        modality="user_feedback",
        evidence_class="gridded_reanalysis",
        data_classification="personal",
        sharing_scope="private",
        licence_id=None,
        rights_ref=None,
    )
    with pytest.raises(ValueError, match="evidence_class"):
        feedback.validate()


def test_personal_feedback_requires_consent_and_privacy_review_to_share():
    feedback = signal(
        modality="user_feedback",
        evidence_class="user_feedback",
        data_classification="personal",
        sharing_scope="public_authorized",
        consent_ref="consent:example",
        privacy_review_ref="review:example",
    )
    feedback.validate()
    blocked = signal(
        modality="user_feedback",
        evidence_class="user_feedback",
        data_classification="personal",
        sharing_scope="public_authorized",
        consent_ref=None,
        privacy_review_ref=None,
    )
    with pytest.raises(ValueError, match="explicit consent"):
        blocked.validate()


def test_human_raw_text_is_not_accepted_in_shared_vector():
    feedback = signal(
        modality="user_feedback",
        evidence_class="user_feedback",
        data_classification="personal",
        sharing_scope="private",
        licence_id=None,
        rights_ref=None,
        raw_content_stored=True,
    )
    with pytest.raises(ValueError, match="Raw human text"):
        feedback.validate()


def test_pareto_set_handles_mixed_objective_directions_and_infeasible_options():
    objectives = (
        DecisionObjective("habitat_benefit", "maximize"),
        DecisionObjective("water_use", "minimize"),
    )
    candidates = (
        DecisionCandidate("balanced", {"habitat_benefit": 7, "water_use": 5}),
        DecisionCandidate("high_benefit", {"habitat_benefit": 9, "water_use": 8}),
        DecisionCandidate("dominated", {"habitat_benefit": 6, "water_use": 7}),
        DecisionCandidate(
            "constraint_failure",
            {"habitat_benefit": 10, "water_use": 2},
            ("water_limit_exceeded",),
        ),
    )
    review = evaluate_pareto_set(candidates, objectives)
    assert review.frontier_ids == ("balanced", "high_benefit")
    assert review.dominated_ids == ("dominated",)
    assert review.infeasible_ids == ("constraint_failure",)
    assert review.selected_candidate_id is None
    assert review.status == "PARETO_SET_REQUIRES_HUMAN_REVIEW"


def test_pareto_evaluation_rejects_non_finite_scores():
    candidates = (DecisionCandidate("bad", {"benefit": float("inf")}),)
    with pytest.raises(ValueError, match="finite"):
        evaluate_pareto_set(candidates, (DecisionObjective("benefit", "maximize"),))


def test_regression_metrics_are_explicit_and_reproducible():
    metrics = regression_metrics((10, 12, 14), (11, 11, 16))
    assert metrics.count == 3
    assert metrics.bias == pytest.approx(2 / 3)
    assert metrics.mean_absolute_error == pytest.approx(4 / 3)
    assert metrics.root_mean_squared_error == pytest.approx((6 / 3) ** 0.5)


def test_regression_metrics_reject_unmatched_data():
    with pytest.raises(ValueError, match="equal length"):
        regression_metrics((1, 2), (1,))


def test_regression_metrics_reject_nan():
    with pytest.raises(ValueError, match="finite"):
        regression_metrics((1,), (float("nan"),))



def test_committed_example_keeps_evidence_classes_separate_and_defers_calibration():
    root = Path(__file__).resolve().parents[1]
    path = root / "examples" / "iop" / "era5_and_farm_patch_review_run_v01.json"
    run = json.loads(path.read_text(encoding="utf-8"))
    raw_signals = run["input_vector"]["signals"]
    assert {item["evidence_class"] for item in raw_signals} == {
        "gridded_reanalysis",
        "simulation_output",
        "satellite_observation",
    }
    assert run["decision_review"]["status"] == "DEFERRED_INSUFFICIENT_EVIDENCE"
    assert run["decision_review"]["selected_candidate_id"] is None
    assert any(step["status"] == "BLOCKED" for step in run["operation_trace"])
    assert run["output"]["status"] == "REVIEW_REQUIRED"


def test_committed_iop_schema_is_valid_json_and_versioned():
    root = Path(__file__).resolve().parents[1]
    path = root / "matrixgame-protocol" / "iop-run.schema.json"
    schema = json.loads(path.read_text(encoding="utf-8"))
    assert schema["$schema"].endswith("2020-12/schema")
    assert schema["properties"]["schema_version"]["const"] == "0.1.0"
    assert schema["$defs"]["inputSignal"]["properties"]["raw_content_stored"]["const"] is False
