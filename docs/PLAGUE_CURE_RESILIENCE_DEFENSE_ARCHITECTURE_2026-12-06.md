# Plague Inc: The Cure — Matrixgame resilience-defense design

**Date:** 2026-12-06  
**Status:** design synthesis, not an epidemiological model

## 1. Design lesson

Use the response-management side of *Plague Inc: The Cure* as a strategy-game reference: regional map, limited resources, investigation and measurement, public communication, care capacity, research, protective-programme rollout, economic support and international cooperation. Ndemic describes the Cure mode as managing a global response while balancing public health, research, social/economic factors and public trust. WHO described the game's collaboration with WHO, CEPI and GOARN in March 2021.

We will build original code, rules, visuals and writing. Do not copy proprietary source, assets, interface artwork or game text.

## 2. Matrixgame mapping

| Design element | Matrixgame system | Game variables | Testable question |
|---|---|---|---|
| World map | Region grid / later geography | region, population units | Does map resolution change planning? |
| Investigation | Evidence and measurement | detection | Does better measurement improve allocation? |
| Public trust | Community cooperation | trust, fatigue | Do trust-preserving actions stabilize response? |
| Care system | Service capacity | careCapacity, staff | Where does capacity investment matter most? |
| Prevention | Protective coverage | protection | Which regions remain underserved? |
| Research | Abstract protective programme | researchProgress | How should research compete with immediate needs? |
| Rollout | Distribution | coverage | Does staged distribution improve fairness? |
| Social support | Community resilience | fatigue, trust | Does support reduce long-run response burden? |
| Cooperation | Shared resources and learning | pooled budget, evidence quality | Does coordination outperform isolated strategies? |

## 3. Keep simulation scales explicit

1. Cell/tissue: immune cell types, antigen presentation, signaling, regulation and tissue repair.
2. Individual: voluntary education and healthspan learning; no diagnostic inference.
3. Community: trust, access, prevention, service capacity and social support.
4. System: supply chains, research capacity, policy constraints and regional resource allocation.
5. Global: collaboration, equity, environment and uncertainty.

Connect scales through typed interfaces. Do not compress them into one all-purpose health score.

## 4. Immune-system modelling

The immune model should distinguish barriers, innate sensing, antigen presentation, adaptive response, immune regulation, memory, tissue damage and repair. CD4 T-helper activation is not a single boolean: represent peptide–MHC-II recognition, co-stimulation and cytokine context as separate conceptual inputs. A missing co-stimulation path must not silently become successful activation.

The repository already contains an immune organism entity catalogue, relationship diagram and versioned starter profiles on branch `feature/immune-patch-mvp-2026-11-12`. The older `MatrixgameImmuneSystemv50` and `MatrixgameImmuneEvolutionV51` Swing snippets live inside historical copy/paste documents and are rudimentary prototypes. The better-structured Java 21 Tissue Patch MVP was described as locally tested in the November 12 notes, but its source files were not in that branch when inspected. Do not claim that MVP is currently available as source in GitHub.

## 5. Open-source references

- Covasim: stochastic agent-based modelling of population-level disease dynamics and interventions; Python-based. Current documentation notes that Covasim is now part of the wider Starsim framework.
- PhysiCell: open-source C++ framework for physics-based 3D multicellular/tissue simulations and microenvironment interactions.
- CompuCell3D: multiscale cellular modelling framework with Python bindings and use cases that include immune-system and tissue questions.

Treat these as research references, not drop-in Java libraries. Study their entity separation, environment representation, intervention design and reproducibility. Review each project's current license before copying any code.

## 6. Safe scope for the first strategy-game slice

Model an externally authored, abstract community challenge curve and the response capacity around it. Do not simulate pathogen genetic evolution, mutation, immune evasion, transmissibility optimization or virulence. Game load, protection, trust and care variables are game values, not real-world estimates or advice.

## 7. Sources

- Ndemic Creations, *Plague Inc: The Cure*: https://plagueinc.com/cure
- WHO, 25 March 2021, *Experts and gamers join forces to fight COVID-19 and stop future disease outbreaks via Plague Inc: The Cure*: https://www.who.int/news-room/feature-stories/detail/experts-and-gamers-join-forces-to-fight-covid-19-and-stop-future-disease-outbreaks-via-plague-inc-the-cure
- Covasim documentation: https://docs.covasim.org/
- Covasim overview: https://covasim.org/
- PhysiCell: https://physicell.org/
- CompuCell3D: https://compucell3d.org/
