# Research Inbox → Quest Router

**Version:** 1.1.0  
**Snapshot:** 24 December 2026  
**Status:** proposed operating protocol; JSON Schema added at `matrixgame-protocol/research-signal.schema.json`.

## Purpose

Matrixgame should welcome curiosity without turning every interesting video, article, image, message or idea into another active project.

> **Curiosity is free. Commitment is deliberate.**

A new source is an input signal. It is captured, summarized, evaluated, linked to existing knowledge and routed. It becomes active work only when it clearly advances an existing objective or a human explicitly chooses it.

This protocol extends the existing Knowledge Node / Evidence Schema, Collective Improvement Network, Learning Quests and Development Orchestration & Continuity. It does not create a second knowledge engine, compiler, simulation platform or project-management system.

## 1. The lifecycle

```text
OPEN TAB / LINK / IDEA
        |
        v
1. CAPTURE
   URL · title · creator · date · access
        |
        v
2. CONTENT DIGEST
   transcript / description / article / metadata only
        |
        v
3. CLAIM EXTRACTION
   source report · verified fact · interpretation
   model · hypothesis · fiction · creative signal
        |
        v
4. CROSS-LINK
   supports · challenges · extends · analogy · inspires
        |
        v
5. ROUTE
   ACTIVE QUEST / BACKLOG / WATCHLIST / ARCHIVE
        |
        v
6. MICRO-LEARNING
   explain · test · teach · or simply save
```

A missing transcript is not a failure. Record the limit and summarize only what the title, description or independently verified source supports.

## 2. Capture contract

Each source becomes a **ResearchSignal** record using:

- `matrixgame-protocol/research-signal.schema.json`

Required concepts:

- Stable signal ID and capture timestamp.
- Source type, URL, title, creator/publisher, publication date, access status and content availability.
- Primary topic and tags.
- Short summary, why it matters and known limitations.
- Individual claims with epistemic status and evidence links.
- Relations to existing quests, modules or knowledge nodes.
- A routing decision and reason.

Do not store a user's entire private browsing history by default. Preserve only the sources and notes that are intentionally selected for the research archive. Never copy private WhatsApp messages, private documents, personal data or third-party conversations into the public repository. Public source links do not automatically grant rights to republish transcripts, images, music or documents.

## 3. Epistemic labels

A source can contain several different kinds of content. Do not assign one status to an entire video if its claims differ.

| Label | Meaning |
|---|---|
| `SOURCE_REPORT` | A person, organization or video says this; not independently confirmed |
| `INDEPENDENTLY_CORROBORATED` | A relevant independent or primary source supports the claim |
| `INTERPRETATION` | A reasoned reading or synthesis |
| `MODEL` | A simplified representation with explicit assumptions |
| `HYPOTHESIS` | A testable but unconfirmed explanation |
| `SPECULATION` | A possible future or causal story without sufficient evidence |
| `FICTION_SCENARIO` | A deliberately fictional or hypothetical narrative |
| `CREATIVE_SIGNAL` | Aesthetic, musical or motivational inspiration—not a factual claim |
| `OPEN` | Not enough evidence or access to decide |

The claim-level status is separate from software status such as PLANNED, PROTOTYPE, IMPLEMENTED, TESTED or VERIFIED.

## 4. Cross-link relations

Every connection should state what kind of relation it is:

- **SUPPORTS:** evidence or a result supports a defined claim.
- **CHALLENGES:** a source or counterexample raises a problem for a claim.
- **EXTENDS:** a new detail adds to an existing model or quest.
- **ANALOGY_ONLY:** a structural resemblance that does not establish physical equivalence.
- **INSPIRES:** a creative or educational idea for a later activity.
- **DUPLICATES:** the same topic already exists; merge references rather than duplicate work.
- **CONTEXT_FOR:** background useful for interpretation, but not a direct test.

This is important for cross-domain thinking. Biological neurons, LLM agents, a city utility network and a Go-playing agent can all be described as systems with states, inputs, outputs and feedback, but they are not the same mechanism.

## 5. Routing rules

### ACTIVE_QUEST

Use only when the new source changes a current acceptance criterion, provides a needed data point, unblocks an implementation, or supplies a specific test for an existing active quest.

### BACKLOG

Use when the idea is valuable and actionable but should not interrupt the current priority sequence.

### WATCHLIST

Use when the subject is interesting but the source is weak, incomplete, speculative, inaccessible or not yet connected to a reproducible question.

### ARCHIVE

Use for duplicates, low-relevance material or sources whose useful content is already represented elsewhere. Archiving is not a judgment that a person should not be interested in the subject.

### New-project gate

