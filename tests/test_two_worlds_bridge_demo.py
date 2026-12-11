from examples.two_worlds_bridge_demo import simulate_worlds


def test_bridge_protocol_requires_voluntary_opt_in():
    scenario = (0.20, 0.40, 0.70, 0.80, 0.50, 0.45, 0.10)
    baseline = simulate_worlds(scenario, bridge_protocol=False)
    declined = simulate_worlds(scenario, bridge_protocol=True)
    assert declined == baseline


def test_bridge_outputs_remain_in_normalized_game_range():
    scenario = (0.20, 0.40, 0.70, 0.80, 0.50, 0.25, 0.80)
    outcomes = simulate_worlds(scenario, bridge_protocol=True)
    assert len(outcomes) == 3
    assert all(0.0 <= value <= 1.0 for value in outcomes)
