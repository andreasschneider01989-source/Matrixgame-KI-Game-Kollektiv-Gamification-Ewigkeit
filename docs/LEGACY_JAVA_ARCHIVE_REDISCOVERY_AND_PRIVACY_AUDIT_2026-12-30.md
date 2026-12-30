# Legacy Java Archive — Rediscovery, Reuse and Privacy Audit

**Snapshot:** 30 December 2026  
**Source repository:** https://github.com/AndreasSchneider89/meine-java-projekte  
**Status:** Partial source-based audit. Several ZIP/JAR artifacts remain unextracted and are not represented as fully reviewed.

## Executive findings

The old repository is still present, **public**, and **not archived**. It is not a missing or private repository. The public default branch is \`main\`; the GitHub API reported 24 commits, with the newest visible commit dated 18 October 2025. The repository root contains a \`CC0-1.0\` license. This is a useful open-source foundation, subject to third-party provenance, dependency and privacy review.

The discoverability problem is different from repository existence:

- The README is an early free-form project note, not a current contributor guide or searchable project catalogue.
- Several important projects are stored only as ZIP/JAR uploads. Their internal class names, methods, tests, and dependencies are consequently not visible through ordinary repository code search.
- The README still directs users to download the ACM library separately and manually add it to Eclipse.
- The repository contains no modern build/test workflow or stable per-project entry points in its root README.
- The public repository page showed zero stars and zero forks at the time of this review. This is a reach/discovery observation, not a judgement of technical value.

The highest-value recovery paths are:

1. Gravity / mass-point / particle simulation.
2. LUMINI, Morse, number systems and gamified language training.
3. Ecological evolution: plants, animals, hunters and reproduction.
4. Multi-dimensional game experiments (including the stated 4D goal).
5. Fractal rendering and mathematical/computational experiments.
6. Collective gravity-game and serious-learning-game packages.

A privacy issue also requires attention before promoting or mirroring the archive: at least one publicly accessible LUMINI source text contains sensitive personal identifiers and account-related commentary in source comments. **No values or private document links are reproduced in this report.** The current file and Git history need a reviewed privacy-remediation plan. See Matrixgame issue #282.

## 1. Repository facts and limits of this review

### 1.1 Verified public metadata

- Repository: \`AndreasSchneider89/meine-java-projekte\`
- Visibility: public
- Archived: false
- Default branch: \`main\`
- Branches returned by the repository branch search: \`main\`
- Visible commit count: 24
- Newest visible commit in the returned history: 18 October 2025
- Root licence file: Creative Commons CC0 1.0 Universal
- Connected GitHub integration: read access only to this old repository; no write permission was returned.

The visible history does not establish whether an account was compromised. It shows a sequence of commits attributed to the old GitHub username, with the most recent visible repository change in October 2025. Commit metadata alone cannot identify who physically controlled a device or establish an account-takeover event.

### 1.2 Root inventory

The GitHub contents API returned these 18 top-level entries:

| Entry | Type | Size / note | Initial interpretation |
|---|---|---:|---|
| \`Evolution3.zip\` | ZIP | ~70 KB | Evolution / simulation archive; not yet extracted |
| \`EvolutionSave/\` | source tree | direct Java source and compiled classes | Plant, animal, hunter, gravity and game experiments |
| \`GravityMaterieSimulator16122021.zip\` | ZIP | ~245 KB | Earlier gravity / matter simulator |
| \`GravitySim25-04-2023.zip\` | ZIP | ~331 KB | Later gravity simulator; separately reverse-engineered |
| \`JavaLuminiTranslatertrainingBasisUpdate13102025.txt\` | Java source text | ~41 KB | LUMINI translation, number bases, Morse and training |
| \`JavaProgrammeBeiErschaffungUndErforschungDerAllgemeinenSprache.zip\` | ZIP | ~93 KB | Historical language-creation programs; not yet extracted |
| \`JavaProgrammeBeiErschaffungUndErforschungDerAllgemeinenSprache2.zip\` | ZIP | ~318 KB | Later language-creation archive; not yet extracted |
| \`KollektiverGravitySimSpielDerEwigkeit.zip\` | ZIP | ~160 KB | Collective gravity-game package; not yet extracted |
| \`KreisGravitationSim16_12But.jar\` | JAR | ~460 KB | Historical demo; not executed |
| \`LICENSE\` | text | CC0-1.0 | Root reuse licence statement |
| \`LernprogrammeGamifizierungSeriosGames.zip\` | ZIP | ~350 KB | Serious games / learning programmes; not yet extracted |
| \`LuminiKIGAME18102025UpdateNeueEpocheChatGPTQwenJavaCode.zip\` | ZIP | ~426 KB | Later LUMINI / AI-game iteration; not yet extracted |
| \`LuminiMorseTrainerJavaCode.txt\` | Java source text | ~38 KB | LUMINI / Morse trainer |
| \`Mandelbrotmenge.zip\` | ZIP | ~21 KB | Mandelbrot renderer; not yet extracted |
| \`MatheFürInformatiker.zip\` | ZIP | ~16 KB | Mathematics for computer science; not yet extracted |
| \`NeueÄthertheorie.zip\` | ZIP | ~19 KB | Historical hypothesis material; not yet extracted |
| \`README.md\` | Markdown | ~3 KB | Historical project overview |
| \`Speedpow.zip\` | ZIP | ~5 KB | Integer division / arithmetic experiment; not yet extracted |
| \`VierD10.zip\` | ZIP | ~168 KB | Four-dimensional game experiment; not yet extracted |

The table is an inventory, not a claim that every archive has been audited.

### 1.3 Direct source tree found under EvolutionSave

The following source files are directly accessible without unpacking a ZIP:

**\`EvolutionSave/src/e1\`**
- \`Jaeger.java\`
- \`LivingEntity.java\`
- \`PflanzenSimmulation3.java\`
- \`PflanzenSimmulation4.java\`
- \`Plant.java\`
- \`Tier.java\`

**\`EvolutionSave/src/myDemos\`**
- \`AllDemo1.java\`
- \`AllDemoZahlenbuttonsEntsrrukten.java\`
- \`ButtonStruktur.java\`
- \`ButtonStrukturSwichButten.java\`
- \`FightKugeln.java\`
- \`KreisPunkt.java\`
- \`MassekugelnReloaded.java\`
- \`PaintGrapghicsDemo.java\`
- \`Zero.java\`

Compiled classes exist under \`EvolutionSave/bin\`. Source files are the preferred recovery material; compiled binaries are useful only as comparison artifacts and must not replace source-level tests.

## 2. First technical audit of the accessible source

### 2.1 Gravity and mass-point simulations

The repository contains at least three stages of gravity work:

- 2021 archive and demo JAR;
- direct source in \`EvolutionSave/src/myDemos\`;
- the April 2023 archive, already documented by the companion Legacy GravitySim reverse-engineering report.

The direct \`KreisPunkt.java\` source has an early gravity helper whose denominator is not a squared Euclidean distance: it combines the X term with a product of the Y- and Z-square terms. That is a concrete implementation defect, not a novel force law. A second method uses mass divided by squared distance, then multiplies by the displacement vector; that produces a vector whose magnitude scales as inverse distance rather than inverse-square distance. These methods should be retained as historical code fixtures, not used as a canonical Newtonian reference.

The \`MassekugelnReloaded.java\` and \`FightKugeln.java\` files contain multiple historical interaction methods, several stochastic pair-selection variants, mass-weighted update calculations, rendering and GUI control code. Their size (about 1,281 and 1,403 lines respectively) and repeated methods make them valuable reverse-engineering candidates. They should be mapped method-by-method before any port. In particular:
- random pair selection and full all-pairs traversal must be treated as different algorithms;
- loop variables modified inside nested loops need control-flow review;
- mass ratios, zero/near-zero distance handling and update ordering need tests;
- random sources, iteration limits and wall-clock loops need explicit run manifests;
- visual outcomes must not be used as evidence of force-law correctness.

**Routing:** continue using existing Gravity Lab #269 and legacy GravitySim task #353. The 2021 archive already has a recovery issue (#28). Do not create a third solver.

### 2.2 Evolution / ecology simulation

\`PflanzenSimmulation3.java\` and \`PflanzenSimmulation4.java\` provide a small ecological simulation skeleton. The later file has separate operations for:
- plant and animal growth;
- hunger / mortality;
- target selection and movement;
- hunting;
- reproduction;
- collision / free-space checks;
- drawing.

This is an early but meaningful basis for a Matrixgame ecology quest. It can be modernised into an explicit population-state model with resource budgets, deterministic seed, tick clock, event log and measurable survival/reproduction outcomes.

Initial code risks visible from the source:
- the run loop uses an unbounded \`while(true)\` path without an explicit pacing or cancellation contract;
- many stochastic decisions use \`Math.random()\`, so a run is not reproducible from a recorded seed;
- removing list elements while iterating forward can skip the next element after a removal;
- model updates and drawing are tightly coupled;
- growth and reproduction thresholds are hard-coded rather than collected into a versioned parameter set.

The right direction is not to discard the prototype, but to separate \`EcologyState\`, \`EcologyStepper\`, \`ScenarioConfig\`, \`RunManifest\` and a read-only Canvas projection. This belongs under the existing Evolution Lab issue #274, not a new game engine.

### 2.3 LUMINI / Morse / number-system work

The two direct text files expose a substantial earlier LUMINI codebase:
- \`LuminiTranslateTrainingBasis\` (created in October 2025);
- \`LuminiTranslateTraining280926MorseBasis\`.

They contain:
- character-to-code and code-to-character maps;
- configurable character sets;
- base-N and custom LUMINI numeral conversion;
- Morse conversion;
- hexadecimal and binary representations of doubles;
- forward and reverse translation;
- training rounds and word lists;
- motivation-point counters and configurable quest counts.

This is a valuable historical ancestor of the current LUMINI language/learning work. The core ideas to preserve are configurable alphabets, reversible mappings, number-base representations, Morse as an alternate encoding, and practice quests.

Important hardening tasks before reuse:
1. \`initLumLetters\` writes into a \`HashMap\` without detecting duplicate character assignments. Repeated or overlapping character sets silently overwrite earlier mappings.
2. The reverse map is also a \`HashMap\`; if two characters receive the same code, one reverse mapping silently overwrites the other.
3. \`toLumini\` silently skips unsupported characters. A lossless language tool should report unknown symbols or preserve them explicitly.
4. The binary/Morse transformations need round-trip tests. The encode and decode paths must agree for all supported symbols and separators.
5. Base-N functions need validated bases, boundary tests, negative values, overflow handling and explicit integer-vs-fraction semantics.
6. The training list uses a numeric level to select entries from a finite array; bounds and non-integer levels need validation.
7. The source imports ACM \`DialogProgram\`, coupling language/model logic to an optional GUI library.

Modernisation path:
- move character/code rules into a versioned, serialisable \`AlphabetSpec\`;
- assign stable symbol IDs and provenance;
- validate uniqueness and reversibility at load time;
- implement pure encode/decode functions without ACM;
- add golden test vectors and property-based round-trip tests;
- expose the trainer through the existing LUMINI/QuestSystem;
- keep legacy character tables as versioned data, not duplicated static Java declarations.

**Routing:** reuse existing LUMINI compiler/engine issue #22 and the current LUMINI Model IR / Knowledge Node structures. Do not create a parallel language compiler or quest system.

### 2.4 Four-dimensional experiment

The root README explicitly states a historical goal of learning Java game development and ultimately creating a game with four spatial dimensions. The corresponding \`VierD10.zip\` exists but has not yet been extracted.

The promising scientific-software route is a typed \`Vec4\` model, explicit 4D rotations / projections, test fixtures for orthogonality and norm preservation, and separate rendering transforms (4D → 3D → 2D). A 4D visual projection is not a claim that physical space has four spatial dimensions. Reuse the current dimensional geometry contract in #272.

### 2.5 Mandelbrot and mathematical experiments

- \`Mandelbrotmenge.zip\` is a small potential source for complex-plane iteration, escape-time colouring, precision and deep-zoom benchmarks. It could contribute to Canvas camera, GPU/CPU rendering comparisons and educational complex-number quests.
- \`MatheFürInformatiker.zip\` is a possible source for discrete maths / computer-science foundations. It has not yet been extracted.
- \`Speedpow.zip\` is described in the README as an experiment about integer division, multiplication and exponentiation. The README's language of integer division being mathematically wrong needs correction: integer division is a language-defined operation that returns an integer quotient (in Java, truncating toward zero). That is distinct from real-number division. For example, Java's \`3 / 5\` with integer operands returns \`0\`; \`3.0 / 5\` evaluates in floating point and returns \`0.6\`. Multiplication or exponentiation algorithms do not explain this type rule. Any alternative arithmetic algorithm in the ZIP must be tested for correctness, termination, complexity and overflow before drawing conclusions.
- \`NeueÄthertheorie.zip\` is a historical hypothesis archive. Its content must be inventoried and classified as definition, analogy, mathematical model, hypothesis or empirical claim. No proposed medium or ether-like mechanism should be promoted to FACT without explicit equations, differential predictions and independent evidence.

### 2.6 Collective gravity game and serious learning games

\`KollektiverGravitySimSpielDerEwigkeit.zip\`, \`LernprogrammeGamifizierungSeriosGames.zip\`, the two general-language archives and the later LUMINI AI-game archive are promising integration sources, but their contents are **not yet audited**.

Their filenames alone are not sufficient evidence for implementation detail. The next archive-inspection pass should:
1. record SHA-256;
2. list all entries before extraction;
3. inspect project metadata and dependencies;
4. identify source, tests, binary files and personal data;
5. map concepts and quests to existing Matrixgame issues;
6. run no JAR or executable until provenance and dependency review is complete.

## 3. ACM portability and project build strategy

ACM appears in the README setup instructions and in the directly accessible gravity, ecology and LUMINI source. In the 2021 README the user is told to download the ACM Java library and add it manually before running \`MassekugelnReloaded4\`.

This is a genuine onboarding barrier for other contributors:
- a classpath reference to a locally downloaded JAR is not a reproducible dependency declaration;
- a missing or moved JAR can make an otherwise public project impossible to build;
- model, algorithm and language code should not require a graphics library;
- a GUI demo should be a separate optional module with a documented dependency and launch command.

Recommended migration:
1. preserve the original source archive and original JAR as immutable historical references;
2. extract pure Java model and algorithm classes first;
3. add headless tests that do not load ACM;
4. port the GUI to existing Swing/AWT/Infinity Canvas facilities;
5. if a remaining legacy ACM demo is retained, pin the exact dependency and version in build metadata rather than relying on a local path;
6. run a clean-checkout build on CI.

No historical JAR was executed during this audit.

## 4. Privacy and source-account hygiene

A public LUMINI source text contains sensitive personal identifiers and account-related narrative in comments. This report does not reproduce the values, contact information or private document URLs.

Required steps:
- inspect the current public file and determine which comments must be removed or replaced with neutral author/provenance metadata;
- review linked cloud documents and their sharing permissions directly from the owner's authenticated account;
- check Git history, tags, forks, release assets, downloaded archives and CI logs;
- distinguish public profile information from high-risk identity, financial or authentication material;
- decide whether repository history must be rewritten, noting that an ordinary edit does not erase prior commits or third-party copies;
- make backups before any rewrite and obtain explicit owner approval;
- use a separate private record for detailed exposure evidence; public issues should contain only a high-level finding and remediation status.

This is routed through existing Matrixgame privacy task #282. No account credentials, recovery codes, ID-document data or financial values belong in a public quest, issue or AI context.

## 5. Discoverability diagnosis

The repository was publicly reachable at the time of review. The weak discoverability is better explained by packaging and metadata than by absence:
- one large, narrative README instead of a short catalogue;
- no per-project README with purpose, status, screenshots, build command and dependency list;
- binary ZIP uploads that ordinary code search cannot inspect as source;
- no topic tags, releases, CI checks or issue templates in the reviewed root view;
- external links embedded in the README rather than mirrored as a structured source register;
- historical source names and German/English spelling variants that make search less predictable.

A new landing page in the current Matrixgame repository can make the archive easier to find without editing the old repository. Each project entry should include:
- stable project ID;
- exact original filename and immutable source URL;
- original commit/date and SHA-256 when downloaded;
- short purpose statement;
- source / dependency / licence status;
- review status (not inspected / inventoried / compiled / tested / migrated);
- linked Matrixgame issue and replacement project if any.

## 6. Account-access and Instagram history: evidence boundary

This repository can establish that historical technical and personal commentary exists in the source files. It cannot establish how an Instagram or GitHub account was accessed, whether an attacker used a specific message, or who operated an account.

The account-access narrative in a source comment is a contemporaneous user statement and hypothesis, not forensic evidence. A plain text message does not ordinarily have a built-in mechanism to read a password from another application and transmit it. A compromise can instead occur through credential phishing, fake login pages, stolen one-time codes, malicious apps/extensions, compromised email, reused passwords, OAuth consent, session theft or an unpatched software vulnerability. A click can reveal some connection/device metadata or lead to a deceptive sign-in flow; it does not by itself prove a password was extracted.

For any current recovery attempt:
- secure the primary email account first;
- use Instagram's official account recovery flow at https://www.instagram.com/hacked/;
- use only recovery options shown within the official app/site; do not pay third-party recovery agents or send passwords / codes in DMs;
- review login activity, email/phone recovery details, connected apps and two-factor authentication after access is restored;
- use GitHub's official compromised-account guidance if the old GitHub login itself is inaccessible.

Meta has described account recovery using adaptive verification and optional video-selfie checks, and its official recovery entry point remains the dedicated hacked-account flow. AI may help navigate a support process, but it does not prove account ownership or automatically return an account without verification.

## 7. Recommended integration map

| Legacy source family | Matrixgame home | First useful increment |
|---|---|---|
| 2021 / 2023 GravitySim and mass points | #28, #269, #353, #350 | Archive manifest + pure Java gravity regression fixtures |
| FightKugeln and button demos | Infinity Canvas / RTS UI | Extract selection, inspector and button logic as isolated UI features |
| LUMINI translator / Morse trainer | #22 and existing LUMINI Model IR | Stable AlphabetSpec + collision/round-trip tests |
| Plant / animal / hunter simulation | #274 Evolution Lab | Deterministic ecology stepper and population/resource ledger |
| Four-dimensional game | #272 geometry contract | Vec4 + 4D projection teaching quest |
| Mandelbrot | Infinity Canvas / Math quests | CPU reference renderer + deterministic complex-plane fixtures |
| Speedpow / integer division | mathematics / compiler tests | Test exact language semantics and any alternative algorithms separately |
| General-language archives | LUMINI source intake | Inventory alphabets, grammar, examples and provenance |
| Collective gravity / learning game ZIPs | #300 Quest Hub | Extract and map after SHA and privacy review |
| Ether hypothesis archive | #272 evidence-aware claim graph | Claim/source ledger, testable predictions and null models |

## 8. Suggested recovery campaign

### R0 — Preserve and inventory
**Acceptance:** all original files identified; no overwrites; hashes recorded before archive extraction; source and binary assets separated.

### R1 — Privacy gate
**Acceptance:** current public file content reviewed; sensitive comments removed from an approved clean copy; Git-history/caches/forks plan reviewed; no sensitive value copied into public issues.

### R2 — Gravity code archaeology
**Acceptance:** 2021 and 2023 sources compared; ACM imports inventoried; helper methods compiled headlessly; force-law, mass-scaling, 3D and time-step tests added.

### R3 — LUMINI language recovery
**Acceptance:** alphabet mappings versioned; unique code assignment enforced; round-trip tests pass; unknown symbols reported; GUI separated from pure translation core.

### R4 — Ecology / Evolution recovery
**Acceptance:** deterministic seeded stepper; no list-removal skip bug; reproducible populations; resource, reproduction and mortality ledger.

### R5 — 4D / Mandelbrot / mathematics
**Acceptance:** each ZIP extracted and inventoried; pure reference implementations and small unit tests added; projections separated from physical claims.

### R6 — Collective-game recovery
**Acceptance:** learning-game and collective gravity archives inventoried; existing QuestSystem and Infinity Canvas reused; no parallel project infrastructure.

### R7 — Open-source release readiness
**Acceptance:** a clean clone builds from documented dependencies; each recovered project has a short README, licence/provenance note, test status, launch command and linked Matrixgame quest.

All quests are retry-friendly. A skipped quest carries no penalty. XP, if used, is voluntary recognition for a reproducible artifact, not a measure of personal worth.

## 9. Current status and what remains open

**Completed in this partial audit**
- repository visibility, branch and licence facts checked;
- 24-commit public history sampled;
- root inventory enumerated;
- direct EvolutionSave source tree inventoried;
- LUMINI/Morse Java source method surface inspected;
- selected old gravity and ecology implementation paths reviewed;
- public privacy exposure identified without copying any private value;
- integration paths mapped to existing Matrixgame issues.

**Not completed**
- ZIP/JAR artifacts other than the previously separately inspected 2023 GravitySim archive have not all been extracted;
- the 2021 JAR has not been executed;
- the contents of the collective-gravity, learning-game, 4D, Mandelbrot, Speedpow and ether-theory archives have not been verified;
- Google Docs links are not readable through the current public web retrieval path; an owner-provided export or accessible connector source is needed;
- no GitHub account-takeover forensic conclusion is established;
- no Instagram account recovery was submitted or performed;
- no old repository file was modified; the connected GitHub integration only has read permission there.

**Next action:** route each recovered source family to its existing issue, start with the privacy gate and 2021 gravity archive, and extract one deterministic, independently tested vertical slice from the LUMINI or ecology prototypes.

---

**Project principle:** recover the work, preserve the provenance, remove private exposure, make the build reproducible, and turn each useful legacy idea into a small open-source quest.
