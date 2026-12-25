"""Run the LUMINI example and print its normalized Matrixgame Run Manifest."""
from __future__ import annotations

import json
from pathlib import Path

from lumini_compiler import compile_file, run_ir
from matrixgame_science.run_manifest import adapt_lumini_run_manifest

ROOT = Path(__file__).resolve().parents[1]
MODEL = ROOT / "examples" / "lumini" / "earth_surface_gravity.lumini"


def main() -> None:
    model_ir = compile_file(MODEL)
    source_manifest = run_ir(model_ir)
    normalized = adapt_lumini_run_manifest(source_manifest)
    print(json.dumps(normalized, indent=2, sort_keys=True, ensure_ascii=False))


if __name__ == "__main__":
    main()
