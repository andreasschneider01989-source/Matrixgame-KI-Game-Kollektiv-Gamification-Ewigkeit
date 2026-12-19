"""Evidence-aware Input–Operation–Output primitives for Matrixgame.

The module provides contracts and transparent evaluation helpers. It does not
automatically choose consequential actions, merge evidence classes, or promote
an operation version. Human reports remain perspective/experience signals.
"""
from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime
import math
from typing import Mapping, Sequence

from matrixgame_science.collective import pareto_frontier


EVIDENCE_CLASSES = frozenset(
    {
        "station_observation",
        "satellite_observation",
        "gridded_reanalysis",
        "measured_soil_sample",
        "sensor_observation",
        "human_report",
        "user_feedback",
        "simulation_output",
        "model_estimate",
        "hypothesis",
        "assumption",
    }
)
INPUT_MODALITIES = frozenset(
    {
        "weather_station",
        "satellite",
        "gridded_environment",
        "soil_sample",
        "field_sensor",
        "human_report",
        "user_feedback",
        "knowledge_record",
        "simulation",
        "other",
    }
)
DATA_CLASSIFICATIONS = frozenset(
    {"public", "project_internal", "personal", "sensitive"}
)
SHARING_SCOPES = frozenset(
    {"private", "project_internal", "public_authorized"}
)
QUALITY_STATES = frozenset(
    {
        "unchecked",
        "schema_validated",
        "source_quality_controlled",
        "corroborated",
        "reproduced",
        "retracted",
        "failed",
    }
)
HUMAN_MODALITIES = frozenset({"human_report", "user_feedback"})


def _require_text(value: str, name: str) -> None:
    if not isinstance(value, str) or not value.strip():
        raise ValueError(f"{name} must be a non-empty string.")


def _parse_iso(value: str, name: str, require_timezone: bool = False) -> None:
    _require_text(value, name)
    try:
        if "T" in value or " " in value:
            parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
            if require_timezone and parsed.utcoffset() is None:
                raise ValueError(f"{name} must include a timezone.")
        else:
            if require_timezone:
                raise ValueError(f"{name} must be a timezone-aware date-time.")
            date.fromisoformat(value)
    except ValueError as exc:
        raise ValueError(f"{name} must be a valid ISO-8601 value: {exc}") from exc


@dataclass(frozen=True)
class Measurement:
    """One typed measurement or qualitative value with an explicit unit."""

    variable: str
    value: float | int | str | bool | None
    unit: str
    uncertainty: float | None = None
    missing_reason: str | None = None

    def validate(self) -> None:
        _require_text(self.variable, "measurement.variable")
        _require_text(self.unit, "measurement.unit")
        if self.value is None:
            if not self.missing_reason:
                raise ValueError(
                    f"{self.variable}: a missing value needs missing_reason."
                )
        else:
            if self.missing_reason is not None:
                raise ValueError(
                    f"{self.variable}: missing_reason is only valid for null values."
                )
            if isinstance(self.value, bool):
                if self.unit != "boolean":
                    raise ValueError(
                        f"{self.variable}: boolean values must use unit='boolean'."
                    )
            elif isinstance(self.value, (int, float)):
                if not math.isfinite(float(self.value)):
                    raise ValueError(f"{self.variable}: numeric value must be finite.")
            elif not isinstance(self.value, str):
                raise ValueError(
                    f"{self.variable}: value must be numeric, text, boolean or null."
                )
        if self.uncertainty is not None:
            if isinstance(self.value, (str, bool)) or self.value is None:
                raise ValueError(
                    f"{self.variable}: numeric uncertainty needs a numeric value."
                )
            if not math.isfinite(float(self.uncertainty)):
                raise ValueError(f"{self.variable}: uncertainty must be finite.")
            if self.uncertainty < 0:
                raise ValueError(f"{self.variable}: uncertainty must be non-negative.")


