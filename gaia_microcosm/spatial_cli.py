"""Command-line entry point for the spatial Gaia landscape model."""
from __future__ import annotations

import argparse
from pathlib import Path

from .spatial import build_demo_bundle, write_bundle


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Build a 2D Gaia ecosystem evolution and water-flow experiment."
    )
    parser.add_argument("--width", type=int, default=36)
    parser.add_argument("--height", type=int, default=24)
    parser.add_argument("--days", type=int, default=32)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--output", type=Path, default=Path("build/gaia/spatial_world_demo.json"))
    args = parser.parse_args(argv)
    try:
        bundle = build_demo_bundle(width=args.width, height=args.height, days=args.days, seed=args.seed)
        output = write_bundle(bundle, args.output)
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
        return 2
    for scenario in bundle["scenarios"]:
        final = scenario["snapshots"][-1]["metrics"]
        print(
            f"{scenario['scenario_id']}: mass_balance={scenario['validation']['mass_balance']} "
            f"water={final['total_water_mm']:.2f} mm carbon={final['total_carbon_g_m2']:.2f} g C/m2 "
            f"drought_allele={final['mean_drought_allele_frequency']:.3f}"
        )
    print(f"JSON bundle: {output}")
    print("Scientific and field validation: NOT_PERFORMED")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
