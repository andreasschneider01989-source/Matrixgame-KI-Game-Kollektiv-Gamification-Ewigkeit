# LUMINI Concept Graph and Scientific Nomenclature — v0.2 proposal

**Status:** PROPOSED / EXPERIMENTAL. Extends the human-language layer v0.1; does not replace the seven legacy roots and does not define a new compiler.

## 1. One meaning system, four different objects

Do not collapse a written word, its meaning, a real-world entity and its embedding into one record.

| Layer | Object | Purpose | Stable identity |
|---|---|---|---|
| Surface form | token / morpheme / word form | what is written or spoken | form ID + language + spelling |
| Lexicon | lexical entry / lexical sense | how a language uses a word in one sense | lexeme ID / sense ID |
| Symbolic semantics | concept / entity / relation | what is meant and how things relate | concept ID / entity ID / relation ID |
| Distributional semantics | embedding / vector | learned similarity and approximate analogies | model ID + vocabulary/token ID |

A sentence resolves from surface tokens to a lexical sense, then to concept IDs and typed relations. An entity is an individual or simulated instance of a concept. A vector is a model-dependent numerical representation; it is not the definition of a concept.

## 2. Word building: morphemes are not model tokens

Keep three kinds of segmentation separate:

- **Morpheme:** a meaningful linguistic unit (root, derivational affix, inflection).
- **Orthographic token:** a space-delimited written unit.
- **Model token:** a tokenizer-specific piece used by a language model (for example byte-pair or unigram subword tokenization).

A model token can split a morpheme or combine characters for compression. It is not automatically a meaningful root. The current v0.1 hyphen notation, for example Mi-a and Na-o, is an explicit human-readable morphology convention; it must not be inferred from a model tokenizer.

Derivation makes a new lexeme; inflection creates a grammatical form of a lexeme. Keep these separate in the lexicon and test them independently. The proposed v0.1 endings remain experimental.

## 3. Typed lexicon record

Each lexical entry contains:

- lexical_entry_id, language, lemma and part of speech;
- a sequence of morpheme IDs and their roles;
- one or more sense_id values;
- sense-level definitions, examples, register/domain labels and concept references;
- translations as links between senses, not a single unqualified word-to-word dictionary cell;
- provenance, source licence, version and review state.

A lexical sense points to a concept_id. Multiple words may point to one concept; one word may point to several concepts (Lu is the established example). Translation is therefore sense-aware and context-aware.

## 4. Symbolic concept and entity graph

A concept describes a class, property, process or relation. An entity is a particular instance. Use typed relations, including:

- subclass_of / subtaxon_of
- instance_of
- part_of / has_part
- has_property / property_of
- causes / contributes_to
- interacts_with
- measured_by
- derived_from
- supports / contradicts
- same_as only when identity is actually established

Every relation has a subject, predicate, object, optional qualifiers, evidence state and provenance. Do not equate similar_to, related_to, part_of and is_a; they express different logic.

## 5. Properties: typed values with context

A property is not just a word ending. Store it as a typed field:

    property_id: physical.mass
    datatype: quantity
    value: 12.5
    unit: kg
    value_status: measured
    valid_time: 2026-12-25
    source_ref: measurement:example-001

Useful property families:

- **Physical:** mass, length, volume, density, charge, temperature, position, velocity.
- **Chemical/material:** composition, phase, material class, concentration, bonding or mixture status.
- **Visual:** measured colour coordinates, colour space, illuminant/observer and the separate human-readable colour label.
- **Biological:** taxon, life stage, reproductive mode, gamete type where applicable, ploidy, mating type, phenotype, habitat and ecological role.
- **Computational:** type, bit width, representation, coordinate frame, precision, memory layout and algorithmic complexity.

Always retain datatype, unit (where relevant), measurement method, valid time, uncertainty and provenance. “Red” is a useful label but is not a reproducible colour measurement. A material label is not a chemical formula. A species label does not determine every trait of every individual.

## 6. Biology: model taxonomy as a classification graph

For cellular life, NCBI uses three domains: **Archaea, Bacteria and Eukaryota**. Plants, animals and fungi are eukaryotic lineages; Bacteria is a domain, not the same rank as plants, animals or fungi. Viruses are handled separately as acellular entities in NCBI's taxonomy. Typical named ranks include kingdom, phylum, class, order, family, genus and species; subspecies and many other ranks may also appear. Real taxonomies contain unranked clades and are revised over time.

