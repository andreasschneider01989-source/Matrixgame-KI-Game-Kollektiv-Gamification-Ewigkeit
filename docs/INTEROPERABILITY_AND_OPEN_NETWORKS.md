# Interoperability and Open Networks

**Snapshot:** 24 December 2026  
**Status:** architecture guidance; integrations listed below are targets unless explicitly marked as currently connected and verified.  
**Purpose:** connect Matrixgame to useful existing public infrastructure without creating another parallel platform.

## 1. Design rule

Use the platform that already serves the required purpose. Keep one canonical project repository and connect it to complementary services only when a concrete artifact is ready.

- Private planning stays in private workspaces.
- Public code, documentation, tests and reviewable proposals stay in GitHub.
- Versioned, citable research software releases may be archived in Zenodo.
- AI models, datasets and interactive machine-learning demonstrations may be hosted on Hugging Face when licensing and maintenance are clear.
- Ecological observations should connect to established biodiversity infrastructures rather than inventing a new citizen-science database.
- A connector being technically available does not grant permission to access, disclose, edit or publish a user's or another person's private data.

## 2. Route each contribution to the right interface

| Need or artifact | Preferred surface | What it is good for | Gate before use |
|---|---|---|---|
| Personal goals and visual planning | MindMeister or another private mind-map tool | Hierarchies, relationships, focus and planning | Keep personal and sensitive notes private |
| Private source archive | Authorized file library or private cloud workspace | Preserve originals and retrieve selected material | Confirm access rights and privacy classification |
| Reusable public project knowledge | Existing Matrixgame GitHub repository | Versioned Markdown, source code, schemas, tests and history | Check license, provenance and privacy |
| Open questions and community ideas | GitHub Discussions | Forum-like discussion of broader ideas and project goals | Code of conduct; no unsolicited contact |
| Bounded tasks and defects | GitHub Issues | Requirements, feedback, bugs, acceptance criteria and dependencies | Avoid duplicate issues; keep a clear owner/next step |
| Proposed technical change | GitHub Pull Requests | Reviewable diffs, discussion, checks and approvals | Human review; do not merge automatically |
| Backlog and roadmap views | GitHub Projects | Table, board, roadmap, filters and progress fields | Maintain one prioritized queue |
| Reproducible validation | GitHub Actions | Builds, tests, schema validation and repeatable workflows | Least-privilege tokens; inspect workflow permissions |
| Public documentation or demo landing page | GitHub Pages | Public project documentation and static demonstrations | Publish only reviewed, licensed material |
| Software release and package distribution | GitHub Releases / Packages or an appropriate ecosystem registry | Versioned releases and installable artifacts | Semantic versioning, tests, license and security review |
| Citable software archive | Zenodo | Archive tagged GitHub/GitLab releases and obtain a persistent DOI | Connect the account and enable the repository deliberately |
| Machine-learning artifacts | Hugging Face Hub | Versioned model and dataset repositories plus interactive Spaces | Model/data cards, license, privacy, safety and reproducibility |
| Biodiversity reference and observations | GBIF and iNaturalist | Searchable species-occurrence data and community observations | Follow dataset licenses; protect sensitive species locations and observer privacy |
| Scientific registrations and preprints | OSF Registries / Preprints | Time-stamped research registrations and preprints | Check current service scope; not a new general project workspace |

GitHub's communication tools distinguish issues, pull requests and Discussions by purpose. GitHub Projects can represent work as tables, boards and roadmaps and link directly to issues and pull requests. See the official [communication guide](https://docs.github.com/en/get-started/using-github/communicating-on-github), [Issues guide](https://docs.github.com/en/issues/tracking-your-work-with-issues/learning-about-issues/about-issues), [Pull Request guide](https://docs.github.com/en/pull-requests/reference/pull-requests) and [Projects guide](https://docs.github.com/en/issues/planning-and-tracking-with-projects).

## 3. External services: readiness and limitations

### Zenodo — archival and citation layer

Zenodo documents an integration that can ingest new GitHub or GitLab releases after a repository is explicitly enabled. It supports software metadata through `CITATION.cff` or `.zenodo.json`. This is a good later step once Matrixgame has a tested, clearly versioned release; it is not a reason to publish a premature release.

