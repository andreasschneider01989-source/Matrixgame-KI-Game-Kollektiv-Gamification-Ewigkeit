# Wortfracht — Matrixgame Gedächtnislabor

A small, original, offline-first working-memory game inspired by the general task pattern of remembering changing word/container membership and tracking container movement. It does not copy NeuroNation branding, artwork, source code, or exercise assets.

## Play

Open index.html in a modern browser. No server, account, dependency, microphone, network call, timer, or telemetry is required.

1. Memorize the initial words in three distinct containers (circle, triangle, diamond).
2. Apply each visible update: a word enters, a word leaves, or all containers change positions.
3. For each queried word, answer its current screen position: left, middle, right, or not sorted.
4. Review the final word distribution and optionally export a small JSON run summary.

Keyboard answers: 1 left, 2 middle, 3 right, 0 not sorted.

## Difficulty and learning loop

Levels 1–25 gradually increase the number of initial words, state updates and questions. A round suggests advancing after at least 75% correct. Otherwise it suggests repeating the current level. No points are lost; there are no streak penalties or forced timers.

XP: 2 points per correct answer plus 1 point for completing a round. A score describes performance on this particular task only; it is not an IQ score, diagnosis, or evidence of general cognitive enhancement.

## Engineering

- word-box-engine.js — deterministic seeded state generator and answer grader.
- word-box-engine.test.cjs — dependency-free Node tests.
- index.html — accessible single-page interface with reduced-motion support.
- Round summary export is user-initiated. It contains seed, level, aggregate accuracy and XP only; no word-by-word response history or personal data is uploaded.

Run tests from this directory:

~~~bash
node --check word-box-engine.js
node --test word-box-engine.test.cjs
~~~

The same rules engine can later be adapted to a Java/Swing board, a 2D Grid environment, or a Matrixgame WorldSnapshot. Keep the game-state contract separate from rendering and physical position.
