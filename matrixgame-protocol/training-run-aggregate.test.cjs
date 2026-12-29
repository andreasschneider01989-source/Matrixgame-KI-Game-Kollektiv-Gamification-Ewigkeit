"use strict";

const test = require("node:test");
const assert = require("node:assert/strict");
const {
    comparisonCompatibility,
    compareEquivalentRuns,
    leaderboardKey,
    groupComparableLeaderboard
} = require("./training-run-aggregate.js");

function fixture(overrides = {}) {
    const base = {
        record_id: "run-a",
        player_label: "Learner",
        game: {
            game_id: "morse",
            game_title: "Morse training",
            activity_type: "bidirectional_symbol_translation",
            version: "1.0.0",
            ruleset_id: "morse-v1",
            modes: ["Alphabet -> Morse", "Morse -> Alphabet"]
        },
        sessions: [{ session_id: "R1", duration_ms: 10000 }],
        aggregate: {
            highest_score_session_id: "R1",
            highest_displayed_points: 58,
            accuracy: 0.98
        }
    };
    return {
        ...base,
        ...overrides,
        game: { ...base.game, ...(overrides.game || {}) },
        aggregate: { ...base.aggregate, ...(overrides.aggregate || {}) },
        sessions: overrides.sessions || base.sessions
    };
}

test("same game, build, ruleset and modes can be compared", () => {
    const a = fixture();
    const b = fixture({
        record_id: "run-b",
        aggregate: { highest_displayed_points: 69, accuracy: 1.0 },
        sessions: [{ session_id: "R1", duration_ms: 12000 }]
    });
    const result = compareEquivalentRuns(a, b);
    assert.equal(result.comparable, true);
    assert.equal(result.points_delta, 11);
    assert.ok(Math.abs(result.accuracy_delta - 0.02) < 1e-12);
    assert.equal(result.duration_delta_ms, 2000);
});

test("unknown build or ruleset prevents ranked comparison", () => {
    const provisional = fixture({ game: { version: null, ruleset_id: null } });
    const known = fixture();
    assert.deepEqual(comparisonCompatibility(provisional, known), {
        comparable: false,
        reason: "build_or_ruleset_unknown"
    });
    assert.equal(leaderboardKey(provisional), null);
});

test("different games are never placed on one leaderboard", () => {
    const morse = fixture();
    const math = fixture({ game: { game_id: "math" } });
    assert.deepEqual(comparisonCompatibility(morse, math), {
        comparable: false,
        reason: "different_game_id"
    });
    const groups = groupComparableLeaderboard([morse, math]);
    assert.equal(Object.keys(groups).length, 2);
});

test("different mode profiles are not ranked together", () => {
    const full = fixture();
    const oneWay = fixture({ game: { modes: ["Alphabet -> Morse"] } });
    assert.deepEqual(comparisonCompatibility(full, oneWay), {
        comparable: false,
        reason: "different_mode_profile"
    });
});

test("leaderboard uses points, then accuracy, then duration within one compatible group", () => {
    const a = fixture({ record_id: "a", player_label: "A", aggregate: { highest_displayed_points: 50, accuracy: 0.9 } });
    const b = fixture({ record_id: "b", player_label: "B", aggregate: { highest_displayed_points: 50, accuracy: 0.95 }, sessions: [{ session_id: "R1", duration_ms: 15000 }] });
    const c = fixture({ record_id: "c", player_label: "C", aggregate: { highest_displayed_points: 50, accuracy: 0.95 }, sessions: [{ session_id: "R1", duration_ms: 12000 }] });
    const groups = groupComparableLeaderboard([a, b, c]);
    const entries = Object.values(groups)[0];
    assert.deepEqual(entries.map(item => item.record_id), ["c", "b", "a"]);
});

test("different ruleset versions form separate leaderboard groups", () => {
    const old = fixture();
    const changed = fixture({ record_id: "new-rules", game: { ruleset_id: "morse-v2" } });
    const groups = groupComparableLeaderboard([old, changed]);
    assert.equal(Object.keys(groups).length, 2);
});