References:
- [Enable a GitHub/GitLab repository](https://help.zenodo.org/docs/vcs/enable-repository/)
- [Link accounts](https://help.zenodo.org/docs/profile/linking-accounts/)
- [Describe software and citation metadata](https://help.zenodo.org/docs/vcs/describe-software/)

### Hugging Face — models, datasets and demonstrations

The Hub supports Git-based repositories for models and datasets, plus browser-accessible interactive applications called Spaces. Use it when there is a specific model, properly documented dataset or self-contained demo to share. Do not upload private chat archives or large collections merely because the platform can host them.

Reference: [Hugging Face Hub documentation](https://huggingface.co/docs/hub/index).

### GBIF and iNaturalist — nature as a real-world knowledge partner

GBIF exposes biodiversity data through a documented REST API suitable for repeatable queries and research workflows. iNaturalist exposes observation, place and project endpoints in several machine-readable formats. They can support ecological learning quests and carefully scoped biodiversity analyses.

A future Earth Systems quest could, for example, compare a documented habitat observation with a public occurrence dataset, record geographic and temporal coverage, and state sampling bias and uncertainty. This would be a research or education workflow, not evidence that an ecosystem has been restored.

References:
- [GBIF API](https://techdocs.gbif.org/en/openapi/)
- [iNaturalist API](https://www.inaturalist.org/pages/api+reference)

### OSF — service transition notice

As of 24 December 2026, OSF no longer accepts new Projects or Components (since 16 November 2026). Existing Projects are scheduled to become read-only on 19 February 2027. OSF Registrations and Preprints are continuing. Therefore, do not design a new general Matrixgame project workspace around OSF Projects. Check the current transition notices before relying on any OSF workflow.

References:
- [OSF Projects transition](https://help.osf.io/article/759-details-of-osf-projects-transition)
- [OSF API impact](https://help.osf.io/article/744-osf-projects-api-impact)
- [OSF API documentation](https://developer.osf.io/)

## 4. Portable data contracts

Prefer boring, interoperable formats:

- Markdown for human-readable specifications and research notes.
- JSON Schema for validating structured records.
- JSONL for append-only batches of signals or events.
- CSV for simple tabular measurements when field definitions and units are documented.
- Stable IDs and canonical URLs for cross-links.
- DOI or other persistent identifiers for released research outputs.
- `CITATION.cff` for software citation metadata.
- SPDX license identifiers and explicit source/data licensing notes.
- Version, timestamp, creator/provenance, access status and evidence status for every durable research record.

Do not let a visual mind map become the only copy of critical information. Export or represent its selected, stable conclusions in documented formats when the tool permits it.

## 5. Participation pathways

A public network should offer different entry points rather than expecting everyone to code:

1. **Learners:** reproduce one worked example, answer a quiz, improve an explanation or translate a short tutorial.
2. **Readers and researchers:** add a source, identify a limitation, challenge a claim or propose a reproducible question.
3. **Developers:** fix a small issue, add a test, improve accessibility or implement a well-scoped module.
4. **Educators:** create a lesson, exercise, dataset card or classroom-ready simulation.
5. **Nature stewards:** contribute appropriately licensed observations or help interpret public ecological data.
6. **Maintainers:** review provenance, licensing, security, accessibility and long-term maintenance.

Contributions are voluntary. A person can participate without sharing personal data, maintaining a continuous activity streak or joining every project.

## 6. Safe rollout sequence

1. **Now:** continue using the existing Matrixgame repository, its Research Inbox → Quest Router, Knowledge Nodes, Learning Quests and current GitHub issue/PR process. Do not create a second platform or expand the active engineering queue.
2. **Next stable checkpoint:** complete the already-tracked Research Inbox schema fixture and validation work when its stated P0/P1 dependency gate is clear.
3. **After a tested release exists:** consider Zenodo archival and add complete citation metadata.
4. **When a concrete ML artifact exists:** consider one Hugging Face model, dataset or Space with a reproducible example and maintenance plan.
5. **When a scoped ecological question exists:** use GBIF/iNaturalist data or a suitable local partner; start with one measurable habitat or biodiversity question.
6. **When external contributors arrive:** use Discussions, beginner-friendly issues, contribution guidance and reviewed pull requests.

No step should trigger bulk invitations, unsolicited messages, account changes, data sharing, automatic releases or public claims without the appropriate authorization and review.

## 7. Success criteria

The network becomes more useful when:

- A newcomer can understand the project and find one safe first contribution.
- A source can be traced to the claim or implementation it informs.
- A software release can be reproduced and cited.
- Data and models have clear licenses, documentation and limitations.
- Ecological or social outcomes are measured in the real world rather than inferred from a simulation alone.
- Existing work is reused and maintained instead of duplicated.
- Contributors can leave, pause or disagree without penalty.

The objective is not maximum platform count. It is lower friction between a useful observation, a verifiable contribution and a real-world benefit.
