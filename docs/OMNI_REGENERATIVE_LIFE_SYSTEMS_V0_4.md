# OMNI × Matrixgame — Regenerative Life Systems v0.4.0

This is a research-to-learning integration for the existing Matrixgame project. It reuses existing contracts and engines rather than creating a second canonical world state.

## Three transcript anchors
- [Who Wrote the Genetic Code?](https://www.youtube.com/watch?v=hwP5PimO-lg) — codons, RNA, translation and code-origin hypotheses.
- [The First Four Cells That Made You](https://www.youtube.com/watch?v=vqB9kE8pytk) — human early embryogenesis, blastomere potential, lineage and developmental regulation.
- [Why Does Life Have to Age?](https://www.youtube.com/watch?v=Wtjq7sv9hT4) — telomeres, senescence, cancer barriers, repair and evolutionary trade-offs.

Additional transcript queue includes [Why Complex Life Only Happened Once](https://www.youtube.com/watch?v=wdi_LX3D2kg), [Invisible Worlds](https://www.youtube.com/watch?v=UdpepCKUjZ8) and [The Moment Life Discovered Teamwork](https://www.youtube.com/watch?v=cTuIpy-jWP4). These remain metadata-only until transcripts and primary references are checked.

## Teaching models
- Development: mosaic / continuum / regulative modes; potential, group context and cell loss.
- Aging/repair: telomere reserve, damage, checkpoint and persistent senescence signals.
- Resource allocation: maintenance, defence and growth.

All values are dimensionless classroom variables. They are not biological measurements, medical predictions, personal health scores, fertility/cancer/lifespan estimates or treatment recommendations.

## Evidence boundaries
The 2008 human four-cell study endpoint was blastocyst development in vitro, not development into a person ([PubMed 18503052](https://pubmed.ncbi.nlm.nih.gov/18503052/)). Telomere attrition is one of twelve interconnected aging hallmarks ([Cell 2023](https://pubmed.ncbi.nlm.nih.gov/36599349/)) and can also act as a cancer-suppression barrier ([Nature Reviews Genetics 2026](https://www.nature.com/articles/s41576-026-01001-w)). Senescence can be useful in development/repair and harmful when persistent ([NIA](https://www.nia.nih.gov/news/does-cellular-senescence-hold-secrets-healthier-aging)).

## Validation
- Life Systems adapter: 13 Node assertions.
- Atlas v0.4.0: 13/13 embedded contract checks.
- v0.3.0 saved-state migration: PASS.
- Visual Chrome/Windows smoke test remains manual; automated Chromium was blocked by the build environment.

The standalone HTML companion is distributed in the ChatGPT conversation as a local build artifact; this PR tracks the reusable model adapter, tests and integration documentation.