A new repository or parallel project is not created merely because a new subject is interesting. First ask:

1. Can an existing module or knowledge node be extended?
2. Is there a distinct user need or research question?
3. Is there a small, testable deliverable?
4. Is there time, ownership and maintenance capacity?
5. Does the new scope conflict with current priorities?

Unless there is a clear reason to separate it, keep the work as a source record, backlog item or micro-quest inside the existing repository.

## 6. Work-in-progress limits

- Keep the existing P0/P1 engineering sequence in `DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md`.
- One primary implementation quest at a time.
- At most one optional small side quest, and only if it does not block the primary quest.
- The Research Inbox can contain many ideas; the active queue should remain small.
- Do not merge unrelated domains into a single code module simply because they share vocabulary.
- A pause, a saved note or an incomplete quest has no penalty.

The dated priority document is the operational source of truth. Always inspect current issue and pull-request state before coding.

## 7. The standard audio digest

For a new batch of interesting YouTube tabs, produce a compact spoken report in this order:

1. **What is the source actually about?** Use transcript or description when available.
2. **What is established, reported, hypothetical or merely aesthetic?**
3. **What is the strongest cross-domain connection?**
4. **Which existing Matrixgame quest or module can use it?**
5. **What is the smallest useful next action—or why should it remain in the watchlist?**

Do not repeat whole transcripts. Do not overstate what was watched or accessed. If a page is unavailable, say so.

## 8. Surprise triggers

A new micro-quest may be suggested when one of the following occurs:

- A new source offers a concrete, testable prediction for an existing model.
- Two sources provide independent evidence for the same claim.
- A counterexample reveals a hidden assumption.
- A new tool or dataset can directly improve an active deliverable.
- A visual or musical idea can improve an existing learning interaction.
- An external contributor offers a reproducible test or useful review.

A trigger creates a **proposal**, not automatic code, publication, a message to another person or a new project. Human review remains necessary for public changes and consequential actions.

This workflow runs when a session or an explicitly configured automation processes new signals; it does not monitor tabs or work continuously in the background on its own.

## 9. Current Matrixgame routing

- Gravity / cosmology connections → existing Gravity Lab #269 and Formal Methods Bridge #271.
- Information integrity / source provenance → existing Knowledge Node schema, Causal State Engine and Collective Improvement Network.
- AI agents / autonomy / oversight → existing AI collaboration and Guardian / governance work.
- Urban infrastructure / resilience → existing WorldSnapshot, causal graph and Second Earth / Earth-systems concepts.
- Music / generative creativity → creative-learning references and provenance/licensing records; no new music-generation project yet.
- Positive-sum cooperation → existing CIN and responsible gamification principles.
- Go, Minimax, Maxⁿ and Sudoku → Strategy Lab #270; keep search games separate from constraint-solving puzzles.

## 10. Acceptance criteria

The Research Inbox is useful when:

- A source can be captured without starting a project.
- A future session can recover its title, URL, date, summary and limitations.
- Claims are distinguishable from interpretations and fiction.
- Links point to existing knowledge nodes or quests where appropriate.
- The router can park interesting but non-urgent material without losing it.
- Active development priorities do not expand just because the inbox grows.
- Another contributor can understand why a source was linked to a quest.

**Success is not the number of sources collected. Success is the number of useful, correctly routed insights that lower the cost of the next verified step.**


## 11. Historical archive re-entry and knowledge regeneration

### Purpose

Older conversations, research notes, code fragments and saved documents may contain useful ideas that were not yet connected to a test, a current module or a learning quest. This section defines a controlled way to revisit such material without treating age, repetition or enthusiasm as evidence of correctness.

The archive is a **source pool**, not an instruction queue. Its contents become useful again when a current question, new evidence, an unblocked task or an explicit human choice makes a connection relevant.

### Two distinct storage layers

1. **Private source inventory**
   - Records where an original item lives (for example, an authorized personal library, an exported conversation or a private workspace), its approximate date, origin system, author/creator, format and access limitations.
   - Keeps the original unchanged and private.
   - May contain personal planning material that must never be copied into the public repository.
   - Is not automatically synchronized from ChatGPT, Gemini, Claude or other providers. A source must actually be available through an authorized connector, uploaded file or user-provided export.

2. **Public ResearchSignal derivative**
   - Uses the existing ResearchSignal schema only for a deliberately selected, shareable derivative.
   - Contains a concise summary, claim-level statuses, source links where permitted, limitations and relations to existing Matrixgame work.
   - Excludes private conversation dumps, credentials, personal contact details, private health/legal/financial material and confidential third-party content.
   - A public URL is not permission to republish the source's full text, images, audio or dataset.

