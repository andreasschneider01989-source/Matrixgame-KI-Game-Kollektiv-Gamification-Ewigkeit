"""Command-line entry point for the Gaia microcosm prototype."""
from __future__ import annotations

import argparse
from pathlib import Path

from .model import simulate, write_run


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Run the Matrixgame Gaia dryland-biocrust micro-model.")
    parser.add_argument("--days", type=int, default=21, help="number of daily simulation steps (1..3650)")
    parser.add_argument("--seed", type=int, default=42, help="random seed for reproducible rainfall variation")
    parser.add_argument("--output", type=Path, default=Path("build/gaia/biocrust_run.json"))
    parser.add_argument("--lumini-parameters", type=Path, help="optional safe .lumini parameter file")
    args = parser.parse_args(argv)

    try:
        run = simulate(days=args.days, seed=args.seed, lumini_parameters=args.lumini_parameters)
        target = write_run(run, args.output)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
        return 2

    print(f"PASS: {run['meta']['model_id']} v{run['meta']['model_version']}")
    print(f"Run: {run['meta']['run_id']} | seed={run['meta']['seed']} | days={run['meta']['days']}")
    print(f"Mass balance: {run['validation']['mass_balance']}")
    print(f"JSON: {target}")
    print("Scientific and field validation: NOT_PERFORMED")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
