"""Consent-first, education-only health quests for Matrixgame.

This module stores only local quest selections. It does not process clinical
records, biometrics, diagnoses, prescriptions, or pathogen-related parameters.
"""
from __future__ import annotations

from dataclasses import asdict, dataclass, replace
from datetime import datetime, timezone
from enum import Enum
import json
import re
from types import MappingProxyType
from typing import Mapping


class EvidenceStatus(str, Enum):
    FACT = "FACT"
    MODEL = "MODEL"
    HYPOTHESIS = "HYPOTHESIS"
    OPEN = "OPEN"
    FICTION = "FICTION"


class QuestCategory(str, Enum):
    MOVEMENT = "MOVEMENT"
    SLEEP = "SLEEP"
    RECOVERY = "RECOVERY"
    PREVENTION = "PREVENTION"
    LEARNING = "LEARNING"


class ConsentRequiredError(PermissionError):
    """Raised when a user-controlled quest action lacks active consent."""


class UnsupportedCapabilityError(RuntimeError):
    """Raised when a requested capability is outside this plugin's scope."""


@dataclass(frozen=True)
class QuestDefinition:
    quest_id: str
    category: QuestCategory
    title: str
    description: str
    evidence_status: EvidenceStatus


QUEST_CATALOG: Mapping[str, QuestDefinition] = MappingProxyType({
    "movement_consistency": QuestDefinition(
        "movement_consistency",
        QuestCategory.MOVEMENT,
        "Regelmäßige Bewegung",
        "Wähle selbst eine passende Bewegungsaktivität und Intensität. "
        "Das Plugin erzeugt keine medizinische Belastungsvorgabe.",
        EvidenceStatus.FACT,
    ),
    "sleep_rhythm": QuestDefinition(
        "sleep_rhythm",
        QuestCategory.SLEEP,
        "Schlafrhythmus",
        "Wähle eine kleine, alltagstaugliche Erholungsroutine. "
        "Es werden keine Schlaf- oder Wearable-Messwerte gespeichert.",
        EvidenceStatus.FACT,
    ),
    "recovery_pause": QuestDefinition(
        "recovery_pause",
        QuestCategory.RECOVERY,
        "Bewusste Erholung",
        "Plane eine freiwillige Pause, die zu deinem Alltag passt.",
        EvidenceStatus.MODEL,
    ),
    "prevention_questions": QuestDefinition(
        "prevention_questions",
        QuestCategory.PREVENTION,
        "Präventionswissen prüfen",
        "Prüfe eine offizielle Informationsquelle und notiere Fragen "
        "für ein mögliches Arztgespräch außerhalb dieses Plugins.",
        EvidenceStatus.FACT,
    ),
    "source_literacy": QuestDefinition(
        "source_literacy",
        QuestCategory.LEARNING,
        "Quellenkompetenz",
        "Prüfe Herausgeber, Veröffentlichungsdatum, Studiendesign und Grenzen "
        "einer Information.",
        EvidenceStatus.MODEL,
    ),
})


_ALLOWED_FIELDS = frozenset({"quest_id", "selected_at", "completed_at"})
_ALLOWED_CAPABILITIES = frozenset({
    "education", "voluntary_quest_selection", "local_export",
    "pause", "revoke", "delete",
})
_BLOCKED_CAPABILITIES = frozenset({
    "external_health_data", "diagnosis", "clinical_risk_prediction",
    "prescribing", "treatment_change", "vaccination_decision",
    "pathogen_optimization", "pathogen_dissemination",
})


@dataclass(frozen=True)
class PluginManifest:
    plugin_id: str = "matrixgame.healthspan.education"
    version: str = "0.1.0"
    schema_version: str = "matrixgame.health-quest.v1"
    permitted_fields: tuple[str, ...] = ("quest_id", "selected_at", "completed_at")
    capabilities: tuple[str, ...] = (
        "education", "voluntary_quest_selection", "local_export",
        "pause", "revoke", "delete",
    )
    external_health_data: bool = False
    clinical_actions: bool = False
    pathogen_optimization: bool = False

    def __post_init__(self) -> None:
        if not isinstance(self.plugin_id, str) or not re.fullmatch(
            r"[a-z0-9]+(?:[._-][a-z0-9]+)*", self.plugin_id
        ):
            raise ValueError("plugin_id must be a lowercase, stable identifier.")
        if not isinstance(self.version, str) or not re.fullmatch(
            r"\d+\.\d+\.\d+", self.version
        ):
            raise ValueError("version must use semantic version form X.Y.Z.")
        if self.schema_version != "matrixgame.health-quest.v1":
            raise ValueError("Unsupported health-quest schema version.")
        if not isinstance(self.permitted_fields, (tuple, list)) or not all(
            isinstance(item, str) for item in self.permitted_fields
        ):
            raise ValueError("permitted_fields must be a sequence of field names.")
        if not isinstance(self.capabilities, (tuple, list)) or not all(
            isinstance(item, str) for item in self.capabilities
        ):
            raise ValueError("capabilities must be a sequence of capability names.")
        permitted_fields = tuple(self.permitted_fields)
        capabilities = tuple(self.capabilities)
        object.__setattr__(self, "permitted_fields", permitted_fields)
        object.__setattr__(self, "capabilities", capabilities)
        if set(permitted_fields) != _ALLOWED_FIELDS:
            raise ValueError("This v1 plugin has a fixed, minimal data allowlist.")
        if len(set(capabilities)) != len(capabilities):
            raise ValueError("capabilities must be unique.")
        if set(capabilities) & _BLOCKED_CAPABILITIES:
            raise ValueError("Manifest requests a prohibited capability.")
        if not set(capabilities).issubset(_ALLOWED_CAPABILITIES):
            raise ValueError("Manifest requests an unknown capability.")
        if (
            self.external_health_data is not False
            or self.clinical_actions is not False
            or self.pathogen_optimization is not False
        ):
            raise ValueError(
                "This educational plugin cannot enable clinical, external-data, "
                "or pathogen capabilities."
            )

    def to_dict(self) -> dict[str, object]:
        return {
            "plugin_id": self.plugin_id,
            "version": self.version,
            "schema_version": self.schema_version,
            "permitted_fields": list(self.permitted_fields),
            "capabilities": list(self.capabilities),
            "external_health_data": self.external_health_data,
            "clinical_actions": self.clinical_actions,
            "pathogen_optimization": self.pathogen_optimization,
        }


