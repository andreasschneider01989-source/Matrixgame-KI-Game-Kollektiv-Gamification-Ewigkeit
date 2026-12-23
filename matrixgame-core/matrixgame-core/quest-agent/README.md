# Matrixgame Quest Discovery Agent

This is the recurring discovery layer for Matrixgame and the Collective AI Game. It turns explicitly planned modules and public repository issues into source-linked quest candidates, then searches arXiv for recent research leads. It writes one JSON and one Markdown cycle report under `matrixgame-core/agent-cycles/`; weekly bot commits preserve the report history in Git.

## What a cycle does

1. Reads only the allowlisted project context in `config.json` and the current Infinity Canvas research context.
2. Reads public open issues from this repository.
3. Queries the [public arXiv API](https://github.com/arXiv/arxiv-docs/blob/develop/source/help/api/user-manual.md) for cooperative multi-agent systems, software project planning, gamified learning, compiler/LLM work, and inverse-square physics. It stores bibliographic metadata and source links, not paper abstracts or full text.
4. Emits a quest candidate with source, evidence status, acceptance-test field, and forecast fields. Timebox and completion probability remain `null` until a person or a reviewed planning step supplies them.
5. Keeps the outcome ready for the existing Java `ProjectPlanner`, where task tests, probability revisions, evidence notes, and Brier scoring can be recorded.

The cycle is deterministic glue, not an LLM. It does not invent code, change application source, send messages, create issues, or promote a research lead to a fact. A later model or contributor can review one candidate, split it into causal steps, add acceptance tests, estimate time, and then implement and test the selected change.

## Run locally

```powershell
python .\matrixgame-core\matrixgame-core\quest-agent\quest_cycle.py --offline
python .\matrixgame-core\matrixgame-core\quest-agent\test_quest_cycle.py
```

For live public-source lookup, omit `--offline`. Set `GH_TOKEN` to a read-only token if the public GitHub issue endpoint's anonymous rate limit is exhausted. No API key is needed for the arXiv query endpoint.

## Schedule and persistence

`.github/workflows/quest-agent.yml` runs weekly on Monday at 08:15 UTC, after changes to its source or curated planning documents, and on manual workflow dispatch. The workflow has read access to issues and write access to repository contents only because it commits the generated cycle report. It does not use a model API key. GitHub scheduled workflows can be delayed and may be disabled in an inactive public repository, so the Actions page remains the source of run status. See [GitHub schedule event behavior](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#schedule).

## Privacy and evidence

The agent cannot access private ChatGPT conversations, local documents, private accounts, or messages that are not public in the configured repository. Only public, committed and allowlisted material is eligible for a cycle. Do not commit sensitive personal data or private chat transcripts. If a participant wants to contribute chat-derived material, publish a sanitized, consented summary as a normal project document first.

Issue titles and paper metadata are untrusted research inputs. Evidence labels describe provenance and review status; neither ranking nor repeated links mean that a claim is true. Current search results should be reviewed against the original source and counterevidence before use.