@dataclass(frozen=True)
class InputSignal:
    """A source-specific perception signal; modality and evidence class stay separate."""

    signal_id: str
    modality: str
    evidence_class: str
    source_id: str
    observed_at: str
    ingested_at: str
    data_classification: str
    sharing_scope: str
    quality_status: str
    measurements: tuple[Measurement, ...]
    spatial_scope: str | None = None
    licence_id: str | None = None
    rights_ref: str | None = None
    consent_ref: str | None = None
    privacy_review_ref: str | None = None
    raw_content_stored: bool = False

    def validate(self) -> None:
        for field_name in ("signal_id", "source_id"):
            _require_text(getattr(self, field_name), f"signal.{field_name}")
        if self.modality not in INPUT_MODALITIES:
            raise ValueError(f"Unknown input modality: {self.modality}")
        if self.evidence_class not in EVIDENCE_CLASSES:
            raise ValueError(f"Unknown evidence class: {self.evidence_class}")
        if self.data_classification not in DATA_CLASSIFICATIONS:
            raise ValueError(
                f"Unknown data classification: {self.data_classification}"
            )
        if self.sharing_scope not in SHARING_SCOPES:
            raise ValueError(f"Unknown sharing scope: {self.sharing_scope}")
        if self.quality_status not in QUALITY_STATES:
            raise ValueError(f"Unknown quality status: {self.quality_status}")

        _parse_iso(self.observed_at, "signal.observed_at")
        _parse_iso(self.ingested_at, "signal.ingested_at", require_timezone=True)

        if not self.measurements:
            raise ValueError("An input signal needs at least one measurement.")
        names = [measurement.variable for measurement in self.measurements]
        if len(set(names)) != len(names):
            raise ValueError("Measurement variable names must be unique per signal.")
        for measurement in self.measurements:
            measurement.validate()

        if self.raw_content_stored:
            raise ValueError(
                "Raw payloads are not stored in the shared IOO vector; retain a source reference."
            )

        if self.modality in HUMAN_MODALITIES:
            expected_class = (
                "human_report" if self.modality == "human_report" else "user_feedback"
            )
            if self.evidence_class != expected_class:
                raise ValueError(
                    "Human reports and user feedback must retain their own "
                    "evidence_class; they are not sensor observations."
                )
            if self.raw_content_stored:
                raise ValueError(
                    "Raw human text is not stored in the shared IOO input vector."
                )

        if self.data_classification in {"personal", "sensitive"}:
            if self.sharing_scope != "private":
                if not self.consent_ref or not self.privacy_review_ref:
                    raise ValueError(
                        "Sharing personal/sensitive input requires explicit consent "
                        "and a privacy review reference."
                    )
            if self.sharing_scope == "public_authorized" and self.raw_content_stored:
                raise ValueError("Raw personal content cannot enter a public IOO run.")

        if self.sharing_scope == "public_authorized":
            if not self.licence_id or not self.rights_ref:
                raise ValueError(
                    "Public sharing requires a licence identifier and rights reference."
                )


def validate_input_vector(signals: Sequence[InputSignal]) -> tuple[str, ...]:
    """Validate a vector while preserving each signal's separate provenance."""
    ids: list[str] = []
    for signal in signals:
        signal.validate()
        ids.append(signal.signal_id)
    if len(set(ids)) != len(ids):
        raise ValueError("Input signal IDs must be unique within one vector.")
    return tuple(ids)


@dataclass(frozen=True)
class DecisionObjective:
    name: str
    direction: str

    def validate(self) -> None:
        _require_text(self.name, "objective.name")
        if self.direction not in {"maximize", "minimize"}:
            raise ValueError(
                "Objective direction must be 'maximize' or 'minimize'."
            )


@dataclass(frozen=True)
class DecisionCandidate:
    candidate_id: str
    objective_values: Mapping[str, float]
    constraint_violations: tuple[str, ...] = ()


@dataclass(frozen=True)
class DecisionReview:
    frontier_ids: tuple[str, ...]
    dominated_ids: tuple[str, ...]
    infeasible_ids: tuple[str, ...]
    status: str
    selected_candidate_id: None = None


