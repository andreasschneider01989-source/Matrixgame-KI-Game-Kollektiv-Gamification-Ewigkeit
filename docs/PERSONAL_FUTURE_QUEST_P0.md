# Personal Future Quest P0 — offline data contracts

**Issue:** #122  
**Branch:** `feature/personal-future-quest-p0-offline`  
**Depends on:** Draft PR #121 architecture

## Implemented

- Java 17 data contracts: `DailyState`, `Quest`, `DecisionOption`, `Outcome`, and `Evidence`.
- Explicit human-selected modes: `REGENERATION`, `STANDARD`, `EXPLORATION`.
- Capacity levels `LOW`, `MEDIUM`, `HIGH` cap suggested effort.
- Deterministic `QuestGenerator` returns at most three suggestions and returns none when suggestions are not requested.
- Rest is represented as a valid outcome.
- Suggestions are reversible and never execute or schedule themselves.
- Self-reports are optional context and do not silently override the chosen mode.
- Evidence carries explicit provenance and bounded confidence.

## Privacy boundary

Only synthetic test fixtures are included. There is no free-text reflection field in the public `Outcome` contract. No personal journals, health/medication, finance, contact, or identifiable life-history records are stored here.

## Validation

Compile and run the dependency-free self-test with Java 17:

```bash
javac -encoding UTF-8 -d build/personalquest src/personalquest/PersonalFutureQuest.java tests/personalquest/PersonalFutureQuestSelfTest.java
java -Djava.awt.headless=true -cp build/personalquest matrixgame.personalquest.PersonalFutureQuestSelfTest
```

The module is independent of BoulderDash and has no external dependencies.
