from __future__ import annotations

import copy
import json
import math
from pathlib import Path

import pytest

from lumini_compiler import compile_file, run_ir
from matrixgame_science.run_manifest import (
    ADAPTER_ID,
    MATRIXGAME_RUN_MANIFEST_VERSION,
    PROTOCOL_ID,
    RunManifestAdapterError,
    adapt_lumini_run_manifest,
)

EXAMPLE = Path(__file__).parents[1] / "examples" / "lumini" / "earth_surface_gravity.lumini"


@pytest.fixture
def source_manifest() -> dict:
    return run_ir(compile_file(EXAMPLE))


def test_lumini_run_is_adapted_to_engine_neutral_contract(source_manifest: dict) -> None:
    adapted = adapt_lumini_run_manifest(source_manifest)

    assert adapted["protocol"] == PROTOCOL_ID
    assert adapted["protocol_version"] == MATRIXGAME_RUN_MANIFEST_VERSION
    assert adapted["run_id"] == source_manifest["run_id"]
    assert adapted["model"] == {
        "id": source_manifest["model_id"],
        "version": source_manifest["model_version"],
    }
    assert adapted["engine"]["id"] == "formula.scalar"
    assert adapted["compiler"] == {"id": "LUMINI", "version": "0.1.0"}
    assert adapted["execution"] == {
        "status": "COMPLETED",
        "determinism": "DETERMINISTIC_NO_RANDOMNESS_USED",
        "random_seed": None,
    }
    assert adapted["results"]["outputs"]["surface_gravity"] == {
        "value_si": pytest.approx(9.82, rel=0.01),
        "dimension": [0, 1, -2, 0, 0, 0, 0],
        "kind": "formula",
    }
    assert adapted["validation"]["scientific_validation"] == "NOT_PERFORMED"
    assert adapted["adaptation"]["adapter_id"] == ADAPTER_ID


def test_adapter_does_not_mutate_source_manifest(source_manifest: dict) -> None:
    original = copy.deepcopy(source_manifest)
    adapt_lumini_run_manifest(source_manifest)
    assert source_manifest == original


def test_unsupported_source_version_is_rejected(source_manifest: dict) -> None:
    source_manifest["run_manifest_version"] = "0.2.0"
    with pytest.raises(RunManifestAdapterError, match="unsupported LUMINI Run Manifest version"):
        adapt_lumini_run_manifest(source_manifest)


def test_invalid_sha256_is_rejected(source_manifest: dict) -> None:
    source_manifest["model_ir_sha256"] = "not-a-hash"
    with pytest.raises(RunManifestAdapterError, match="SHA-256"):
        adapt_lumini_run_manifest(source_manifest)


def test_non_finite_output_is_rejected(source_manifest: dict) -> None:
    source_manifest["outputs"]["surface_gravity"]["value_si"] = math.inf
    with pytest.raises(RunManifestAdapterError, match="finite number"):
        adapt_lumini_run_manifest(source_manifest)


def test_malformed_dimension_vector_is_rejected(source_manifest: dict) -> None:
    source_manifest["outputs"]["surface_gravity"]["dimension"] = [0, 1, -2]
    with pytest.raises(RunManifestAdapterError, match="seven integer SI exponents"):
        adapt_lumini_run_manifest(source_manifest)


def test_unknown_validation_state_is_rejected(source_manifest: dict) -> None:
    source_manifest["checks"]["outputs_resolved"] = "MAYBE"
    with pytest.raises(RunManifestAdapterError, match="unsupported state"):
        adapt_lumini_run_manifest(source_manifest)


def test_boolean_is_not_accepted_as_random_seed(source_manifest: dict) -> None:
    source_manifest["random_seed"] = True
    with pytest.raises(RunManifestAdapterError, match="integer or null"):
        adapt_lumini_run_manifest(source_manifest)


def test_non_string_output_kind_is_rejected(source_manifest: dict) -> None:
    source_manifest["outputs"]["surface_gravity"]["kind"] = {"kind": "formula"}
    with pytest.raises(RunManifestAdapterError, match="kind must be one of"):
        adapt_lumini_run_manifest(source_manifest)


def test_missing_metadata_is_not_fabricated(source_manifest: dict) -> None:
    adapted = adapt_lumini_run_manifest(source_manifest)
    assert "started_at" not in adapted["execution"]
    assert "finished_at" not in adapted["execution"]
    assert "source_commit" not in adapted["provenance"]
    assert "inputs" not in adapted


def test_portable_json_schema_is_versioned_and_explicit() -> None:
    schema_path = Path(__file__).parents[1] / "matrixgame-protocol" / "run-manifest.schema.json"
    schema = json.loads(schema_path.read_text(encoding="utf-8"))

    assert schema["properties"]["protocol"]["const"] == PROTOCOL_ID
    assert schema["properties"]["protocol_version"]["const"] == MATRIXGAME_RUN_MANIFEST_VERSION
    assert set(schema["required"]) >= {
        "protocol", "protocol_version", "run_id", "model", "engine",
        "compiler", "execution", "provenance", "results", "validation",
        "limitations", "adaptation",
    }

    source_schema_path = Path(__file__).parents[1] / "matrixgame-protocol" / "lumini-run-manifest.schema.json"
    source_schema = json.loads(source_schema_path.read_text(encoding="utf-8"))
    assert source_schema["properties"]["run_manifest_version"]["const"] == "0.1.0"
    assert "model_ir_sha256" in source_schema["required"]
    assert "source_sha256" in source_schema["required"]
