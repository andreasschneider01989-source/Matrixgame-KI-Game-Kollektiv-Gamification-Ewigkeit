# Personal Future Quest P1 — local learning and public contribution

**Track:** feature/personal-future-quest-p1-local-learning  
**Base:** Personal Future Quest P0 offline contracts  
**Runtime:** Java 17+, standard library only

## Goal

P1 adds a small learning loop without turning personal reflection into a public dataset:

1. A human explicitly records an outcome through the existing outcome contract.
2. The optional local store aggregates only five coarse outcome counters.
3. The caller explicitly chooses the file path and when to save or load.
4. A separate public share card contains only reusable template information.

## Local storage contract

QuestLearningStore:
- Has no default storage path; the caller must provide an explicit file.
- Uses Java Properties and an atomic replacement where supported.
- Does not create a missing parent directory.
- Has no network client, background writer, identity field, free-text journal field, or automatic upload.
- Stores only counts for COMPLETED, PARTIAL, DEFERRED, DECLINED, and RESTED.
- Rejects negative counters and unsupported format versions.

The file is private local state. Do not commit it to Git, attach it to a public issue, or upload it automatically. The application must make the chosen path and save action visible to the user.

## Public collaboration contract

PublicShareCard exports a reusable quest template as Markdown:
- template identifier
- category
- generic title
- generic suggested action

It intentionally excludes personal outcomes, personal measurements, identity, dates, and journal text. A person can review the generated Markdown and choose whether to publish it. Generation is not publication.

## Non-goals

- No cloud sync, telemetry, account linking, or automatic publishing.
- No inferred mood, diagnosis, motivation, capacity, or personality score.
- No automatic adaptation of a person's mode.
- No hidden scoring, streak penalty, or shame loop.
- No merging of draft PRs.

## Validation

Run both P0 and P1 tests with Java 17:

```bash
mkdir -p build/personalquest
javac -encoding UTF-8 -d build/personalquest \
  src/matrixgame/personalquest/PersonalFutureQuest.java \
  src/matrixgame/personalquest/QuestLearningStore.java \
  tests/matrixgame/personalquest/PersonalFutureQuestSelfTest.java \
  tests/matrixgame/personalquest/QuestLearningStoreSelfTest.java
java -Djava.awt.headless=true -cp build/personalquest matrixgame.personalquest.PersonalFutureQuestSelfTest
java -Djava.awt.headless=true -cp build/personalquest matrixgame.personalquest.QuestLearningStoreSelfTest
```

All test fixtures are synthetic and temporary.