@dataclass(frozen=True)
class ConsentState:
    opted_in: bool = False
    paused: bool = False
    reminders_enabled: bool = False

    @property
    def active(self) -> bool:
        return self.opted_in and not self.paused


@dataclass(frozen=True)
class QuestSelection:
    """Minimal local record: no free text, symptoms, measurements, or diagnosis."""
    quest_id: str
    selected_at: str
    completed_at: str | None = None


def _utc_iso(value: datetime | None) -> str:
    moment = value if value is not None else datetime.now(timezone.utc)
    if moment.tzinfo is None or moment.utcoffset() is None:
        raise ValueError("Timestamps must be timezone-aware.")
    return moment.astimezone(timezone.utc).isoformat()


class HealthQuestPlugin:
    """Local, voluntary quest selection with explicit pause/revoke/delete controls."""

    def __init__(self, manifest: PluginManifest | None = None) -> None:
        self.manifest = manifest or PluginManifest()
        self._consent = ConsentState()
        self._selections: dict[str, QuestSelection] = {}

    @property
    def consent(self) -> ConsentState:
        return self._consent

    @property
    def external_data_access_enabled(self) -> bool:
        return False

    @property
    def clinical_actions_enabled(self) -> bool:
        return False

    @property
    def pathogen_optimization_enabled(self) -> bool:
        return False

    def grant_consent(self, *, reminders_enabled: bool = False) -> ConsentState:
        self._consent = ConsentState(
            opted_in=True,
            paused=False,
            reminders_enabled=bool(reminders_enabled),
        )
        return self._consent

    def pause(self) -> ConsentState:
        self._consent = replace(self._consent, paused=True, reminders_enabled=False)
        return self._consent

    def resume(self) -> ConsentState:
        if not self._consent.opted_in:
            raise ConsentRequiredError("Grant consent again before resuming.")
        self._consent = replace(self._consent, paused=False)
        return self._consent

    def revoke_consent(self) -> ConsentState:
        self._consent = ConsentState()
        return self._consent

    def set_reminders(self, enabled: bool) -> ConsentState:
        if enabled and not self._consent.active:
            raise ConsentRequiredError("Active consent is required for reminders.")
        self._consent = replace(self._consent, reminders_enabled=bool(enabled))
        return self._consent

    def select_quest(self, quest_id: str, *, now: datetime | None = None) -> QuestSelection:
        if not self._consent.active:
            raise ConsentRequiredError(
                "Select quests only after explicit, active opt-in."
            )
        if quest_id not in QUEST_CATALOG:
            raise KeyError(f"Unknown quest_id: {quest_id}")
        selection = QuestSelection(quest_id=quest_id, selected_at=_utc_iso(now))
        self._selections[quest_id] = selection
        return selection

    def complete_quest(self, quest_id: str, *, now: datetime | None = None) -> QuestSelection:
        if not self._consent.active:
            raise ConsentRequiredError(
                "Active consent is required to record completion."
            )
        current = self._selections.get(quest_id)
        if current is None:
            raise KeyError(f"Quest was not selected: {quest_id}")
        completed = replace(current, completed_at=_utc_iso(now))
        self._selections[quest_id] = completed
        return completed

    def list_selections(self) -> tuple[QuestSelection, ...]:
        return tuple(self._selections[key] for key in sorted(self._selections))

    def export_json(self) -> str:
        """Return a user-initiated local export. This method sends no data anywhere."""
        payload = {
            "schema_version": self.manifest.schema_version,
            "record_type": "LOCAL_EDUCATIONAL_QUEST_SELECTIONS",
            "selections": [asdict(item) for item in self.list_selections()],
        }
        return json.dumps(payload, ensure_ascii=False, sort_keys=True, indent=2)

    def delete_quest(self, quest_id: str) -> bool:
        return self._selections.pop(quest_id, None) is not None

    def delete_all(self) -> None:
        self._selections.clear()
        self.revoke_consent()

    def request_external_health_data(self) -> None:
        raise UnsupportedCapabilityError(
            "External health data are not supported in v1."
        )

    def request_clinical_action(self, action: str) -> None:
        raise UnsupportedCapabilityError(
            "Diagnosis, prescribing, and treatment actions are not supported."
        )

    def request_pathogen_optimization(self) -> None:
        raise UnsupportedCapabilityError(
            "Pathogen optimization is not supported."
        )
