# Knowledge Forge v0.2.1 — offline learning client

This directory is the documentation and integration anchor for the Matrixgame Knowledge Forge v0.2.1 local prototype.

## Where the runnable source is

The complete offline source bundle for this review is currently supplied as a separate local ZIP artifact, not vendored in this pull request. It contains the HTML client, editable UTF-8 HTML mirror, JSON question bank, JavaScript application, CSS, HTML template, Python builder and Node smoke tests.

The README in that local bundle gives the build and test commands. This GitHub PR deliberately limits itself to the reviewed learning aggregate, evidence notes and agent context-routing documents so the new browser-export format does not collide with existing runtime schemas.

## Public data and privacy

The aggregate run record in `data/learning/knowledge_forge/` is anonymous and omits per-question timestamps and answer indices. The detailed learner export is retained locally only. Do not commit raw personal browser logs; use aggregate data with explicit provenance.

## Integration boundaries

- Issue #22 is the existing LUMINI compiler / Model IR home.
- Q279 is the prerequisite reproducible shared-world vertical slice.
- Q283 owns future portable declarative game packages.
- PR #291 owns the Java training register; the browser export is not silently relabelled as a Java or chat transcript.
- PR #293 is a standalone Condition Quest module, not yet the shared Canvas runtime.

This is a documentation/data integration step, not a replacement engine or shared multiplayer service.
