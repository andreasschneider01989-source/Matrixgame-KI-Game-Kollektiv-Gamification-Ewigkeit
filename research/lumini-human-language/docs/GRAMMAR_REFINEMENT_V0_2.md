# LUMINI Grammar Refinement — v0.2 proposal

**Status:** PROPOSED / EXPERIMENTAL. v0.1 remains the active compatibility baseline until explicit review and migration.

## 1. Design goals

LUMINI should be easy to pronounce and learn, easy to parse, expressive enough for science and simulation, extensible without uncontrolled exceptions, and able to reveal rather than hide ambiguity.

The goal is not to imitate Latin, English or any one language. Borrow useful design principles: transparent word formation, explicit semantic roles, compact regular morphology, predictable word order and a machine-readable parse. Latin is useful for studying inflection and derivation; English for auxiliaries and analytic tense; Mandarin for how grammatical information can be expressed without inflection. No language is the perfect model for all functions.

## 2. Preserve v0.1 while extending it

Keep the seven legacy roots and the v0.1 proposed surface inventory:

- roots: Lu, Mi, Na, Ke, So, Ta, Ve;
- derivational endings: -a noun, -e adjective, -o verb, -i adverb, -u agent noun;
- inflection: -s plural, -t past, -n future;
- no negation before the verb; ka clause-initial yes/no question;
- default subject–verb–object order; adjective before noun; adverb before verb.

These forms are still experimental. A v0.2 grammar must not quietly reinterpret existing v0.1 strings.

## 3. Four layers of grammar

1. **Morphology:** how roots, derivational affixes and inflection combine into a word form.
2. **Syntax:** how word forms combine into clauses and phrases.
3. **Semantic roles:** who does what to whom, where, when, with what instrument and under which conditions.
4. **Pragmatics/discourse:** reference, topic, focus, speaker intent, quoted material and conversational repair.

The parser should emit both a syntax tree and a typed ConceptFrame. Do not try to encode every scientific property into a suffix.

## 4. Semantic roles: ordered default, explicit when needed

Keep SVO as the short everyday default. For scientific or complex sentences, test a reserved set of stand-alone role particles (all are **new proposals**, not canonical roots):

| Particle | Candidate role | Notes |
|---|---|---|
| aga | AGENT | entity initiating or controlling an action |
| pati | PATIENT / THEME | entity affected or moved |
| dati | RECIPIENT / BENEFICIARY | entity receiving something |
| loka | LOCATION | spatial or abstract location |
| insta | INSTRUMENT | tool or means |
| causa | CAUSE | causal source; distinguish from correlation |

Particles are whitespace-delimited tokens, not suffixes. They bind the nearest complete constituent in the same clause, unless explicit grouping says otherwise. The final binding rule still needs a grammar test suite; do not implement a guess.

Illustrative form:

    aga So-u Na-o pati Ke-a.

Intended frame: the perceiving agent changes the structure. A plain SVO version remains available when no role ambiguity exists. A parser should reject or flag duplicated/contradictory roles rather than silently choose one.

## 5. Clause operators and scope

v0.1 already proposes no and ka. v0.2 should specify their scope and extend only after tests:

- negation: which predicate or clause is negated?
- question: yes/no question versus content question;
- quantification: all, some, none, exactly one;
- modality: possible, necessary, permitted, intended;
- conditional: antecedent and consequent;
- time: tense, duration, interval and reference time;
- aspect: ongoing, completed, repeated or habitual action;
- coordination: how two clauses or noun phrases are joined.

These should be separate grammatical operators with stable IDs. Avoid using the same token for quantification, conjunction and ordinary content vocabulary. The v0.2 proposal deliberately leaves unreviewed particle spellings unassigned until the inventory can be tested for collisions and learnability.

## 6. Ambiguity and repair

Every clause should expose:
- its token sequence and morphology segmentation;
- one or more parse candidates with syntax relations;
- resolved lexical sense IDs;
- semantic role links;
- operator scope;
- entity references and units;
- unresolved references and confidence/evidence status.

If the phrase admits materially different readings (attachment, pronoun antecedent, scope, lexical polysemy, unit or coordinate-frame confusion), preserve the alternatives and ask for clarification. Do not generate a fluent but unsupported translation.

## 7. ConceptFrame v0.2 extension proposal

The v0.1 ConceptFrame remains valid. Candidate added fields (subject to schema review):

- clause_id and parent_clause_id;
- roles[]: role, concept/entity reference, source token span;
- operators[]: negation, quantifier, modality, conditional and their scope;
- time: tense, aspect, reference interval;
- measurements[]: quantity kind, value, unit, uncertainty and coordinate frame;
- interpretations[]: alternative sense/parse with confidence and rationale;
- provenance[]: source text, translator/parser version and review state.

The ConceptFrame is descriptive data, not executable code. A separate reviewed adapter may later map only supported, validated frames into the existing technical LUMINI DSL.

## 8. Translation as sense-preserving transformation

Do not translate one word at a time and concatenate. Translate at sense and phrase level:

1. identify intended concept and sense;
2. preserve semantic roles and quantifier/negation scope;
3. map to target-language grammar;
4. generate a natural phrase;
5. show any loss of nuance, ambiguity or missing equivalent.

For learning quests, show the morphemes, gloss, natural translation and one counterexample. German, English and Latin can be used as initial bridge languages. Latin phrases remain provisional until independent review.

## 9. Flow-resistance metrics

Treat “Flusswiderstand” as a project metric, not a physical law. Candidate observable indicators:

- unresolved sense rate per 100 clauses;
- role-attachment disagreement rate;
- unit/type errors per model;
- translation round-trip semantic drift;
- number of clarification/repair turns;
- edit distance or time required to repair a misunderstood instruction;
- unsupported-grammar rejection rate;
- human comprehension and retention after a delay.

The objective is not to eliminate every clarification. A well-placed question is cheaper than an invented assumption. Optimise for correct shared understanding, not merely fewer words or faster output.

## 10. Acceptance tests before any v0.2 promotion

- every v0.1 phrase parses identically under the compatibility grammar;
- morphology order and suffix conflicts are rejected clearly;
- agent/patient inversion changes the semantic frame when roles are explicit;
- negation and question scope are tested with minimal pairs;
- quantified and conditional examples have deterministic parses;
- ambiguous attachments return alternatives;
- quantities reject incompatible units;
- German/English/Latin translations preserve roles, negation and quantity;
- human participants can explain each example in their own words.

Only after independent review and field trials may a proposal move from EXPERIMENTAL to REVIEWED.
