# Matrixgame — finite-health structures and destructible construction sites

**Date:** 21 December 2026  
**Version:** reference contract 0.1.0  
**Epistemic status:** MODEL / SOFTWARE CONTRACT  
**Integration status:** isolated Java reference; live Infinity Canvas adapter remains open.

## 1. Defect class and scope

A construction order must not be an intangible, invulnerable object. If a builder has deposited material at a location, that material forms a construction site in the world. The site has an ID, owner, type, material class, XYZ position, deposited mass, construction progress and finite health. It can be targeted and destroyed before completion. It becomes operational only when construction progress reaches 1 and health remains positive.

This is the key invariant for the 0.4.4 integration:

> A build order with deposited material is a physical world entity, not a bookkeeping-only promise.

A queued order with no material deposited may remain a plan and is not targetable. Once material is delivered, the world must instantiate a destructible site.

## 2. One type for site, finished building and ruin

The reference module uses one immutable Structure record for all phases:

- **Construction site:** constructionProgress < 1, finite HP, active deposited mass, targetable, non-operational.
- **Completed building:** constructionProgress = 1, finite HP, operational while health is positive.
- **Ruin:** destroyed = true, health is zero, active structure mass is zero, rubble mass retains the former structure matter.
- **Salvaged ruin:** recovered mass is moved from rubble into a recovered-material account; the unsalvaged fraction remains as rubble.

Structure kinds include HQ, barracks, tower, storage, farm, greenhouse, research lab, workshop, relay, outpost and wonder. All receive finite HP; HQ and wonder are deliberately stronger, never immortal.

## 3. Health model

The reference maximum-health rule is:

\[
H_{max}=m_s\,h_0\,k_{kind}\,k_{material},
\]

where m_s is deposited structural mass, h0 is a declared game tuning parameter, and k_kind / k_material are explicit type/material multipliers. These multipliers are not claimed to be measured material strength.

For an incomplete site, health support follows:

\[
H(p)=H_{max}(0.08+0.92p^2),\quad 0.01\le p\le1,
\]

where p is construction progress. Thus a barely started site is fragile but not invulnerable. Advancing work increases supported integrity up to Hmax; it does not mint mass.

Weapon damage and impact damage are separate inputs. applyWeaponDamage applies game damage points. applyImpactDamage converts an already-accounted deformation-energy amount above a threshold into game health damage via an explicit coefficient. The impact solver must remain the authority for momentum and impact-energy accounting; the health adapter must not subtract the same energy twice.

## 4. Matter accounting

The structure's matter is partitioned:

\[
M_{accounted}=M_{active}+M_{rubble}+M_{recovered}.
\]

Transitions are bookkeeping transfers:

- Construction deposit: environmental/team store/cargo decreases by M_deposit; active structure mass increases by the same amount.
- Damage without destruction: HP changes; mass does not.
- Destruction: active structure mass moves to rubble mass; total matter does not change.
- Salvage: a fraction of rubble moves to recovered inventory; rubble decreases by that same amount.

No mass is created by construction progress, damage, death, destruction or salvage. A global game-world ledger must include all three structure accounts exactly once.

## 5. Existing Matrixgame integration points

The public repository already has a separate Grid Physics Core and a round-body collision increment. The round-body work defines 2D disk / 3D sphere contact, normal impulse, restitution, and explicit dissipated-energy accounting. It explicitly keeps game-health damage as a declared mapping and says it is not an empirically calibrated material law.

The correct integration is an adapter, not a second collision engine:

1. Keep the existing collision/impact solver as the source of contact impulse and energy partitions.
2. Add a StructureTarget / typed EntityRef path to the live simulation's target selection.
3. Convert delivered construction material into a persistent construction-site entity in the same world snapshot as units and resource patches.
4. Allow attack and tower-defense resolution to target hostile construction sites and completed buildings; select target by policy (for example: enemy production buildings, HQ, towers, storage), not by an accidental first-list entry.
5. On destruction, update the structure to a ruin and transfer active mass to rubble; do not remove its matter from the world ledger.
6. Add salvage actions for engineers/recyclers; transfer recovered mass into the appropriate inventory.
7. Show site/building HP, progress, deposited mass, rubble mass and operational state in the Inspector and event log.
8. Check elimination using the declared game rule (e.g. active population / HQ status), not by counting a destroyed or abandoned ruin as a living structure.

The renderer remains read-only. Canvas and console should display the same immutable WorldSnapshot version.

## 6. Required integration tests for the live 0.4.3 branch

- Every structure type, including HQ and wonder, has finite maxHealth.
- A site is selectable/targetable as soon as its first material is deposited.
- An unfinished site can be attacked and destroyed.
- Completion changes operation state but does not create mass.
- A completed building can be damaged and destroyed.
- Towers can damage hostile sites/buildings only when range and cooldown rules allow it.
- Destroying a structure transfers all active mass to rubble.
- Salvage transfers only the declared fraction; all residual rubble remains accounted.
- A destroyed HQ triggers the declared victory/elimination rule without treating ruins as living infrastructure.
- Repeated long-run simulations keep mass-ledger drift below the project's explicit tolerance.
- The GUI Inspector reports health/progress/ownership/status and no object silently remains targetable after destruction.

## 7. Repository workflow and provenance

This work is prepared as a small feature branch stacked on the existing draft round-body work (PR #277), itself stacked on the grid-physics foundation (PR #207). Neither PR is merged into main. The new branch should remain a reviewable proposal until the legacy 0.4.3 construction/build-order model is available for adapter work and human review.

The exact local OneDrive path supplied in the conversation could not be read from this runtime. Relevant Matrixgame source material already present in the accessible Library and public repository was reviewed; this is not a claim that the named PC folder was ingested. When the exact directory archive is supplied, its original material should be preserved separately from a synthesized/normalized research note, with provenance and license metadata.

## 8. Open questions

- Which existing 0.4.3 BuildOrder fields represent escrowed/deposited material versus unspent inventory?
- Are building structural masses already included in the world ledger, or is a build-order reservation counted separately?
- What is the precise tower damage / line-of-sight / energy contract in the active branch?
- Should destruction leave full rubble mass, or should a calibrated fraction be converted into explicit heat/deformation/sound ledger pools? Any conversion must be paired with an energy/matter contract.
- When the user says “all objects”, confirm scope includes units, resources, projectiles, and environmental objects, not only buildings. Resource patches need finite stock and depletion rules, while terrain/world boundaries may be indestructible by design and declared as such.

## 9. Validation in the reference module

The isolated Java 17 module compiles with -Xlint:all -Werror. Its deterministic harness covers finite health for all structure kinds, vulnerable incomplete sites, mass-preserving completion, weapon and impact damage, destruction-to-rubble, salvage, exact mass-partition validation and invalid input checks. The local run passes 78 assertions across 11 test groups.

These are reference-core tests. They do not yet establish that the user's locally installed 0.4.3 GUI has been patched or that its live world now applies building damage.
