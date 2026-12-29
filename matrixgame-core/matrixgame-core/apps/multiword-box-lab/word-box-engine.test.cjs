"use strict";
const test = require("node:test");
const assert = require("node:assert/strict");
const Engine = require("./word-box-engine.js");

test("same seed and level reproduce the complete round", () => {
    assert.deepEqual(
        Engine.createRound({ seed: 31989, level: 4 }),
        Engine.createRound({ seed: 31989, level: 4 })
    );
});

test("initial and final layouts contain each position exactly once", () => {
    const round = Engine.createRound({ seed: 42, level: 12 });
    assert.deepEqual(Object.values(round.finalPositions).sort(), ["center", "left", "right"]);
    assert.equal(new Set(round.initialBoxes.map(box => box.id)).size, 3);
    assert.ok(round.initialBoxes.every(box => box.words.length >= 2));
});

test("round includes additions, removals and box movement", () => {
    const round = Engine.createRound({ seed: 7, level: 1 });
    assert.deepEqual(round.events.map(event => event.type), ["add", "remove", "shuffle"]);
    assert.ok(round.events[0].word);
    assert.ok(round.events[1].word);
    assert.notDeepEqual(round.events[2].positionsAfter, round.initialPositions);
});

test("queries use final positions rather than original positions", () => {
    const round = Engine.createRound({ seed: 123, level: 9 });
    for (const query of round.queries) {
        if (query.expectedBoxId) {
            assert.equal(query.expectedPosition, round.finalPositions[query.expectedBoxId]);
            assert.ok(["left", "center", "right"].includes(query.expectedPosition));
        } else {
            assert.equal(query.expectedPosition, "unassigned");
        }
    }
});

test("query set contains both a present and an unassigned word", () => {
    const round = Engine.createRound({ seed: 20261229, level: 5 });
    assert.ok(round.queries.some(query => query.expectedPosition === "unassigned"));
    assert.ok(round.queries.some(query => query.expectedPosition !== "unassigned"));
});

test("grading accepts current position and rejects stale positions", () => {
    const round = Engine.createRound({ seed: 1804, level: 3 });
    const index = round.queries.findIndex(query => query.expectedPosition !== "unassigned");
    const query = round.queries[index];
    assert.equal(Engine.gradeAnswer(round, index, query.expectedPosition).correct, true);
    const wrong = query.expectedPosition === "left" ? "right" : "left";
    assert.equal(Engine.gradeAnswer(round, index, wrong).correct, false);
});

test("invalid seeds, levels, indices and answers fail explicitly", () => {
    assert.throws(() => Engine.createRound({ seed: 1.2, level: 1 }), /safe integer/);
    assert.throws(() => Engine.createRound({ seed: 1, level: 26 }), /1 to 25/);
    const round = Engine.createRound({ seed: 1, level: 1 });
    assert.throws(() => Engine.gradeAnswer(round, 99, "left"), /outside/);
    assert.throws(() => Engine.gradeAnswer(round, 0, "north"), /left, center, right/);
});


test("embedded browser application script parses without syntax errors", () => {
    const fs = require("node:fs");
    const vm = require("node:vm");
    const html = fs.readFileSync(require("node:path").join(__dirname, "index.html"), "utf8");
    const scripts = Array.from(html.matchAll(/<script>([\s\S]*?)<\/script>/gi));
    assert.equal(scripts.length, 1, "one inline application script is expected");
    assert.doesNotThrow(() => new vm.Script(scripts[0][1]), "inline application script must parse");
    assert.doesNotMatch(html, /https?:\/\//i, "the local game must not load remote resources");
    assert.doesNotMatch(html, /\b(fetch|XMLHttpRequest|WebSocket)\s*\(/, "no network API is used");
});

test("all 25 levels remain valid and deterministic for a seed set", () => {
    for (let level = 1; level <= 25; level++) {
        for (const seed of [1, 42, 31989]) {
            const round = Engine.createRound({ seed, level });
            assert.equal(round.events.length, Math.min(15, 3 + Math.floor((level - 1) / 2)));
            assert.equal(round.queries.length, Math.min(10, 4 + Math.floor((level - 1) / 4)));
            assert.deepEqual(Object.values(round.finalPositions).sort(), ["center", "left", "right"]);
        }
    }
});
