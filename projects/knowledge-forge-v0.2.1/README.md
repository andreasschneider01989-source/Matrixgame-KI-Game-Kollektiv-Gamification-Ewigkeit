# Knowledge Forge v0.2.1 — offline learning client

This project contains the public code and curated bilingual question data for the Matrixgame Knowledge Forge.

## Build and test

Requires Python 3 and Node.js only:

```bash
python tools/build.py
node tests/run_all.cjs
```

Open `index.html` directly in a modern browser. No server, npm dependency, account, network telemetry or external library is required.

## Public data and privacy

The aggregate run record in `data/learning/knowledge_forge/` is anonymous and omits per-question timestamps and answer indices. The detailed learner export is not included in this repository. Do not commit raw personal browser logs; use aggregate data with explicit provenance.

## Integration boundaries

- Issue #22 is the existing LUMINI compiler / Model IR home.
- Q279 is the prerequisite reproducible shared-world vertical slice.
- Q283 owns future portable declarative game packages.
- PR #291 owns the Java training register; the browser export is not silently relabelled as a Java or chat transcript.
- PR #293 is a standalone Condition Quest module, not yet the shared Canvas runtime.

This is a portable learning client, not a replacement engine or shared multiplayer service.
