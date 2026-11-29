# Personal Future Quest — adaptive, privacy-first architecture

**Issue:** #121  
**Status:** Exploratory design; no personal records are stored here.

## 1. Purpose

The Personal Future Quest is a human-controlled support system for making the next useful step easier to see and easier to take. It connects short-term actions with longer-term goals while allowing capacity, uncertainty, setbacks, and changing priorities to be represented honestly.

It is not a deterministic prediction of a person's future, a clinical instrument, or a productivity scoreboard. Its purpose is to improve the quality of reflection and decisions, not to take ownership of them.

## 2. Design principles

1. **Agency first:** the person chooses priorities, accepts or rejects suggestions, and can pause the system.
2. **Capacity-aware:** plans adapt to the day that actually exists, not an idealized schedule.
3. **Small visible progress:** prefer a concrete next action that can be completed and recognized.
4. **Recovery counts:** rest, stabilization, and reducing overload can be valid outcomes.
5. **No shame loop:** missed quests are information about fit, friction, or changing conditions—not moral failure.
6. **Evidence before claims:** distinguish observations, interpretations, hypotheses, and verified outcomes.
7. **Reversible planning:** suggestions are drafts; changing a plan must not erase the history of why it changed.
8. **Collective benefit:** reusable tools should support cooperation and wellbeing without sacrificing individual consent or privacy.

## 3. State model

A DailyState is a lightweight snapshot, not a permanent identity.

Suggested self-reflection dimensions:
- `wellbeing`
- `competence`
- `connection`
- `selfEfficacy`
- `resources`

Values may be optional self-reported indicators (for example, 0–1 or a short qualitative label). They are not objective measurements, diagnoses, or a single combined score. A person may skip any dimension.

Operating modes:
- `REGENERATION`: reduce demands; prioritize recovery and one stabilizing action if wanted.
- `STANDARD`: maintain a manageable balance of obligations and meaningful progress.
- `EXPLORATION`: allow a bounded experiment, learning task, or creative challenge.

Mode selection belongs to the person. The system may suggest a mode with reasons and uncertainty, but must not silently switch it.

## 4. Quest and decision records

A small implementation can use these conceptual records:

| Record | Purpose |
|---|---|
| `DailyState` | Current mode, optional self-reflection, capacity, constraints |
| `Quest` | One outcome, smallest next action, estimated effort, expiry/review |
| `DecisionOption` | Alternatives, expected benefits, costs, risks, uncertainty |
| `Outcome` | What actually happened, including partial completion or no action |
| `Reflection` | What helped, what created friction, what should change |
| `Evidence` | Source, timestamp, confidence, and whether a claim was verified |
| `Review` | Weekly pattern review and user-approved adjustments |

Every recommendation should expose:
- why it is being suggested;
- what evidence supports it;
- what is uncertain or unknown;
- the smallest reversible next step;
- how to decline, defer, or resize it.

## 5. Adaptive loop

```text
OBSERVE (only with permission)
  -> DISTINGUISH FACT / INTERPRETATION / HYPOTHESIS
  -> SELECT MODE (human choice)
  -> GENERATE A FEW SMALL QUESTS
  -> USER CHOOSES ONE OR NONE
  -> ACT / REST / DEFER
  -> RECORD OUTCOME (including no-op)
  -> REFLECT ON FRICTION AND BENEFIT
  -> STORE APPROVED, REUSABLE LEARNING
  -> REVIEW AND ADJUST
```

A useful default rhythm is:

**Stabilize → Connect → Create → Reflect**

- Stabilize: make the next hour or day more manageable.
- Connect: maintain one useful human or information connection.
- Create: make a small piece of progress on a chosen project or skill.
- Reflect: keep only the learning that will help the next decision.

This is a flexible sequence, not a mandatory daily checklist. In a low-capacity period, one stabilizing action—or choosing to rest—can be enough.

## 6. Future modelling without false certainty

The system should model scenarios, not declare a fixed future.

For each option, record:
- intended outcome;
- assumptions and dependencies;
- likely benefit and possible cost;
- confidence / uncertainty;
- reversibility;
- an early indicator that would show whether the plan is helping;
- a review date or stopping condition.

Use simple scenario classes such as `BASELINE`, `UPSIDE`, and `DOWNSIDE`. Update them from observed outcomes rather than inventing precision. Do not infer a person's motivation, health, or intent from a single data point.

## 7. Privacy and data boundaries

This repository is public-facing engineering documentation. It may contain:
- generic schemas and interfaces;
- synthetic test data;
- non-identifying examples;
- software, tests, and design decisions.

It must not contain:
- personal journals or identifiable life history;
- health, diagnosis, medication, or treatment details;
- financial account or debt details;
- private contact information or correspondence;
- personal daily scores or raw self-reflection logs.

Personal records belong in a user-controlled private location, if and when the user explicitly chooses one. Export, sharing, connector access, and real-world actions require explicit approval. The system must never publish private data to GitHub by default.

## 8. Suggested technical boundaries

Keep the first implementation independent from the BoulderDash runtime:
- `DailyState` and `Quest` are plain data records.
- `QuestGenerator` proposes options but does not execute them.
- `DecisionLog` stores user-approved decisions and outcomes.
- `EvidenceStore` keeps provenance and uncertainty.
- `ReviewEngine` identifies recurring friction and helpful patterns.
- `PrivacyPolicy` controls what can be exported or synchronized.

Later, these contracts can connect to Matrixgame agents and simulation experiments through explicit adapters. A simulated agent's utility function must not be treated as a substitute for the person's own values.

## 9. First implementation sequence

1. Define language-neutral JSON examples for DailyState, Quest, DecisionOption, Outcome, and Evidence using synthetic data only.
2. Add validation for required fields, allowed modes, provenance, and explicit consent flags.
3. Build a deterministic, offline QuestGenerator that returns at most three suggestions and always permits an empty result.
4. Add a weekly review that summarizes patterns without ranking the person.
5. Add private export/import only after a clear user-controlled storage location and deletion process exist.
6. Evaluate usefulness through user feedback and observable friction reduction—not through engagement time or streak pressure.

## 10. Success criteria

- The next useful action becomes clearer and smaller.
- Plans adapt when capacity or circumstances change.
- The person retains control and can decline suggestions without penalty.
- Decisions and learning can be revisited without losing provenance.
- Private information stays private.
- The system supports wellbeing, competence, connection, self-efficacy, and resources without reducing a life to one number.

**Guiding rule:** the game should make life better outside the game. If an interaction increases pressure, dependence, or confusion, redesign the interaction.
