(function (root, factory) {
    const api = factory();
    if (typeof module !== "undefined" && module.exports) module.exports = api;
    if (root) root.MatrixgameWordBoxEngine = api;
}(typeof globalThis !== "undefined" ? globalThis : this, function () {
    "use strict";
    const VERSION = "0.1.0";
    const RULESET = "matrixgame.word-box-memory.v0.1";
    const POSITIONS = Object.freeze(["left", "center", "right"]);
    const BOXES = Object.freeze([
        Object.freeze({ id: "circle", label: "Kreis-Kasten", glyph: "●", color: "coral" }),
        Object.freeze({ id: "triangle", label: "Dreieck-Kasten", glyph: "▲", color: "mint" }),
        Object.freeze({ id: "diamond", label: "Rauten-Kasten", glyph: "◆", color: "violet" })
    ]);
    const WORDS = Object.freeze([
        "Apfel", "Birne", "Reis", "Keks", "Linse", "Milch", "Käse", "Banane",
        "Feder", "Laterne", "Kompass", "Münze", "Schlüssel", "Tasse", "Buch",
        "Zitrone", "Gabel", "Würfel", "Kerze", "Kiesel", "Wolke", "Brücke",
        "Rucksack", "Anker", "Pinsel", "Kamera", "Muschel", "Zange", "Trommel",
        "Blatt", "Kreide", "Seil", "Kirsche", "Mantel", "Uhr", "Löffel",
        "Karte", "Schere", "Teller", "Perle", "Hammer", "Stern", "Bürste",
        "Flasche", "Faden", "Kugel", "Socken", "Messer", "Zwiebel", "Nuss",
        "Papier", "Knopf", "Schal", "Leiter", "Kamm", "Krug", "Kranich",
        "Zirkel", "Musik", "Fenster", "Dattel", "Kieselstein", "Sattel"
    ]);

    function makeRandom(seed) {
        let state = (seed >>> 0) || 0x6d2b79f5;
        return function random() {
            state ^= state << 13;
            state ^= state >>> 17;
            state ^= state << 5;
            return (state >>> 0) / 4294967296;
        };
    }
    function choose(items, random) {
        if (!items.length) throw new Error("Cannot choose from an empty collection.");
        return items[Math.floor(random() * items.length)];
    }
    function shuffled(items, random) {
        const out = items.slice();
        for (let i = out.length - 1; i > 0; i--) {
            const j = Math.floor(random() * (i + 1));
            [out[i], out[j]] = [out[j], out[i]];
        }
        return out;
    }
    function clonePositions(positions) {
        return { circle: positions.circle, triangle: positions.triangle, diamond: positions.diamond };
    }

    function createRound(options) {
        const opts = options || {};
        const seed = opts.seed === undefined ? 1 : opts.seed;
        const level = opts.level === undefined ? 1 : opts.level;
        if (!Number.isSafeInteger(seed)) throw new TypeError("seed must be a safe integer.");
        if (!Number.isInteger(level) || level < 1 || level > 25) {
            throw new RangeError("level must be an integer from 1 to 25.");
        }
        const random = makeRandom(seed);
        const initialPerBox = Math.min(5, 2 + Math.floor((level - 1) / 8));
        const updateCount = Math.min(15, 3 + Math.floor((level - 1) / 2));
        const questionCount = Math.min(10, 4 + Math.floor((level - 1) / 4));
        const assignments = new Map();

        for (const box of BOXES) {
            const available = WORDS.filter(word => !assignments.has(word));
            for (let n = 0; n < initialPerBox; n++) {
                const word = choose(available, random);
                available.splice(available.indexOf(word), 1);
                assignments.set(word, box.id);
            }
        }

        const initialPositions = { circle: "left", triangle: "center", diamond: "right" };
        const initialBoxes = BOXES.map(box => ({
            ...box,
            position: initialPositions[box.id],
            words: Array.from(assignments.entries()).filter(entry => entry[1] === box.id).map(entry => entry[0])
        }));
        let positions = clonePositions(initialPositions);
        const events = [];

        for (let i = 0; i < updateCount; i++) {
            const type = ["add", "remove", "shuffle"][i % 3];
            if (type === "add") {
                const active = new Set(Array.from(assignments.entries())
                    .filter(entry => entry[1] !== null).map(entry => entry[0]));
                const word = choose(WORDS.filter(item => !active.has(item)), random);
                const box = choose(BOXES, random);
                assignments.set(word, box.id);
                events.push({ index: i, type, word, boxId: box.id, boxLabel: box.label,
                    boxGlyph: box.glyph, positionsAfter: clonePositions(positions) });
            } else if (type === "remove") {
                const active = Array.from(assignments.entries()).filter(entry => entry[1] !== null);
                const [word, boxId] = choose(active, random);
                const box = BOXES.find(item => item.id === boxId);
                assignments.set(word, null);
                events.push({ index: i, type, word, boxId, boxLabel: box.label,
                    boxGlyph: box.glyph, positionsAfter: clonePositions(positions) });
            } else {
                const old = [positions.circle, positions.triangle, positions.diamond];
                let next = shuffled(POSITIONS, random);
                if (next.every((position, index) => position === old[index])) {
                    next = [next[1], next[2], next[0]];
                }
                positions = { circle: next[0], triangle: next[1], diamond: next[2] };
                events.push({ index: i, type, positionsAfter: clonePositions(positions) });
            }
        }

        const activeWords = Array.from(assignments.entries())
            .filter(entry => entry[1] !== null).map(entry => entry[0]);
        const unassignedWords = WORDS.filter(word => !assignments.has(word) || assignments.get(word) === null);
        const presentPool = activeWords.slice();
        const absentPool = unassignedWords.slice();
        const queries = [];
        for (let i = 0; i < questionCount; i++) {
            let word;
            if (i % 2 === 0 && presentPool.length) {
                word = choose(presentPool, random);
                presentPool.splice(presentPool.indexOf(word), 1);
            } else if (absentPool.length) {
                word = choose(absentPool, random);
                absentPool.splice(absentPool.indexOf(word), 1);
            } else if (presentPool.length) {
                word = choose(presentPool, random);
                presentPool.splice(presentPool.indexOf(word), 1);
            } else {
                throw new Error("Not enough unique query words for this round.");
            }
            const boxId = assignments.get(word) || null;
            queries.push({
                index: i, word,
                expectedPosition: boxId ? positions[boxId] : "unassigned",
                expectedBoxId: boxId
            });
        }

        const finalBoxes = BOXES.map(box => ({
            ...box,
            position: positions[box.id],
            words: Array.from(assignments.entries()).filter(entry => entry[1] === box.id)
                .map(entry => entry[0]).sort((a, b) => a.localeCompare(b, "de"))
        }));
        return {
            ruleset: RULESET, version: VERSION, seed, level,
            initialBoxes, initialPositions: clonePositions(initialPositions), events,
            finalPositions: clonePositions(positions), finalBoxes, queries
        };
    }

    function gradeAnswer(round, queryIndex, answer) {
        if (!round || !Array.isArray(round.queries)) throw new TypeError("A valid round is required.");
        if (!Number.isInteger(queryIndex) || queryIndex < 0 || queryIndex >= round.queries.length) {
            throw new RangeError("queryIndex is outside the round.");
        }
        if (!POSITIONS.includes(answer) && answer !== "unassigned") {
            throw new RangeError("answer must be left, center, right, or unassigned.");
        }
        const query = round.queries[queryIndex];
        return Object.freeze({
            correct: answer === query.expectedPosition,
            expectedPosition: query.expectedPosition,
            expectedBoxId: query.expectedBoxId,
            word: query.word
        });
    }

    return Object.freeze({ VERSION, RULESET, POSITIONS, BOXES, createRound, gradeAnswer });
}));
