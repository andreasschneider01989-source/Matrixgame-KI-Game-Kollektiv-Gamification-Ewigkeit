"use strict";

/**
 * Small, engine-neutral helpers for the Matrixgame training-run aggregate contract.
 * These functions compare only identical game/build/ruleset/mode profiles.
 * They do not assign a universal intelligence score.
 */

function sortedModes(game) {
    return Array.isArray(game?.modes) ? [...game.modes].sort() : [];
}

function comparisonCompatibility(left, right) {
    if (!left?.game || !right?.game || !left?.aggregate || !right?.aggregate) {
        return { comparable: false, reason: "missing_game_or_aggregate" };
    }
    if (left.game.game_id !== right.game.game_id) {
        return { comparable: false, reason: "different_game_id" };
    }
    if (!left.game.version || !right.game.version ||
        !left.game.ruleset_id || !right.game.ruleset_id) {
        return { comparable: false, reason: "build_or_ruleset_unknown" };
    }
    if (left.game.version !== right.game.version ||
        left.game.ruleset_id !== right.game.ruleset_id) {
        return { comparable: false, reason: "different_build_or_ruleset" };
    }
    if (left.game.activity_type !== right.game.activity_type) {
        return { comparable: false, reason: "different_activity_type" };
    }
    const a = sortedModes(left.game);
    const b = sortedModes(right.game);
    if (a.length !== b.length || a.some((mode, index) => mode !== b[index])) {
        return { comparable: false, reason: "different_mode_profile" };
    }
    return { comparable: true, reason: null };
}

function compareEquivalentRuns(left, right) {
    const compatibility = comparisonCompatibility(left, right);
    if (!compatibility.comparable) return compatibility;
    return {
        comparable: true,
        reason: null,
        game_id: left.game.game_id,
        version: left.game.version,
        ruleset_id: left.game.ruleset_id,
        points_delta: right.aggregate.highest_displayed_points - left.aggregate.highest_displayed_points,
        accuracy_delta: right.aggregate.accuracy - left.aggregate.accuracy,
        duration_delta_ms: durationOf(right) - durationOf(left)
    };
}

function durationOf(record) {
    const sessions = Array.isArray(record.sessions) ? record.sessions : [];
    const highscore = sessions.find(session => session.session_id === record.aggregate?.highest_score_session_id);
    return Number.isFinite(highscore?.duration_ms) ? highscore.duration_ms : 0;
}

function leaderboardKey(record) {
    const game = record?.game;
    if (!game?.game_id || !game?.version || !game?.ruleset_id || !game?.activity_type) return null;
    const modes = sortedModes(game);
    if (modes.length === 0) return null;
    return [game.game_id, game.version, game.ruleset_id, game.activity_type, modes.join("|")].join("::");
}

function groupComparableLeaderboard(records) {
    const groups = new Map();
    for (const record of records) {
        const key = leaderboardKey(record);
        if (!key) continue; // Unknown build/ruleset remains visible as provisional, not ranked.
        if (!groups.has(key)) groups.set(key, []);
        groups.get(key).push({
            record_id: record.record_id,
            player_label: record.player_label,
            points: record.aggregate.highest_displayed_points,
            accuracy: record.aggregate.accuracy,
            duration_ms: durationOf(record)
        });
    }
    const result = {};
    for (const [key, entries] of groups.entries()) {
        entries.sort((a, b) =>
            b.points - a.points || b.accuracy - a.accuracy || a.duration_ms - b.duration_ms
        );
        result[key] = entries;
    }
    return result;
}

module.exports = {
    comparisonCompatibility,
    compareEquivalentRuns,
    leaderboardKey,
    groupComparableLeaderboard
};
