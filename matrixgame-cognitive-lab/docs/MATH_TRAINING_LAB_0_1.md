# Mathematics Workshop v0.1 — design and didactic contract

**Status:** Implemented prototype in the Cognitive Lab branch  
**Runtime:** Java 17+, Swing, no external dependencies  
**Storage:** Local-only; explicit save action

## Learning loop

1. Choose a skill family or accept the suggested focus.
2. Solve one short task without a forced timer.
3. Receive immediate correctness feedback and a concise worked explanation.
4. Retry with a new task at a difficulty selected from recent skill-specific performance.
5. Export no personal history by default; local save is an explicit action.

Correct answers award +2 XP. Incorrect answers never subtract earned XP. Four recent answers with at least 80% accuracy can raise difficulty by one step; four with at most 40% can lower it by one step. The adaptation is a convenience heuristic, not a validated psychometric model.

## Task families

| Family | Core operation | Didactic guardrail |
|---|---|---|
| Division | Exact integer division | Encourage place-value decomposition and estimation checks |
| Fractions | Fraction ↔ decimal | Accept an exact fraction or decimal within an explicit tolerance |
| Number bases | Decimal to bases 2, 8, 9, 10, 16 | Teach repeated division and reverse conversion |
| Page addressing | Minimum index bits | Use ceil(log2(N)), including non-powers of two |
| Memory capacity | Pages × page size | State byte addressing and offset-bit interpretation |
| Powers and roots | Integer powers, reciprocal powers, perfect roots | Explain negative exponents and real-domain restrictions |
| GCD / LCM | Euclidean algorithm and product relation | Show the relation kgV(a,b)=a×b/ggT(a,b) |
| Kinematics | Signed displacement | Distinguish signed displacement from non-negative travelled distance |
| Disk capacity | Simplified CHS-style model | State the two-surface-per-platter assumption |

## Mathematical invariants

- Address bits: for N ≥ 1, return the smallest b ≥ 0 for which 2^b ≥ N.
- Byte-addressed page memory: total bytes = page count × 2^(offset bits).
- Classic teaching disk geometry: capacity = platters × 2 surfaces × cylinders × sectors per track × bytes per sector.
- Signed motion: Δx = v×t; distance travelled = |Δx| for constant one-dimensional velocity and non-negative elapsed time.
- Fraction grading: numeric answers are checked using a task-specific tolerance; exact a/b input is parsed as a rational value before comparison.
- Text answers are whitespace-normalized and case-insensitive, which is useful for hexadecimal digits.

## Privacy and collective play

High scores are stored under the local user's home directory only after clicking the save button. The app does not upload data. Collective competition is deliberately a later opt-in feature: use an export/import schema with consent, alias selection, minimal aggregate fields, and a clear deletion route. Do not copy raw individual answer histories into a public repository.

## Verification

The dependency-free test class checks:
- known correction cases for 778 ÷ 2 and 7/6;
- base conversion 38₁₀ = 42₉;
- page-bit and page-capacity formulas;
- two-surface disk-capacity examples;
- signed negative displacement;
- deterministic generation across all skill families;
- adaptive difficulty and non-punitive XP;
- invalid inputs and unanswered items.

The tests establish that the implementation follows its declared contract. They do not establish broad cognitive transfer or professional aptitude.
