# Matrixgame Learning Engine – Quest Index

**Stand:** 2026-12-16  
**Aktiver Entwicklungszweig:** `feature/matrixgame-go-engine-3x3-2026-12-16`  
**Prinzip:** Preserve → Recover → Verify → Improve → Evolve

## Verbundene Module

| Modul | Lernziel | Nachweis / Status |
|---|---|---|
| Morse / Language Loop | Symbole in beide Richtungen codieren und decodieren | 106/109 richtige Antworten (97,25 %) |
| English Micro-Lesson | Satzstellung, Bedeutung und Übersetzung | vorbereitet; nächster kompakter Lernschritt |
| ASCII / Unicode / UTF-8 | Zeichensatz, Codepoint und Bytecodierung unterscheiden | Demonstrator implementiert |
| Boolean Trace / Logic Lab | Zuweisungsfolge, Variablenzustände und Vergleiche | 68/90 richtig (75,6 %); Runde 3: 86,7 % |
| Aussagen-Quest / P-Values | geprüfte Aussagen, Begründungen, Quellen, Bedingungen und adaptive Schwierigkeit | nächster Architektur-Schritt |
| LUMINI Bridge | eigene Zeichen- und Zahlenregeln anschließen | wartet auf Sichtung des aktuellen Original-Quelltexts |
| Matrixgame Go | Gruppen/Freiheiten, Gefangennahme, Flächenwertung, Minimax und Alpha-Beta | 2×2 bis 19×19 parametrisierbar; 54 Tests; Minimax/Alpha-Beta/MaxN; getrennte Schwarz-/Weiß-Profile; 4×4-Zentrumseröffnung; Farbswap-Turnier mit CSV; 2×2 tief vollständig lösbar im 15-s-Test |

## XP-Protokoll

- Vorheriger Lern-/Projektstand: 266 XP.
- Boolean-Training: +95 XP.
- **Dokumentierter Stand: 361 XP.**

XP sind spielerische Projektpunkte, keine psychologische oder klinische Messgröße. Technische Implementierung und automatisierte Tests werden als Projektmeilensteine dokumentiert, nicht als persönliche Spielleistung verbucht.

## Architekturregel

Die Module bleiben eigenständig und werden über gemeinsame Datenformate und Quest-Metadaten verbunden. Bestehende Java-Spiele werden nicht überschrieben. Vor jeder Integration: Original sichern, Quelltext lesen, Verhalten testen und erst dann Adapter ergänzen.

## Nächste Ausbaustufe

1. Variablen-Zuweisungen als nachvollziehbaren State-Trace protokollieren.
2. Boolesche Operatoren `AND`, `OR`, `NOT`, `XOR` ergänzen.
3. Aus kontrollierten Mutationen Viererblöcke mit genau einer wahren Aussage generieren.
4. Jede Aussage mit Evidenztyp, Quelle, Gültigkeitsbedingung und Begründung annotieren.
5. Schwierigkeit adaptiv über ein transparentes Elo-/Mastery-Modell anpassen.
6. Erst nach überprüfter Spezifikation LUMINI an den Sprach- und Encoding-Loop anbinden.

## 7. Strategy and equation modules (16.12.2026)

**Equation-to-Truth Bridge**
- Demonstrates rearrangements of Newton's equation, uniform motion, kinetic energy and Pythagoras.
- Separates algebraic derivation, numerical sample checks, dimensional consistency and model conditions.
- 24/24 sample and dimensional/domain checks passed locally with OpenJDK 21.
- It is a curated verifier, not a general symbolic theorem prover.

**Tic-Tac-Toe / Minimax**
- Swing GUI supports human as X, human as O, AI vs AI and two humans.
- Perfect deterministic Minimax searches the complete standard 3x3 game tree.
- Position analysis lists legal moves, scores and all optimal squares.
- 22 self-test assertions passed locally, including exhaustive human-reply path checks proving the AI cannot be beaten as X or O. The complete game-tree enumeration returns 255,168 terminal game sequences: 131,184 X wins, 77,904 O wins and 46,080 draws.
- Result under optimal play: draw.

