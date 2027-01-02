# OMNI — The First Four Cells → Life3D / Infinity Zoom Canvas

**Captured:** 2027-01-02  
**Input:** user-uploaded transcript/page snapshot; the transcript is the same OMNI episode supplied previously, not an independent new transcript. The new file adds current page and related-video metadata.

## Source
[OMNI — The First Four Cells That Made You](https://www.youtube.com/watch?v=vqB9kE8pytk)

The automatic transcript contains transcription errors in author names and technical vocabulary. The video is a narrative source report. Scientific claims were compared with the listed primary studies before they were used as model constraints.

## Primary evidence
- **Human 4-cell blastomeres (2008):** six embryos were split; twelve blastocysts formed in vitro; the four blastomeres of one embryo each formed a blastocyst with inner cell mass and trophectoderm. This endpoint is not proof that each cell could develop into a person. [PMID 18503052](https://pubmed.ncbi.nlm.nih.gov/18503052/).
- **Tetrahedral geometry (2014):** 3,546 embryos, of which 2,803 (79%) had tetrahedral blastomere arrangement. The arrangement correlated with early morphology/blastulation measures, but no significant clinical pregnancy-rate difference was found after transfer of selected embryos. [PMID 24522985](https://pubmed.ncbi.nlm.nih.gov/24522985/).
- **Human single-cell atlas (2016):** 1,529 single-cell transcriptomes from 88 human preimplantation embryos; intermediate co-expression preceded segregation into trophectoderm, epiblast and primitive endoderm lineages. [PMID 27062923](https://pubmed.ncbi.nlm.nih.gov/27062923/).
- **Conserved trophectoderm initiation (2020):** comparative human/cow/mouse study links outer-cell apical-basal polarity, aPKC, Hippo effectors and GATA3 to trophectoderm initiation; aPKC inhibition impaired initiation. Do not silently generalize species-specific mechanisms. [Nature](https://www.nature.com/articles/s41586-020-2759-x).

## Model route
Zygote → 2-cell → 4-cell tetrahedron → 8-cell → morula → blastocyst.

Each cell is an entity with:
- stable ID and parent IDs;
- position and velocity in right-handed 3D coordinates;
- display radius;
- epistemic/model lineage label;
- location and state;
- links to contacts and earlier parent cells.

Early cleavage uses the geometric volume identity V = 4/3 π r³ and r_child = r_parent / cubeRoot(2) for the idealized equal-volume split. The regular tetrahedron has equal edge lengths of 2r.

The optional mechanics solver is a dimensionless soft-sphere contact/adhesion demonstrator. It is not measured cellular mechanics, not a realistic embryo prediction and not calibrated to micrometres. Morula/blastocyst cells are representative visual objects, not actual cell counts.

## Infinity Canvas integration
The existing Infinity Canvas 0.4.9 already stores Vec3 positions/velocities, including z in its world state, while its main field renderer is principally an X/Y 2D view. The new module exposes the method toInfinityCanvasSnapshot(world) with xyz entities, radii, parent IDs, lineage labels and typed relations. Renderer/camera state stays separate from simulation state.

It reuses the established Canvas principles: typed entities, snapshots, pan/zoom/orbit, selection, inspector, events, provenance and JSON/JSONL interchange. No second canonical engine is created.

## Research questions
1. Which spatial features of the tetrahedral 4-cell arrangement explain the correlations with blastulation measures, and which do not?
2. How does contact-graph topology change from four cells to morula?
3. Which polarity/contact/Hippo pathway variables are directly supported by human data?
4. Which developmental timing differences separate human, mouse, pig and sheep?
5. How sensitive is the toy packing model to seeds, initial positions and parameters?
6. What is the smallest verifiable model that can represent local context and collective organization without overclaiming biological fidelity?

## Validation boundary
Node tests check deterministic model state, volume identity, tetrahedral edge lengths, lineage labels, finite 3D positions, event export, projection and selection math. Passing software tests is not biological validation. A visual Windows/Chrome test remains manual.
