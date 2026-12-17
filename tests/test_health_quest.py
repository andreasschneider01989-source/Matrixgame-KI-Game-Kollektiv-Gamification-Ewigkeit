from dataclasses import fields
from datetime import datetime, timezone
import json
from pathlib import Path

import pytest

from matrixgame_science.health_quest import (
    ConsentRequiredError,
    HealthQuestPlugin,
    PluginManifest,
    QuestSelection,
    UnsupportedCapabilityError,
    QUEST_CATALOG,
)


def test_plugin_starts_opted_out_and_has_no_external_capabilities():
    plugin = HealthQuestPlugin()
    assert not plugin.consent.active
    assert not plugin.external_data_access_enabled
    assert not plugin.clinical_actions_enabled
    assert not plugin.pathogen_optimization_enabled


def test_manifest_is_versioned_and_minimal():
    data = PluginManifest().to_dict()
    assert data["schema_version"] == "matrixgame.health-quest.v1"
    assert set(data["permitted_fields"]) == {
        "quest_id", "selected_at", "completed_at"
    }
    assert data["external_health_data"] is False
    assert data["clinical_actions"] is False


@pytest.mark.parametrize("kwargs", [
    {"plugin_id": "UPPERCASE"},
    {"version": "1.0"},
    {"schema_version": "matrixgame.health-quest.v9"},
    {"permitted_fields": ("quest_id", "symptoms")},
    {"capabilities": ("education", "diagnosis")},
    {"capabilities": ("education", "unreviewed_network_access")},
    {"external_health_data": True},
    {"clinical_actions": True},
    {"pathogen_optimization": True},
])
def test_manifest_rejects_unsafe_or_invalid_configuration(kwargs):
    with pytest.raises((TypeError, ValueError)):
        PluginManifest(**kwargs)


def test_manifest_normalizes_list_inputs_to_immutable_tuples():
    manifest = PluginManifest(
        permitted_fields=["quest_id", "selected_at", "completed_at"],
        capabilities=["education", "pause", "delete"],
    )
    assert isinstance(manifest.permitted_fields, tuple)
    assert isinstance(manifest.capabilities, tuple)


def test_manifest_rejects_non_boolean_safety_flags():
    with pytest.raises(ValueError):
        PluginManifest(external_health_data=None)  # type: ignore[arg-type]


def test_checked_in_example_manifest_matches_python_contract():
    root = Path(__file__).resolve().parents[1]
    manifest_data = json.loads(
        (root / "examples" / "healthspan_plugin_manifest.json").read_text(
            encoding="utf-8"
        )
    )
    schema_data = json.loads(
        (root / "schemas" / "health-quest-plugin.v1.schema.json").read_text(
            encoding="utf-8"
        )
    )
    loaded = PluginManifest(**manifest_data)
    assert loaded.to_dict() == manifest_data
    assert schema_data["properties"]["external_health_data"]["const"] is False
    assert schema_data["properties"]["clinical_actions"]["const"] is False


def test_selection_requires_explicit_consent():
    plugin = HealthQuestPlugin()
    with pytest.raises(ConsentRequiredError):
        plugin.select_quest("movement_consistency")


def test_user_can_select_and_complete_a_quest_with_utc_timestamps():
    plugin = HealthQuestPlugin()
    plugin.grant_consent()
    selected_at = datetime(2026, 12, 6, 10, 0, tzinfo=timezone.utc)
    completed_at = datetime(2026, 12, 6, 10, 5, tzinfo=timezone.utc)

    selected = plugin.select_quest("movement_consistency", now=selected_at)
    completed = plugin.complete_quest("movement_consistency", now=completed_at)

    assert selected.selected_at == "2026-12-06T10:00:00+00:00"
    assert completed.completed_at == "2026-12-06T10:05:00+00:00"


def test_unknown_quest_is_rejected():
    plugin = HealthQuestPlugin()
    plugin.grant_consent()
    with pytest.raises(KeyError):
        plugin.select_quest("invented_medical_protocol")


def test_pause_disables_reminders_and_stops_new_records():
    plugin = HealthQuestPlugin()
    plugin.grant_consent(reminders_enabled=True)
    state = plugin.pause()
    assert state.paused
    assert not state.reminders_enabled
    with pytest.raises(ConsentRequiredError):
        plugin.select_quest("sleep_rhythm")


def test_resume_requires_existing_consent():
    plugin = HealthQuestPlugin()
    with pytest.raises(ConsentRequiredError):
        plugin.resume()
    plugin.grant_consent()
    assert plugin.pause().paused
    assert plugin.resume().active


def test_revoke_stops_reminders_and_new_data():
    plugin = HealthQuestPlugin()
    plugin.grant_consent(reminders_enabled=True)
    plugin.revoke_consent()
    assert not plugin.consent.opted_in
    assert not plugin.consent.reminders_enabled
    with pytest.raises(ConsentRequiredError):
        plugin.select_quest("recovery_pause")


def test_reminders_require_active_consent():
    plugin = HealthQuestPlugin()
    with pytest.raises(ConsentRequiredError):
        plugin.set_reminders(True)
    plugin.grant_consent()
    assert plugin.set_reminders(True).reminders_enabled
    plugin.pause()
    with pytest.raises(ConsentRequiredError):
        plugin.set_reminders(True)


def test_delete_single_and_delete_all():
    plugin = HealthQuestPlugin()
    plugin.grant_consent()
    plugin.select_quest("movement_consistency")
    plugin.select_quest("sleep_rhythm")
    assert plugin.delete_quest("movement_consistency")
    assert not plugin.delete_quest("movement_consistency")
    plugin.delete_all()
    assert plugin.list_selections() == ()
    assert not plugin.consent.opted_in


def test_export_contains_only_allowlisted_fields():
    plugin = HealthQuestPlugin()
    plugin.grant_consent()
    plugin.select_quest(
        "prevention_questions",
        now=datetime(2026, 12, 6, tzinfo=timezone.utc),
    )
    exported = plugin.export_json()
    assert "prevention_questions" in exported
    assert "diagnosis" not in exported
    assert "symptoms" not in exported
    assert "biometrics" not in exported


def test_quest_record_has_no_free_text_or_clinical_fields():
    names = {field.name for field in fields(QuestSelection)}
    assert names == {"quest_id", "selected_at", "completed_at"}


def test_naive_timestamp_is_rejected():
    plugin = HealthQuestPlugin()
    plugin.grant_consent()
    with pytest.raises(ValueError):
        plugin.select_quest("sleep_rhythm", now=datetime(2026, 12, 6))


@pytest.mark.parametrize("method,args", [
    ("request_external_health_data", ()),
    ("request_clinical_action", ("diagnose",)),
    ("request_pathogen_optimization", ()),
])
def test_prohibited_capabilities_are_blocked(method, args):
    plugin = HealthQuestPlugin()
    with pytest.raises(UnsupportedCapabilityError):
        getattr(plugin, method)(*args)


def test_catalog_is_educational_and_evidence_labelled():
    assert set(QUEST_CATALOG) >= {
        "movement_consistency", "sleep_rhythm", "recovery_pause",
        "prevention_questions", "source_literacy",
    }
    assert all(
        item.evidence_status.value in {"FACT", "MODEL"}
        for item in QUEST_CATALOG.values()
    )
