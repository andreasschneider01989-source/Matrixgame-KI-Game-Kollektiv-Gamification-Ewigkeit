# AI-Game Java Training Register

**Snapshot:** 2026-12-25 (updated with a separately labelled user-reported Java maths 56-point result)  
**Version:** 0.1.5  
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
| 2026-12-22 | Mixed multiplication + base conversion — earlier excerpt | **36 highest visible** | Partial transcript; 37 correct multiplication items across fragments |
| 2026-12-22 | Mixed multiplication + base conversion — later excerpt | **39 highest visible** | Partial transcript; multiple run windows; no 50-point score shown |
| 2026-12-22 | Morse training — run 1 | **51** | Unerreichbar! (learner-reported; transcript shows 51 points before one error) |
| 2026-12-22 | Morse training — run 2 | **55** | Unerreichbar! (55 correct, 1 subsequent error; 4:36.682) |
| 2026-12-22 | Morse training — run 3 | **56** | Unerreichbar! (56 correct, 1 subsequent error; 4:02.015) |
| 2026-12-25 | Java MatheFürLumini — reported run | **56 reported** | Unerreichbar! reported by learner; transcript partial and matching terminal 56-point closure not isolated |
| 2026-12-25 | Java mixed-maths — Gemini summary only | **38 highest visible** | Secondary summary only; raw Google Doc/console not retrieved |

The September results (34, 44, 53) are preserved from the archived Matrixgame report dated 2026-09-20. Its 53-point result is a historical achievement in **MatheFürLumini3**, not a result from the December games.

The December New Lumini Number System transcript shows a completed 36-point run with 36 consecutive correct responses across question families 62, 63, and 64.

The earlier mixed-game excerpt remains a separate record: it contains 37 explicitly shown multiplication answers marked `Korrekt!` across several fragments and a highest visible score of 36. The later console excerpt is a second, separate partial record with a highest visible score of **39**. It contains multiple score resets, treated as separate run windows, and no visible incorrect multiplication response. No score of 50 or more and no final `Punkte nach Spielende` or achievement label are shown. The current gap from the latest visible score to the 50-point threshold is **11 points**. Because the later transcript is cut off mid-run and score increments are non-unit, 39 is a highest-visible score rather than a verified terminal highscore.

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

- Validator: [validate_training_ledger.py](../data/ai_game_training/validate_training_ledger.py)
- CI: [training-ledger-validation.yml](../.github/workflows/training-ledger-validation.yml)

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

The learner supplied the Eclipse output for two additional completed Morse rounds. Together with the previously recorded run, this establishes **three consecutive runs above the inspected 50-point threshold** and three learner-reported `Unerreichbar!` awards on 2026-12-22.

| Run | Score reached | Correct | Subsequent incorrect | Response accuracy* | Timestamp interval | Evidence |
|---|---:|---:|---:|---:|---:|---|
| 1 | 51 | 51 | 1 | 98.08% | 4:17.647 | Earlier Eclipse transcript |
| 2 | **55** | **55** | 1 | **98.21%** | **4:36.682** | New Eclipse transcript |
| 3 | **56** | **56** | 1 | **98.25%** | **4:02.015** | New Eclipse transcript |

*Response accuracy is calculated as correct divided by all explicitly shown scored responses (correct plus the final incorrect response). It is not a psychometric measure. Durations are the difference between the first and last supplied event timestamps, not necessarily total wall-clock session duration if the log omits pauses or setup.

### Error review

- **Run 2:** final prompt `Morse → Alphabet: -..- - / . - ...-`; submitted `x etv`; expected `XT ETV`. The decoded `T` in the first group was omitted. Record this as an omitted symbol in a multi-character decoded group.
- **Run 3:** final prompt `Morse → Alphabet: - ..-- ...-`; submitted `tqs`; expected `TÜV`. The first letter was correct; the mappings for `..--` (Ü) and `...-` (V) were incorrect in the submitted result. Record this as a multi-symbol decoding mismatch; one item alone does not establish a general knowledge gap.

The terminal `Punkte nach Spielende` line is not included in the pasted output. The console evidence does, however, show scores of 55 and 56 before the respective final wrong responses, both above the inspected 50-point threshold. The learner reports receiving `Unerreichbar!`; terminal rating basis therefore remains `user_report`, while the score threshold is transcript-supported.

