# Matrixgame Research Desk — local MVP

**Status:** prototype on the existing Matrixgame Science / LUMINI foundation.  
**Purpose:** turn a research question into traceable cards, links, checks and a compact review snapshot.

The Research Desk reuses the knowledge-graph contract in `matrixgame-protocol/knowledge-graph.schema.json`. It does not create a second knowledge model.

## Quick start

Install the repository package in a local Python 3.10+ environment:

    python -m pip install -e .

Create a local graph:

    matrixgame-research init --path .matrixgame/research-local.json --graph-id gaia-water-cycle --title "Gaia water-cycle research"

Add a hypothesis:

    matrixgame-research add --path .matrixgame/research-local.json --id water-balance-hypothesis --type HYPOTHESIS --statement "A simplified catchment model can conserve water mass across simulation ticks." --scope "Synthetic teaching model" --test-plan "Compare initial storage plus inflow against final storage plus outflow over a fixed run." --assumption "All water stores and fluxes use one consistent volume unit." --tag gaia --tag hydrology

Add a sourced fact (the record remains a draft until reviewed):

    matrixgame-research add --path .matrixgame/research-local.json --id hydrology-reference --type FACT --statement "The cited source defines the selected hydrological quantity and its unit." --source-title "Example hydrology reference" --source-url "https://example.org/hydrology" --source-type reference_work --privacy private

Connect two existing cards:

    matrixgame-research relate --path .matrixgame/research-local.json --id rel-water-source --from water-balance-hypothesis --to hydrology-reference --relation-type derives_from --rationale "The hypothesis uses the source's scoped definition."

Check and summarize:

    matrixgame-research validate --path .matrixgame/research-local.json
    matrixgame-research summary --path .matrixgame/research-local.json

The example URL above is deliberately illustrative; replace it with a real source before treating the card as source-backed.

## What this MVP does

- Creates and edits local JSON knowledge graphs using protocol version 1.0.0.
- Creates cards for BELIEF, VALUE, WELTSATZ, FACT, MODEL, HYPOTHESIS, FORECAST, LEGEND, PROPHECY, FICTION and OPEN.
- Connects cards through typed relations such as supports, contradicts, qualifies, derives_from, implements and measured_by.
- Checks core required fields, controlled labels, identifier uniqueness, date formats, source references and relation endpoints.
- Writes changes through a temporary file and atomic replacement.
- Defaults new cards to **private** and **draft**.

The command's integrity checks cover the project's core invariants; they are not a full general-purpose JSON Schema 2020-12 validator. The protocol JSON Schema remains the contract authority.

## Research discipline

The workflow is:

**Question → claim type → sources / assumptions → test plan → relation graph → human review → reproducible result.**

A model response is a proposal, not evidence. Several LLMs repeating the same claim do not constitute independent corroboration. A card is not promoted to FACT merely because one or several models agree. Evidence comes from traceable sources, measurements, formal derivations or reproducible tests, with scope and limitations recorded.

The following status dimensions must remain distinct:

- **Claim type:** what kind of statement is being made?
- **Review status:** draft, in review, accepted, rejected or superseded.
- **Privacy:** private, restricted or public.
- **Software status:** the Research Desk is a prototype; a successful integrity check is not scientific validation.

## Mistral and cross-LLM collaboration

Historical Matrixgame notes from August–October 2026 propose using Mistral and other models as players, teachers, tactics advisers, reviewers and code collaborators. They also compare several LLM-generated axiom sets. These are valuable design inputs, not verified API specifications or scientific proof.

A provider-neutral workflow can assign distinct roles:

1. **Proposer:** turn a research question into candidate hypotheses and assumptions.
2. **Critic:** search for missing cases, contradictions and falsification paths.
3. **Source reviewer:** identify source requirements and check whether citations actually support the scoped claim.
4. **Implementer:** propose a small code change or simulation fixture.
5. **Tester:** formulate deterministic tests and edge cases.
6. **Synthesizer:** record agreements, disagreements and unresolved questions without flattening them into false consensus.

Mistral can fill any of these roles; roles should not be hard-coded to a particular vendor. As documented on **14 December 2026**, Mistral provides the Chat Completions endpoint at `/v1/chat/completions`. Its current documentation also directs new agent workflows toward the Agents SDK rather than the older Agents API v1. See the [Chat Completions API](https://docs.mistral.ai/api/endpoint/chat), [Mistral models](https://docs.mistral.ai/models), [Agents API migration guide](https://docs.mistral.ai/studio/agents/getting-started/from-agents-api/) and [Function Calling](https://docs.mistral.ai/studio/agents/agent-tools/function-calling).

**Not implemented in this MVP:** no live Mistral call, no automatic web search, no tool execution and no agent-driven file writes. A later adapter should use an explicitly configured `MISTRAL_API_KEY` environment variable, never a committed secret; expose only allowlisted, preferably read-only tools; and require human review before saving or publishing model proposals. Send only the minimum context needed to an external provider. Private notes, health/family/legal material and credentials must remain out of public research payloads.

## Boundaries and next engineering slice

This is a local research ledger, not a hosted collaboration service. It has no authentication, sync, multi-user concurrency, background jobs or automatic provider integration.

The next safe extension is a read-only adapter from approved Research Desk cards into LUMINI Model IR and Gaia simulation fixtures. It should preserve provenance, units, seeds and assumptions, and should never interpret a simulated dependency as proof of real-world causation.
