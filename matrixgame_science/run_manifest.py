"""Adapters for the versioned, engine-neutral Matrixgame Run Manifest protocol.

This module normalizes completed manifests. It does not execute models or infer
metadata that the source runner did not record.
"""
from __future__ import annotations

from collections.abc import Mapping
import math
import re
from typing import Any

MATRIXGAME_RUN_MANIFEST_VERSION = "1.0.0"
LUMINI_RUN_MANIFEST_VERSION = "0.1.0"
ADAPTER_VERSION = "1.0.0"
ADAPTER_ID = "matrixgame.lumini-run-manifest-adapter"
PROTOCOL_ID = "matrixgame.run-manifest"
_SOURCE_FORMAT = "lumini.run-manifest"
_SHA256_RE = re.compile(r"^[a-f0-9]{64}$")
_ALLOWED_CHECK_STATES = {"PASS", "FAIL", "NOT_PERFORMED", "REVIEW_REQUIRED", "SKIPPED"}
_ALLOWED_OUTPUT_KINDS = {"parameter", "constant", "formula"}


class RunManifestAdapterError(ValueError):
    """Raised when a source manifest cannot be safely normalized."""


def _mapping(value: Any, path: str) -> Mapping[str, Any]:
    if not isinstance(value, Mapping):
        raise RunManifestAdapterError(f"{path} must be an object")
    return value


def _required_string(data: Mapping[str, Any], key: str, path: str) -> str:
    value = data.get(key)
    if not isinstance(value, str) or not value.strip():
        raise RunManifestAdapterError(f"{path}.{key} must be a non-empty string")
    return value


def _required_sha256(data: Mapping[str, Any], key: str, path: str) -> str:
    value = _required_string(data, key, path)
    if not _SHA256_RE.fullmatch(value):
        raise RunManifestAdapterError(f"{path}.{key} must be a lowercase SHA-256 hex digest")
    return value


def _finite_number(value: Any, path: str) -> int | float:
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise RunManifestAdapterError(f"{path} must be a finite number")
    try:
        finite = math.isfinite(float(value))
    except (OverflowError, ValueError):
        finite = False
    if not finite:
        raise RunManifestAdapterError(f"{path} must be a finite number")
    return value


def _normalize_outputs(value: Any) -> dict[str, dict[str, Any]]:
    outputs = _mapping(value, "manifest.outputs")
    if not outputs:
        raise RunManifestAdapterError("manifest.outputs must contain at least one output")

    normalized: dict[str, dict[str, Any]] = {}
    for name, raw_output in outputs.items():
        if not isinstance(name, str) or not name.strip():
            raise RunManifestAdapterError("manifest.outputs keys must be non-empty strings")
        output = _mapping(raw_output, f"manifest.outputs.{name}")
        numeric_value = _finite_number(output.get("value_si"), f"manifest.outputs.{name}.value_si")
        dimension = output.get("dimension")
        if (
            not isinstance(dimension, (list, tuple))
            or len(dimension) != 7
            or any(isinstance(power, bool) or not isinstance(power, int) for power in dimension)
        ):
            raise RunManifestAdapterError(
                f"manifest.outputs.{name}.dimension must contain exactly seven integer SI exponents"
            )
        kind = output.get("kind")
        if kind not in _ALLOWED_OUTPUT_KINDS:
            raise RunManifestAdapterError(
                f"manifest.outputs.{name}.kind must be one of {sorted(_ALLOWED_OUTPUT_KINDS)}"
            )
        normalized[name] = {
            "value_si": numeric_value,
            "dimension": list(dimension),
            "kind": kind,
        }
    return normalized


def adapt_lumini_run_manifest(manifest: Mapping[str, Any]) -> dict[str, Any]:
    """Convert a completed LUMINI 0.1.0 manifest to Matrixgame Run Manifest 1.0.0.

    The source is read-only. Fields absent from the source format (for example
    timestamps, dataset hashes, solver details or Git commit) remain absent.
    """
    source = _mapping(manifest, "manifest")
    version = _required_string(source, "run_manifest_version", "manifest")
    if version != LUMINI_RUN_MANIFEST_VERSION:
        raise RunManifestAdapterError(
            f"unsupported LUMINI Run Manifest version {version!r}; "
            f"expected {LUMINI_RUN_MANIFEST_VERSION!r}"
        )

    run_id = _required_string(source, "run_id", "manifest")
    model_id = _required_string(source, "model_id", "manifest")
    model_version = _required_string(source, "model_version", "manifest")
    engine_id = _required_string(source, "engine_id", "manifest")
    compiler_version = _required_string(source, "compiler_version", "manifest")
    determinism = _required_string(source, "determinism", "manifest")
    random_seed = source.get("random_seed")
    if random_seed is not None and (
        isinstance(random_seed, bool) or not isinstance(random_seed, int)
    ):
        raise RunManifestAdapterError("manifest.random_seed must be an integer or null")

    provenance = _mapping(source.get("provenance"), "manifest.provenance")
    source_hash = _required_sha256(provenance, "source_sha256", "manifest.provenance")
    ir_hash = _required_sha256(source, "model_ir_sha256", "manifest")

    raw_checks = _mapping(source.get("checks"), "manifest.checks")
    if not raw_checks:
        raise RunManifestAdapterError("manifest.checks must contain at least one check")
    check_states: dict[str, str] = {}
    for check_name, state in raw_checks.items():
        if not isinstance(check_name, str) or not check_name.strip():
            raise RunManifestAdapterError("manifest.checks keys must be non-empty strings")
        if not isinstance(state, str) or state not in _ALLOWED_CHECK_STATES:
            raise RunManifestAdapterError(
                f"manifest.checks.{check_name} has unsupported state {state!r}"
            )
        check_states[check_name] = state
    if "empirical_validation" not in check_states:
        raise RunManifestAdapterError("manifest.checks.empirical_validation is required")
    scientific_validation = check_states.pop("empirical_validation")

    limitations_value = source.get("limitations")
    if not isinstance(limitations_value, (list, tuple)) or any(
        not isinstance(item, str) or not item.strip() for item in limitations_value
    ):
        raise RunManifestAdapterError("manifest.limitations must be a list of non-empty strings")

    return {
        "protocol": PROTOCOL_ID,
        "protocol_version": MATRIXGAME_RUN_MANIFEST_VERSION,
        "run_id": run_id,
        "model": {
            "id": model_id,
            "version": model_version,
        },
        "engine": {
            "id": engine_id,
        },
        "compiler": {
            "id": "LUMINI",
            "version": compiler_version,
        },
        "execution": {
            "status": "COMPLETED",
            "determinism": determinism,
            "random_seed": random_seed,
        },
        "provenance": {
            "source_sha256": source_hash,
            "model_ir_sha256": ir_hash,
        },
        "results": {
            "outputs": _normalize_outputs(source.get("outputs")),
        },
        "validation": {
            "checks": check_states,
            "scientific_validation": scientific_validation,
        },
        "limitations": list(limitations_value),
        "adaptation": {
            "adapter_id": ADAPTER_ID,
            "adapter_version": ADAPTER_VERSION,
            "source_format": _SOURCE_FORMAT,
            "source_version": version,
        },
    }


__all__ = [
    "ADAPTER_ID",
    "ADAPTER_VERSION",
    "LUMINI_RUN_MANIFEST_VERSION",
    "MATRIXGAME_RUN_MANIFEST_VERSION",
    "PROTOCOL_ID",
    "RunManifestAdapterError",
    "adapt_lumini_run_manifest",
]
