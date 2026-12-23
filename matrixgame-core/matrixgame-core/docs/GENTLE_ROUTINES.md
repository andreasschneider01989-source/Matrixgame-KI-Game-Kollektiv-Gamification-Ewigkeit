# Sanfte Fokus-Routinen

`matrixgame.planning.GentleRoutineApp` is a small local Swing window for turning one chosen action into a bounded, observable task. It is designed to avoid pressure mechanics:

- no streaks, penalties, sounds, pop-ups, push messages, or automatic contact with other people;
- the timer starts only after the user presses Start, counts upward, and never interrupts;
- Pause, skip, return-to-list, and remove are normal actions;
- the short-step suggestion only selects the shortest open timebox and never starts it;
- estimates are optional; an outcome does not become a personal score;
- forecast updates are manual and preserve their earlier values; skipped tasks are not forecast misses.

Each task can store a context, a small action, a visible finish condition, a category, and a timebox. Its optional probability has the narrowly defined event “the task is marked complete within the timebox.” After completion, the Brier score compares that estimate with the recorded result. It is an ordinary planning forecast, not a medical assessment or a promise of focus, income, health, or happiness.

## Privacy and interaction

Task text is saved under the user's home directory at `.matrixgame/gentle-routines.properties`. The app has no network code and does not send its task text to GitHub. The public source contains only generic examples. Older task lists are not replayed automatically; the user chooses current items manually. There are no medical or medication instructions in the app.

Use `./run-routine.ps1` in Windows PowerShell. Run `./test.ps1` for the core, planner, routine, and physics checks. Closing the window ends the timer without a notification.

## Where this fits

The app focuses on today's next step. `ProjectPlanner` remains the more detailed project-level model with dependencies and acceptance tests. The two are complementary; cross-quest scheduling and automatic forecast calibration remain future work.