def evaluate_pareto_set(
    candidates: Sequence[DecisionCandidate],
    objectives: Sequence[DecisionObjective],
) -> DecisionReview:
    """Return a reviewable Pareto set; never choose one candidate automatically."""
    if not objectives:
        raise ValueError("At least one decision objective is required.")
    for objective in objectives:
        objective.validate()
    objective_names = tuple(objective.name for objective in objectives)
    if len(set(objective_names)) != len(objective_names):
        raise ValueError("Decision objective names must be unique.")

    candidate_ids = [candidate.candidate_id for candidate in candidates]
    if any(not candidate_id.strip() for candidate_id in candidate_ids):
        raise ValueError("Candidate IDs must be non-empty.")
    if len(set(candidate_ids)) != len(candidate_ids):
        raise ValueError("Candidate IDs must be unique.")

    feasible: list[DecisionCandidate] = []
    infeasible: list[str] = []
    for candidate in candidates:
        if set(candidate.objective_values) != set(objective_names):
            raise ValueError(
                f"{candidate.candidate_id}: objective values must match "
                "the declared objective names exactly."
            )
        if candidate.constraint_violations:
            infeasible.append(candidate.candidate_id)
            continue
        for name in objective_names:
            value = candidate.objective_values[name]
            if isinstance(value, bool) or not math.isfinite(float(value)):
                raise ValueError(
                    f"{candidate.candidate_id}.{name} must be a finite number."
                )
        feasible.append(candidate)

    if not feasible:
        return DecisionReview(
            frontier_ids=(),
            dominated_ids=(),
            infeasible_ids=tuple(infeasible),
            status="NO_FEASIBLE_CANDIDATE",
        )

    direction_by_name = {objective.name: objective.direction for objective in objectives}
    matrix = [
        tuple(
            float(candidate.objective_values[name])
            * (1.0 if direction_by_name[name] == "maximize" else -1.0)
            for name in objective_names
        )
        for candidate in feasible
    ]
    frontier_indices = pareto_frontier(matrix)
    frontier = tuple(feasible[index].candidate_id for index in frontier_indices)
    frontier_set = set(frontier)
    dominated = tuple(
        candidate.candidate_id
        for candidate in feasible
        if candidate.candidate_id not in frontier_set
    )
    status = (
        "SINGLE_CANDIDATE_REQUIRES_HUMAN_CONFIRMATION"
        if len(frontier) == 1
        else "PARETO_SET_REQUIRES_HUMAN_REVIEW"
    )
    return DecisionReview(
        frontier_ids=frontier,
        dominated_ids=dominated,
        infeasible_ids=tuple(infeasible),
        status=status,
    )


@dataclass(frozen=True)
class RegressionMetrics:
    count: int
    bias: float
    mean_absolute_error: float
    root_mean_squared_error: float


def regression_metrics(
    observed: Sequence[float],
    predicted: Sequence[float],
) -> RegressionMetrics:
    """Compare matched numeric outcomes; bias is predicted minus observed."""
    if len(observed) != len(predicted):
        raise ValueError("Observed and predicted sequences must have equal length.")
    if not observed:
        raise ValueError("At least one matched pair is required.")
    errors: list[float] = []
    for actual, estimate in zip(observed, predicted):
        if isinstance(actual, bool) or isinstance(estimate, bool):
            raise ValueError("Observed and predicted values must be numeric.")
        actual_value = float(actual)
        estimate_value = float(estimate)
        if not math.isfinite(actual_value) or not math.isfinite(estimate_value):
            raise ValueError("Observed and predicted values must be finite.")
        errors.append(estimate_value - actual_value)
    count = len(errors)
    bias = sum(errors) / count
    mae = sum(abs(error) for error in errors) / count
    rmse = math.sqrt(sum(error * error for error in errors) / count)
    return RegressionMetrics(
        count=count,
        bias=bias,
        mean_absolute_error=mae,
        root_mean_squared_error=rmse,
    )
