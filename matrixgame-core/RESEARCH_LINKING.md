# Research notes and link graph

## Purpose

Make web and repository research repeatable for people and LLM agents. The graph is an index of sources and claims, not a way to turn popularity into truth.

The recurring Quest Discovery Agent uses this link graph as part of its public project context and adds arXiv metadata as research leads. It records provenance and links but does not copy paper text or promote a discovery result into evidence without claim-level review.

## Record each source

For each claim or design decision, store:

- a stable `source_id`, title, author or maintainer, source type, publication/version date, and URL;
- the exact claim supported or challenged and a concise note in our own words;
- a relation: `SUPPORTS`, `CONTRADICTS`, `DEFINES`, `IMPLEMENTS`, `REPRODUCES`, or `CITES`;
- evidence status, method, sample or model scope, units, and any important limitations;
- access/check date, code commit or document version, and a content hash for downloaded datasets or locally archived reports;
- at least one counter-source or a search note when an important claim has not yet been challenged.

Do not copy entire copyrighted pages or lecture decks into this repository. Save links, bibliographic information, small necessary excerpts within applicable limits, and original summaries.

## Search and promotion process

1. Start with a concrete question and terms; search the repository, primary documentation, original papers, and current data sources separately.
2. Follow references to the original source and check later documentation for changed behavior.
3. Search for direct counterevidence, failed replications, boundary conditions, and alternative definitions.
4. Attach each source to the exact claim it informs. Record whether the source is a specification, experiment, review, implementation, or opinion.
5. Keep query relevance, directness/authority, freshness, reproducibility, and link centrality as separate fields.
6. Promote a claim's evidence status only after its stated test passes. A link, model run, or formal proof of internal implications does not establish a broader real-world claim by itself.

## PageRank-inspired discovery

The original PageRank idea uses the directed link graph to estimate relative page importance. Google's current documentation says PageRank remains one of its core link-analysis systems, has evolved since launch, and is one part of a broader set of ranking systems. We can use a small PageRank-like score to find connected sources or discover missing links. Store it as `discovery_centrality`; do not combine it with evidence status and do not call it a truth probability. Link structure can be incomplete, popularity-biased, self-referential, or deliberately manipulated.

For an initial source search, sort candidates in stages: query/claim relevance, primary-source status, domain authority, recency for changeable facts, reproducibility, then citation/link centrality. Keep component values visible so the ranking can be inspected and challenged.

## Current references

| Source | Use in this project |
|---|---|
| Bubel and Scheurer, *Einführung in Software Engineering*, TU Darmstadt lecture slides, 2016, relevant pages 51–52, 73, 78, 114–115, 156, 261 | Project-plan fields, critical path, acceptance tests, CI, requirements flow, measurable value, test automation. User-provided PDF; the deck is not copied here. |
| [Google Search ranking systems guide](https://developers.google.com/search/docs/ranking/ranking-systems-guide) | Current explanation that Google uses multiple systems and that PageRank is one evolved link-analysis system. |
| Page, Brin, Motwani, Winograd, [*The PageRank Citation Ranking: Bringing Order to the Web*](https://infolab.stanford.edu/~backrub/google.html), Stanford, 1998 | Original link-graph ranking idea and its intended role in web search/navigation. |
| [GitHub Actions documentation](https://docs.github.com/en/actions/get-started/understand-github-actions) | Event-triggered build and test workflow design. |
| [Google OR-Tools optimization guide](https://developers.google.com/optimization/introduction/python) | Define variables, objective, and constraints; choose a solver only after problem type is clear. |
| NASA, [Systems Engineering Handbook: Fundamentals](https://www.nasa.gov/reference/2-0-fundamentals-of-systems-engineering/) | Distinguish verification against requirements from validation for the intended purpose and environment; evaluate cost, schedule, performance, and risk tradeoffs. |
| Krath, Schürmann, von Korflesch, [systematic review of gamification foundations](https://doi.org/10.1016/j.chb.2021.106963) | Design and measure goals, guided paths, feedback, choice, and manageable steps; do not assume game elements work by themselves. |
| [Wolfram MathWorld, Inverse-Square Law](https://mathworld.wolfram.com/InverseSquareLaw.html) | Conditional radial-flux scaling in `d`-dimensional Euclidean space; use for a mathematical baseline under explicit symmetry and conserved-flux assumptions. |
| [OpenStax University Physics Vol. 2, Applying Gauss's Law](https://openstax.org/books/university-physics-volume-2/pages/6-3-applying-gausss-law) | Spherical symmetry and the relation between flux, sphere area, and the 3D inverse-square electric-field magnitude. |
| [NIST CODATA 2022 electron mass](https://physics.nist.gov/cgi-bin/cuu/Value?me%7Csearch_for=mass+of+electron) | Reference measurement for a future, precisely defined electron-mass prediction; not evidence for the one-sixth proposal. |

## Future research query template

```text
Question:
Decision/use case:
Query terms and date:
Candidate primary sources:
Counterevidence searched:
Claim-level links:
Method/sample/model scope:
Evidence status and limits:
Next falsifiable test:
Owner and review date:
```
