# AI-Game Java Training Register

**Snapshot:** 2026-12-22 (updated after three reported consecutive Morse achievements)  
**Version:** 0.1.1  
**Status:** observations and source review; not a psychometric or clinical assessment.

This register preserves Java mathematics-game results and didactic findings. Scores remain separated by game; raw points from different rule systems are not directly comparable. Records use a pseudonymous local-player reference and omit medical, contact, and family information. Personal training histories remain private by default; only voluntarily shared aggregate results belong in the public repository.

## Achievement scale

The inspected Java source uses these thresholds:

| Points | Label |
|---:|---|
| 30 | Respekt! |
| 50 | Unerreichbar! |
| 75 | Godlike! |
| 100 | Unbesiegbar! |

## Recorded results

| Date | Game | Result | Status |
|---|---|---:|---|
| 2026-09-20 | MatheFürLumini3 | 34 | Respekt! |
| 2026-09-20 | MatheFürLumini3 | 44 | Respekt! |
| 2026-09-20 | MatheFürLumini3 | **53** | **Unerreichbar!** |
| 2026-12-22 | New Lumini Number System | **36** | Completed; 36 correct answers in the final run |
| 2026-12-22 | Mixed multiplication + base conversion | **36 highest visible** | Partial transcript; terminal rating not shown |
| 2026-12-22 | Morse training — run 1 | **51** | Unerreichbar! (learner-reported; transcript shows 51 points before one error) |
| 2026-12-22 | Morse training — run 2 | — | Unerreichbar! (learner-reported; console details pending) |
| 2026-12-22 | Morse training — run 3 | — | Unerreichbar! (learner-reported; console details pending) |

The September results (34, 44, 53) are preserved from the archived Matrixgame report dated 2026-09-20. Its 53-point result is a historical achievement in **MatheFürLumini3**, not a result from the December games.

The December New Lumini Number System transcript shows a completed 36-point run with 36 consecutive correct responses across question families 62, 63, and 64.

The mixed-game excerpt contains 37 explicitly shown multiplication answers marked `Korrekt!` (across multiple run fragments), and a highest visible score of 36. It does not contain a final `Punkte nach Spielende` or achievement label. The 50-point threshold is therefore 14 points above the highest visible score, assuming the same score scale applies.

## Didactic findings

1. Keep a separate high-score table for each game and build.
2. Store score, accuracy, elapsed time, task family, level, and terminal status separately.
3. Explain an error with the user's answer, the correct answer, and a short derivation; optionally offer one similar practice item.
4. Distinguish exact-string conventions (such as New Lumini leading zeroes) from ordinary numeric equivalence, and explain the convention.
5. Keep the competitive mode intact; offer a separate guided-practice mode with hints and adaptive difficulty.
6. Measure transfer using occasional untimed explanations or novel examples, not just repeated in-game scores.
7. Do not penalize breaks, uncertainty, missed days, or stopping. Game scores are not measures of intelligence, human worth, ADHD severity, or neurotransmitter levels.

## Source and runtime limits

The uploaded `TrainingUndMatrixKISimGamesJava.zip` contains a `MatheFuerInformatiker.java` source with a multiplication prompt and base-conversion tasks, and a `MatheF++rLumini.java` source with New Lumini tasks. The most likely match for the mixed transcript is `MatheFuerInformatiker`, but this is not proven.

The ZIP does not contain `MatheFuerInformatiker.class` in its `bin` directory. Also, the visible source increments the score by one for each correct response, while the transcript contains point jumps such as 7, 14, and 26. Omitted console lines, a different runtime build, or another scoring rule may explain this. Verify the exact class/build before fine-grained comparisons.

In the inspected sources, the high-score table is an in-memory array; no durable file-write persistence was found. The JSONL ledger below is the durable, versioned record until the game has a tested save/export feature.

## Files

- [Training sessions — JSONL](../data/ai_game_training/training_sessions.jsonl)
- [Training session schema](../data/ai_game_training/training_session.schema.json)
- [Training sessions — CSV](../data/ai_game_training/training_sessions.csv)
- [Learning Quests and Responsible Gamification](LEARNING_QUESTS_AND_GAMIFICATION.md)

## Next verification quest

**`quest.math.lumini.mixed.50`**

- Keep the current game configuration unchanged for a baseline run.
- Capture the complete transcript through the final result and rating.
- Confirm the runtime class and build hash.
- Reconcile the point increments with the source.
- Verify whether a completed score of at least 50 prints `Unerreichbar!`.
- Only after that baseline, propose a separate guided-practice mode. Do not silently change the original game.


## 9. New session — Morse training (2026-12-22)

| Metric | Observation |
|---|---:|
| Score reached before final error | **51** |
| Achievement reported by learner | **Unerreichbar!** |
| Correct responses recorded by score counter | 51 |
| Subsequent incorrect response | 1 |
| Directions | Alphabet → Morse; Morse → Alphabet |
| Visible wall-clock interval | 257,647 ms (about 4 min 18 s) |
| Terminal-rating evidence | User-reported; final console summary line not included |

The learner reports that the run received `Unerreichbar!`. The transcript independently shows the score crossing the inspected 50-point threshold: 51 points were reached before one subsequent incorrect item.

The last visible item was `Alphabet → Morse: E U V VW`. The submitted answer was `. / ..- / ...-`, while the expected answer was `. / ..- / ...- / ...- .--`. The final `VW` group was omitted. This is consistent with a response-group omission in a multi-part item; it is not sufficient evidence of a Morse-code knowledge gap.

The first and last supplied timestamps differ by 257,647 ms. Both encoding and decoding directions appear in the run. Morse results are stored as a separate game and must not be ranked against mathematics-game scores.

The canonical JSONL record is `morse-training-2026-12-22-run-1`. Its terminal rating basis is marked `user_report` because the pasted log does not include the terminal `Punkte nach Spielende` line.


## 10. Two further Morse achievements — three in succession (2026-12-22)

The learner reports two additional completed Morse rounds, each earning **Unerreichbar!**. Together with the previously recorded Morse session, this makes **three consecutive reported Unerreichbar! achievements** on 2026-12-22. The learner also reports that today's Morse performance was better than on earlier occasions.

| Run | Reported achievement | Score / accuracy / duration | Evidence |
|---|---|---|---|
| 2 | Unerreichbar! | Not yet available | Learner report; Eclipse output pending |
| 3 | Unerreichbar! | Not yet available | Learner report; Eclipse output pending |

These two records are intentionally marked with `terminal_rating_basis=user_report`. No points, answer counts, speed, or task-family coverage are inferred. Once the Java/Eclipse output is supplied, enrich the records from the actual console evidence and preserve any differences between the three runs.

**Training interpretation:** the sequence is evidence of repeated success under this game's scoring rules. A claim of improving skill becomes stronger when the three transcripts can be compared on task difficulty, accuracy, time, and error type. Morse scores remain separate from maths-game scores.