## 8. Matrixgame Go / Search Lab (16.12.2026)

**Go Engine + GUI**
- Rectangular board sizes 2×2 through 19×19, configurable Komi, pass, capture, liberties, suicide rejection and positional superko.
- Modes: human-v-human, human-v-AI as either color, and AI-vs-AI.
- The same engine is used by the UI and search agent.

**Minimax and Alpha-Beta**
- Two selectable search modes: plain Minimax and Minimax with Alpha-Beta-Pruning.
- Iterative deepening, configurable depth/time limits, background execution and per-position move-analysis panel.
- Nine numeric evaluation weights plus per-agent central-opening and diagonal-spacing switches. Black and White have independent profiles; presets include center/spacing, connected-defensive and capture-focused strategies.
- Optional opening candidate filters: first 4×4 move restricted to central 2×2; second to the safe diagonal opposite. Each side can enable/disable its own policy switches; filters do not change game legality.
- Candidate move table displays Minimax search values plus one-ply heuristic values and the leading move's feature breakdown.
- 4×4 depth-3 test: first agent chooses within the central 2×2; the second chooses the diagonally opposite central point, for Alpha-Beta and MaxN.
- MaxN carries separate Black/White utility values and lets the side to move maximize its own profile. AI-vs-AI defaults to MaxN; scalar Alpha-Beta/Minimax remain available for comparison.
- Paired tournament runs A as Black / B as White, then swaps colours; per-agent wins, draws, score margin, nodes and search time are recorded. CSV export includes profiles and individual games.
- 35 assertions passed, including centre-vs-corner ordering, connectivity/risk signals, seeded profile repeatability, save/load round trip, and same-depth agreement between Minimax and Alpha-Beta root values.
- 2×2: completed depth 58 with zero heuristic horizon leaves in a 15-second deep-search run. 2×3: reached depth 18 but remained unresolved in the same budget. In 10 seconds, 3×3 reached depth 9 and 4×4 reached depth 6; neither was fully resolved.
- At a 1.5-second budget/depth cap 5 in one environment: 2×2 depth 5; 2×3 depth 5; 3×3 depth 5; 4×4 depth 5; 9×9 depth 2; 19×19 depth 1. These are local observations, not hardware-independent guarantees.

**Known limits**
- The Matrixgame area-control scoring remains a simplified variant, not a full tournament Go ruleset.
- No dead-stone agreement, undo/history UI, exhaustive superko fixture suite, transposition table, fixed-position multi-seed tournament analysis or MCTS yet. Current paired tournament starts each game from an empty board. The initial paired tournament starts each game from an empty board.
- “Fully solved at completed depth” is limited to the tested position and completed iteration; it does not imply larger boards are solved.
- Updated Java source, executable JAR and default weight profile are delivered in the current Eclipse ZIP; README and quest documentation are tracked here. The Java source itself has not yet been committed into this branch.

**XP:** The documented total remains 361 XP until a separate, explicitly scored learning challenge is completed.


**Evaluation Lab (16.12.2026):** The centre preference and connection/isolation ideas are implemented as adjustable hypotheses, not claimed universal Go strategy. Random profiles are reproducible by seed but not trained; the next validation step is a fixed-position head-to-head tournament with alternating colors.


**Independent agent tournament:** Because Black and White can have different utility functions, the overall contest is not a single zero-sum game. At each actual turn, the agent to move runs its own adversarial Minimax/Alpha-Beta search from its own profile. The paired tournament is an empirical policy comparison, not a Nash-equilibrium proof. Maxⁿ/vector-utility search is planned as a separate research mode.


**MaxN and asymmetric agents:** MaxN propagates `(U_black, U_white)` and chooses the child preferred by the player at the current node. It directly models distinct evaluators, but lacks general classical alpha-beta pruning bounds. The paired CSV tournament is an empirical policy comparison, not a Nash-equilibrium proof.
