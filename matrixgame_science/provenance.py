"""Evidence-aware source metadata for Matrixgame science datasets.

This module keeps observations, reanalysis, measured soil samples, modelled
estimates and scenario assumptions distinct. It deliberately does not infer
measurement quality or convert units silently.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass
from enum import Enum
from typing import Tuple


class EvidenceClass(str, Enum):
    STATION_OBSERVATION = "station_observation"
    GRIDDED_REANALYSIS = "gridded_reanalysis"
    MEASURED_SOIL_SAMPLE = "measured_soil_sample"
    MODELLED_SOIL_ESTIMATE = "modelled_soil_estimate"
    SCENARIO_ASSUMPTION = "scenario_assumption"


class SourceStatus(str, Enum):
    SNAPSHOT_COMMITTED = "snapshot_committed"
    CATALOGUE_VERIFIED_PAYLOAD_PENDING = "catalogue_verified_payload_pending"
    ACCESS_REQUIRES_REGISTRATION = "access_requires_registration"
    API_TEMPORARILY_UNAVAILABLE = "api_temporarily_unavailable"
    PORTAL_CANDIDATE = "portal_candidate"


@dataclass(frozen=True)
class DataSource:
    source_id: str
    publisher: str
    dataset: str
    evidence_class: EvidenceClass
    status: SourceStatus
    url: str
    spatial_support: str
    temporal_resolution: str
    variables: Tuple[str, ...]
    period_start: str = ""
    period_end: str = ""
    licence: str = ""
    notes: Tuple[str, ...] = ()

    def __post_init__(self) -> None:
        required = (self.source_id, self.publisher, self.dataset, self.url)
        if any(not value or not value.strip() for value in required):
            raise ValueError("Source identity, publisher, dataset and URL are required.")
        if not self.variables:
            raise ValueError("At least one variable must be declared.")
        if bool(self.period_start) != bool(self.period_end):
            raise ValueError("Period start and end must either both be set or both be empty.")
        if self.period_start and self.period_start > self.period_end:
            raise ValueError("period_start must not be after period_end.")

    def to_dict(self) -> dict:
        """Return JSON-compatible metadata while preserving evidence labels."""
        result = asdict(self)
        result["evidence_class"] = self.evidence_class.value
        result["status"] = self.status.value
        return result
