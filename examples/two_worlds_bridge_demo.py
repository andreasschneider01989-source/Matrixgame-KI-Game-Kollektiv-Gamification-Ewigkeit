"""Illustrative two-world bridge experiment.

All variables are normalized GAME parameters. This is a pedagogical scenario,
not an empirical model of real societies, biology, consciousness or telepathy.
Consent is an explicit input: knowledge transfer without participation can
reduce trust in this model, and the bridge protocol is not guaranteed to win.
"""
from __future__ import annotations

from matrixgame_science.stochastic import latin_hypercube, summarize_samples


PARAMETER_BOUNDS = (
    (0.10, 0.35),  # Old-world starting technology knowledge
    (0.15, 0.75),  # Initial inter-world trust
    (0.25, 0.90),  # Initial fear / perceived threat
    (0.35, 0.95),  # Teaching quality
    (0.25, 0.90),  # Ecosystem health
    (0.05, 0.75),  # Miscommunication probability / intensity
    (0.00, 1.00),  # Consent / readiness to participate voluntarily
)


def clamp01(value: float) -> float:
    return min(1.0, max(0.0, value))


def simulate_worlds(
    parameters: tuple[float, ...],
    *,
    bridge_protocol: bool,
) -> tuple[float, float, float]:
    (
        old_knowledge,
        trust,
        fear,
        teaching,
        ecology,
        miscommunication,
        consent,
    ) = parameters
    old_knowledge = clamp01(old_knowledge)
    trust = clamp01(trust)
    fear = clamp01(fear)
    ecology = clamp01(ecology)
    consent = clamp01(consent)
    new_knowledge = 0.75

    # Short, discrete learning loop. All coefficients are explicit GAME assumptions.
    for _ in range(40):
        communication_quality = teaching * (1.0 - miscommunication)
        if bridge_protocol:
            communication_quality *= (0.25 + 0.75 * trust) * consent
            learning_rate = 0.041
            trust_gain = 0.035
            fear_reduction = 0.026
        else:
            communication_quality *= 0.45
            learning_rate = 0.014
            trust_gain = 0.010
            fear_reduction = 0.005

        comprehension = communication_quality * (1.0 - 0.65 * fear)
        old_knowledge = clamp01(
            old_knowledge
            + learning_rate * comprehension * (1.0 - old_knowledge)
        )

        trust_delta = (
            trust_gain * comprehension
            - 0.025 * fear * miscommunication
        )
        if bridge_protocol:
            # Trust falls when a "bridge" is imposed without voluntary readiness.
            trust_delta -= 0.008 * (1.0 - consent)
        trust = clamp01(trust + trust_delta)

        fear_delta = -fear_reduction * trust * teaching
        if bridge_protocol:
            fear_delta *= consent
        fear = clamp01(fear + fear_delta + 0.012 * miscommunication)
        if bridge_protocol and consent < 0.25:
            fear = clamp01(fear + 0.008)

        # Illustrative link from shared learning and cooperation to stewardship.
        # This is a game rule, not a biological or ecological law.
        stewardship = 0.55 * old_knowledge + 0.45 * trust
        ecology = clamp01(
            ecology + 0.0035 * stewardship * (1.0 - ecology)
            - 0.0015 * (1.0 - stewardship) * (1.0 - ecology)
        )

    shared_knowledge = 0.5 * (old_knowledge + new_knowledge)
    cooperation = trust
    ecosystem_resilience = clamp01(
        0.55 * ecology + 0.25 * cooperation + 0.20 * shared_knowledge
    )
    return shared_knowledge, cooperation, ecosystem_resilience


def main() -> None:
    design = latin_hypercube(
        sample_count=256,
        bounds=PARAMETER_BOUNDS,
        seed=20261205,
    )
    metric_names = (
        "shared_knowledge",
        "inter_world_cooperation",
        "ecosystem_resilience",
    )
    paired_differences: dict[str, list[float]] = {name: [] for name in metric_names}

    for parameters in design:
        baseline = simulate_worlds(parameters, bridge_protocol=False)
        bridge = simulate_worlds(parameters, bridge_protocol=True)
        for index, name in enumerate(metric_names):
            paired_differences[name].append(bridge[index] - baseline[index])

    print("Two-world bridge experiment — GAME MODEL ONLY")
    print("Design: 256 paired Latin-hypercube scenarios; seed=20261205")
    print("Parameters include consent and miscommunication.")
    print("Values are normalized scenario deltas, not real-world forecasts.")
    for name in metric_names:
        result = summarize_samples(paired_differences[name])
        q05, q50, q95 = (value for _, value in result.quantiles)
        print(
            f"{name}: mean_delta={result.mean:.4f}, "
            f"p05={q05:.4f}, median={q50:.4f}, p95={q95:.4f}"
        )


if __name__ == "__main__":
    main()