**Training interpretation:** run 3 reached one more point in a shorter timestamp interval than run 2. Response accuracy also rose slightly across the three observed runs. This is a positive short-series signal, not proof of durable learning or generalised skill improvement; compare task mix and later retention before drawing a stronger conclusion. Morse scores remain separate from maths-game scores.


## 11. Latest mixed-maths console excerpt — 2026-12-22

The learner reports that no maths run has yet reached 50 points. The newly supplied, separate second transcript supports that statement for the visible excerpt:

| Metric | Observation |
|---|---:|
| Highest visible score | **39** |
| Points needed to reach 50 | **11** |
| Visible incorrect multiplication answers | 0 |
| Number of distinct run windows | Multiple; exact count not certified |
| Terminal result / award line | Not present |
| Transcript completeness | Partial; ends mid-run |

The score counter repeatedly resets to lower values. These resets are treated as boundaries between separate run windows rather than one continuous score sequence. The highest visible value is 39; no visible run reaches 50. The transcript includes changing number-base conversion prompts and signed integer multiplication. Correct multiplication examples include negative-by-negative, negative-by-positive, zero products and larger factors (for example 15 × 9 = 135).

The score increments are not consistently +1 (examples include jumps to 7, 14 and 26). This may indicate weighted tasks, hidden events or omitted console output. It does not permit a reliable conversion from points to number of correct answers. The visible excerpt contains no explicit incorrect multiplication response, but because it is partial this should not be treated as a measured 100% accuracy result.

The earlier 37-answer count remains tied to the first partial excerpt (whose highest visible score was 36); it is not a total count for the later transcript (whose highest visible score was 39). The probable class `ordner1.MatheFuerInformatiker` remains unverified until the exact runtime build/class is confirmed.

**Didactic next step:** preserve the original game unchanged and capture one complete run from an explicit start marker through its terminal result line. In parallel, record the task family and points awarded per item. This will reveal whether the score jumps are deliberate difficulty weighting or an artefact of the log/build.

## 12. New Java mathematics score report — 2026-12-25

The connected Qwen project chat contains the learner's explicit statement: **56 Punkte und unerreichbar im neuen Mathe Training**. The first timestamp in the adjacent console excerpt is 1798214686768, corresponding to 2026-12-25 16:04:46.768 UTC (17:04:46.768 CET).

The reported task families include powers and roots, fractions, arithmetic, binary/hexadecimal/base conversion, computer memory/page addressing, and elementary kinematics.

**Evidence classification:** the 56-point achievement is stored as a user-reported result (`terminal_rating_basis=user_report`) with `completion_status=partial_transcript`. The captured excerpt contains several score resets and terminal closures for other run windows at 34.0 and 22.0 points. A matching terminal 56.0-point line for the reported run is not isolated in the captured segment. The later Qwen assistant summary repeats the 56-point claim but is not independent evidence. Accordingly, the entry is not promoted to a fully verified completed run.

This Java mathematics result is separate from the Morse-training run that reached 56 points on 2026-12-22. Scores across the two games must not be merged or compared as one leaderboard.

**Verification quest:** capture one uninterrupted Java run from a fresh start through its final summary, record the exact class/build hash and each question/score event, then reconcile the score counter with the running source. Keep the 56-point report visible in the history while its terminal provenance remains open.

### 12a. Separate mixed-maths observation — Gemini summary only

A separate connected Gemini project-chat summary dated 2026-12-25 reports a mixed mathematics run with **38 as the highest displayed score**, **37/37 multiplication items** and **36 base-conversion items**; it also mentions eight downward score changes in the display.

The original Google Doc and raw console transcript were not directly readable through the browser integration in this session. This record therefore uses `highest_visible_score_points=38`, `completion_status=partial_transcript`, `terminal_rating_basis=not_observed` and `source_match_confidence=secondary_summary_only`. The 37/37 item count is reported by the summary, not independently recalculated from raw lines.

Keep this observation separate from the Qwen user-reported 56-point Java maths claim and from the Morse 56-point run. The available evidence does not establish that these are the same build, session or scoring system.