Never turn a private source inventory into a public index by copying filenames or paths wholesale. Public records should identify the reusable insight, not expose the private archive structure.

### Re-entry steps

For each review batch, process at most three selected source items:

1. **Select** — Choose an item because it answers a current question, relates to an existing quest, contains a potentially reusable method, or was explicitly nominated by the user. Do not scan every archive merely because access exists.
2. **Locate and identify** — Record the exact source location, origin system, date when known, creator, access status and whether the complete content was actually read.
3. **Preserve provenance** — Keep the original unchanged. Record the derived note's source pointer, capture date, transformation/version and any unavailable sections. Do not fabricate missing context.
4. **Apply a privacy and rights gate** — Keep private user material in private storage. Exclude credentials and confidential third-party information. Obtain appropriate permission before redistributing copyrighted or third-party material. Publish only a sanitized, reusable derivative.
5. **Extract atomic claims and artifacts** — Separate factual claims, reported statements, interpretations, models, hypotheses, open questions, fiction, code, equations and learning explanations. A long conversation may contain several different statuses.
6. **Check for duplication and contradiction** — Search existing Knowledge Nodes, ResearchSignals, quests, issues and modules. Use the existing relation vocabulary (SUPPORTS, CHALLENGES, EXTENDS, ANALOGY_ONLY, INSPIRES, DUPLICATES, CONTEXT_FOR). Preserve disagreements; do not merge incompatible claims into a false consensus.
7. **Route to existing work** — Prefer an existing Knowledge Node, Learning Quest, module, issue, backlog item, watchlist or archive record. Create a new project only after the existing new-project gate is passed.
8. **Choose one small next action** — Examples: verify a source, reproduce a calculation, add a unit test, translate a short explanation, improve a worked example or record why the idea remains OPEN.
9. **Review and record** — A human reviews public-facing or consequential conclusions. Record what was actually inspected, changed and tested; distinguish a proposal from an implementation and a successful test from scientific validation.

### Privacy classification

Use these working labels in the private inventory; they do not replace applicable law or platform permissions:

| Label | Handling |
|---|---|
| PUBLIC_SOURCE | May be linked and summarized within source rights; republishing still requires permission |
| USER_PRIVATE | Keep original and identifying details private; share only an intentionally approved, sanitized insight |
| THIRD_PARTY_PRIVATE | Do not copy or publish without the relevant person's authorization |
| SENSITIVE_OR_RESTRICTED | Keep out of public artifacts; use only when necessary and authorized for the private task |
| SYNTHETIC_EXAMPLE | Safe test data with no real person's private information |

If classification is uncertain, keep the item private and mark the public derivative OPEN until reviewed. Do not infer consent from the fact that a document exists in a connected account.

### Regeneration triggers

A saved insight may be reconsidered when:

- A current issue or pull request becomes unblocked.
- A new independent source supports or challenges an earlier claim.
- A test, simulation or real-world observation exposes a missing assumption.
- A contributor asks for the rationale or history behind an existing module.
- A source becomes relevant to a user's current learning or planning goal.
- A user explicitly asks to revisit a past conversation or document.

A trigger creates a review proposal, not an automatic code change, public post, message, merge or external action. A scheduled review may remind a person to run this process; it does not imply continuous monitoring or autonomous access to every archive.

### Evidence and outcome measures

Evaluate the process by useful outcomes rather than archive size:

- **Provenance completeness:** selected records with a recoverable source, date/status and access note.
- **Routing quality:** records linked to an appropriate existing node/quest or explicitly parked with a reason.
- **Reproduction rate:** calculations, code or claims that can be independently checked.
- **Duplicate reduction:** repeated ideas consolidated without losing distinct evidence or authorship.
- **Retrieval cost:** whether a later contributor can find the rationale and next step faster.
- **Downstream reuse:** verified tests, clearer explanations, translations or improvements produced from a recovered insight.

Report denominators, time periods and missing data. These are workflow metrics, not measures of a person's intelligence, worth or future success. Do not assign arbitrary probabilities to the value or truth of an archive item.

### Small operating rule

```text
SELECT → IDENTIFY → PRESERVE → PRIVACY/RIGHTS CHECK
       → EXTRACT → CROSS-LINK → ROUTE → ONE NEXT ACTION
       → HUMAN REVIEW → RECORD OUTCOME
```

The archive may grow without enlarging the active queue. Keep the existing limit of one primary implementation quest and at most one optional side quest. The P0/P1 engineering sequence in Development Orchestration & Continuity remains unchanged. This archive-re-entry section is documentation guidance only; schema fixtures and automation should be added when the existing Research Inbox issue #273 reaches its stated checkpoint.
