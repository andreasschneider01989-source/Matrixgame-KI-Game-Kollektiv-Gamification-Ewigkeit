# OMNI research integration — Which Part of You Is Really You?

Transcript intake: 2027-01-02. The video frames the body as a multi-timescale renewal system: rapidly renewed populations (gut lining, blood), slower populations (fat cells, heart muscle), and long-lived structures (neocortical neurons, lens core, tendon core, joint cartilage). A stable biological pattern persists through material exchange.

## Model rules
- Gut epithelium: exponential hazard, illustrative mean lifetime 4.5 days.
- Red blood cells: illustrative mean lifetime 120 days.
- Adipocytes: 10% annual replacement hazard, representative population size held constant.
- Cardiomyocytes: 1% annual young-adult reference hazard; age-dependence is acknowledged but not parameterized.
- Adult neocortical neurons: no replacement in the baseline scenario.
- Oligodendrocytes: annual hazard 1/300.
- Myelin components: qualitative high-turnover label, no unsupported numeric rate.
- Lens-core crystallins, Achilles tendon core and central cartilage collagen: near-zero replacement in the adult baseline.
- Adult hippocampal neurogenesis: OPEN / DEBATED; excluded from baseline.

All cell-like dots are synthetic representative objects, not actual cell counts. Each group maintains a fixed representative count while individual objects age and are replaced. The first simulated year awards +100 voluntary XP; pauses cause no penalty.

## Camera
The previous zoomAt explicitly clamped the scale to 0.18×–7.5×. v0.2.0 uses an unclamped zoomPower state (nominal scale 2^zoomPower), depth-adaptive inverse pan, compensated double-double camera centre, and macro/micro LOD views. LOD transitions are a rendering technique; literal infinite screen resolution is not claimed.

## Sources
- Sender & Milo 2021: https://www.nature.com/articles/s41591-020-01182-9
- Spalding et al. 2008 (fat cells): https://pubmed.ncbi.nlm.nih.gov/18454136/
- Bergmann et al. 2009 (heart): https://pubmed.ncbi.nlm.nih.gov/19342590/
- Bhardwaj et al. 2006 (neocortex): https://pubmed.ncbi.nlm.nih.gov/16901981/
- Yeung et al. 2014 (oligodendrocytes/myelin): https://pubmed.ncbi.nlm.nih.gov/25417154/
- Spalding et al. 2013 (hippocampus): https://pubmed.ncbi.nlm.nih.gov/23746839/
- Review of methodological debate: https://pmc.ncbi.nlm.nih.gov/articles/PMC6676862/
- Lens-core crystallins: https://pubmed.ncbi.nlm.nih.gov/18231610/
- Achilles tendon core: https://pubmed.ncbi.nlm.nih.gov/23401563/