LUMINI should therefore model taxonomy as versioned, sourced subtaxon_of edges with an explicit rank, not as one rigid list of required boxes. Store the taxonomy provider and release/snapshot date. For a taxon record keep at minimum: stable external taxon ID, scientific name, rank, parent ID, synonym/name-status information and source.

### Sex and reproduction are not one universal binary property

Do not assume that every organism has a male/female pair of individuals. The relevant biology differs across animals, plants, fungi and microorganisms. Bacterial cell division, for instance, is not adequately represented by a universal male/female field. Use domain-specific, optional properties such as reproductive mode, gamete type, mating type, ploidy, life stage and sex expression, with values such as unknown, not_applicable or not_observed where appropriate. Keep biological variables distinct from grammatical gender and social identity.

## 7. The vector analogy: useful, approximate, never authoritative

A well-known distributional embedding example is:

    vector(king) - vector(man) + vector(woman) ≈ vector(queen)

The reverse direction can be described approximately as:

    vector(queen) - vector(woman) + vector(man) ≈ vector(king)

This is a pattern learned from co-occurrence statistics in a particular corpus and model. It is not a logical identity, universal law, dictionary definition or reliable way to infer an individual's attributes. Analogies vary by training data, language, model, time and bias.

**LUMINI rule:** use vectors to propose candidate senses, find similar passages and retrieve possible relations. Use the symbolic concept graph, definitions, typed constraints and cited evidence to decide what may be asserted. If they disagree, preserve the disagreement and ask for review; do not silently let the embedding overrule the ontology.

## 8. Suggested resolution pipeline

1. Tokenize the surface form, preserving offsets and language.
2. Segment known LUMINI morphemes using the declared morphology inventory.
3. Look up lexical entries and candidate senses.
4. Parse syntax and identify semantic roles.
5. Link senses to stable concept IDs.
6. Resolve entities and typed attributes in the current context.
7. Check units, ranges, type constraints, time and provenance.
8. Retrieve optional embedding neighbours as candidate interpretations.
9. Return the best-supported interpretation, alternatives and ambiguity/confidence markers.
10. If several materially different interpretations remain, ask a clarifying question instead of guessing.

## 9. Standards and source alignment

- Universal Dependencies provides cross-linguistic part-of-speech, lemma, morphology features and dependency relations. It is a useful annotation reference, not a complete grammar for LUMINI: https://universaldependencies.org/u/overview/morphology.html
- OntoLex-Lemon is a community specification for linking lexical entries and senses to ontologies. Use it as an interoperability mapping, not as the LUMINI source of truth: https://www.w3.org/community/ontolex/
- NCBI Taxonomy documents domains, ranks, clades and name status: https://www.ncbi.nlm.nih.gov/datasets/docs/v2/data-processing/taxonomy-processing/taxonomy/
- SI quantities and units should align to the BIPM SI Brochure: https://www.bipm.org/en/publications/si-brochure
- Chemical names and terms should link to the relevant IUPAC resources rather than inventing a second chemical nomenclature: https://goldbook.iupac.org/

## 10. Governance and tests

Every record carries separate axes:

- epistemic status: FACT, MODEL, HYPOTHESIS, OPEN, FICTION_GAME, PROJECT_DEFINITION;
- maturity: PROPOSED, EXPERIMENTAL, REVIEWED, CANONICAL, DEPRECATED;
- software status: PLANNED, PROTOTYPE, IMPLEMENTED, UNIT_TESTED, VERIFIED;
- provenance: source, licence, version, date, author/agent role and transformation;
- change effort C0–C4 and dependency criticality D0–D4 from v0.1 governance.

Minimum test set: unique IDs; no dangling concept or entity references; relation domain/range checks; unit compatibility; no conflation of grammatical gender and biological traits; no unsupported taxonomic rank assumptions; ambiguity tests; phrase round-trips; migration tests for existing v0.1 root/morphology records.

**Promotion rule:** an AI-generated proposal, a high vector-similarity score, XP or a passing unit test cannot make a term canonical by itself. Independent linguistic/scientific review and human comprehension tests are required.
