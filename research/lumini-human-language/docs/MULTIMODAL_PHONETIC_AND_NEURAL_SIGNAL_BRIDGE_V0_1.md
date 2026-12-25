# LUMINI Multimodal, Phonetic and Neural Signal Bridge v0.1

**Status:** PROPOSED / EXPERIMENTAL  
**Purpose:** connect spoken language, writing systems, timing codes, measured audio features and neural-network observables without collapsing them into one representation.

## 1. One meaning, multiple non-equivalent layers

```text
Physical utterance / written mark
    -> acquisition (microphone, camera, keyboard)
    -> encoded signal (PCM, compressed audio, Unicode text)
    -> measured features (timing, spectrum, pitch, formants, gesture)
    -> phonetic/orthographic analysis (IPA, graphemes, Morse, UTF-8)
    -> lexical + morphological + syntactic analysis
    -> ConceptFrame (meaning)
    -> IntentFrame (requested communicative act)
    -> permission-checked action or response
```

A layer may inform another, but there is no universal one-to-one mapping between a waveform, phoneme, character, token ID, concept, emotion, thought or action.

## 2. Writing and transmission codes

- **Unicode code point:** an abstract coded character value.
- **Grapheme cluster:** a user-perceived text unit; it may contain multiple code points.
- **UTF-8 byte sequence:** a variable-length encoding of Unicode code points. ASCII values U+0000–U+007F retain their one-byte values in UTF-8.
- **ASCII:** a 7-bit character code, not a complete modern multilingual writing system.
- **Morse:** a timing-based code for characters using signal elements and spacing. It is not a phonetic alphabet and does not encode semantic meaning by itself.
- **LLM tokenizer:** a model-specific mapping from text to token IDs; not a universal character set or grammar.
- **Compiler lexer:** recognizes tokens defined by a particular formal language; distinct from an LLM tokenizer.

For every text import preserve the exact Unicode string, declared encoding, normalization form if applied, and source bytes/hash when permitted. Do not silently strip Romanian diacritics (ă, â, î, ș, ț) or Latin macrons/breves. Normalization is a reversible, recorded transformation where possible.

## 3. Phonetics and articulatory representation

Use the International Phonetic Alphabet (IPA) as a well-established notation for speech sounds. At the segment level, useful fields include:

- IPA symbol and language/dialect context;
- consonant place of articulation (e.g. bilabial, dental, alveolar, velar);
- manner (e.g. plosive, fricative, nasal, approximant);
- voicing and phonation;
- vowel height, backness and rounding;
- stress, tone, length and syllable boundary;
- phoneme/allophone distinction and source/reviewer.

Example: [p] is normally described as a voiceless bilabial plosive. That is a phonetic description, not a meaning or emotion label.

**Articulatory motion is not fully recoverable from a normal audio recording.** Tongue position and movement may require special measurements (e.g. ultrasound tongue imaging, electromagnetic articulography or palate-based methods); camera observations have their own limitations and consent requirements. Store such measurements only when the method, calibration, participant consent and purpose are documented.

## 4. Audio and prosody features

Treat a recording as a time-indexed signal with acquisition metadata:

- codec/container, sample rate (Hz), sample format/bit depth, channels, duration and clipping checks;
- source clock, segment timestamps and time alignment;
- fundamental-frequency estimate F0 (Hz), with voiced/unvoiced status and method;
- formant centre frequencies and bandwidths (Hz), with analysis method;
- amplitude/intensity feature and unit; use dB SPL only when the recording chain is calibrated, otherwise label it as relative or arbitrary units;
- speech rate (e.g. syllables/second or words/minute) and the precise counting method;
- pause duration, overlap and speech-onset timing;
- optional spectral measures such as centroid, tilt or MFCCs, including extraction settings and version.

Praat's data model illustrates that pitch and formant tracks are time-sampled estimates, and formant frames can carry centre frequency and bandwidth. These are measurements or algorithmic estimates, not direct semantic labels.

MP3 is perceptual, lossy audio coding: some signal detail is discarded or represented at reduced precision according to psychoacoustic coding. An MP3 file is therefore not the untouched original acoustic waveform. Use a lossless, consented source recording when precise acoustic analysis matters.

## 5. Do not infer mental states from a single acoustic feature

Pitch, loudness, speaking rate, pauses, spectral shape and voice quality can be affected by many factors: language, phonetic content, speaker physiology, microphone placement, background noise, speaking style, fatigue, illness, emotion and measurement choices.

Therefore:
- never define "anger", "happiness", "truthfulness", intelligence or personality as a fixed F0/intensity formula;
- do not convert an acoustic feature into a medical or psychological conclusion;
- any affect label remains an optional, context-bound INTERPRETATION / HYPOTHESIS with method, uncertainty and human correction;
- keep a neutral transcript and measured features separate from any interpretation.

## 6. Neural-network and biological measurement layers

These are related research domains, not interchangeable signal spaces.

### LLM / artificial neural network observables

A model activation is a numeric tensor associated with a specified model, layer, token position and inference context. To make such data interpretable, record architecture/model version, layer index, tokenization, position, tensor shape, extraction method and privacy classification. An activation is not automatically a human-readable concept, a thought, a brain signal or evidence of consciousness. Linear probes, activation clustering and feature attribution can be useful research tools, but their conclusions need validation on held-out examples and controls.

### Biological neuroscience measurements

EEG, MEG, fMRI, EMG and articulatory imaging measure different physical phenomena at different temporal/spatial resolutions. Each requires modality-specific units, preprocessing, artifact checks, participant consent and domain review. An EEG time series is not an LLM hidden-state vector; a neural-network layer is not a biological brain layer. Cross-domain comparisons should be explicit mathematical comparisons of defined features, not claims of identity.

Personal brain, voice or video measurements are sensitive data. This open-source proposal contains no real participant recordings or neural traces. Keep any future participant data private by default and export only reviewed, consented, de-identified material.

## 7. Spirituality, metaphor and subjective experience

The Matrixgame can accommodate spiritual traditions, personal meaning, ritual, wonder, fictional cosmologies and speculative models as valuable cultural or creative material. It should record them in a separate narrative/experience lane:

- `SUBJECTIVE_REPORT`: what a participant says they experienced or believe;
- `METAPHOR`: an explanatory image or analogy;
- `TRADITIONAL_CLAIM`: an attributed teaching or historical claim;
- `HYPOTHESIS`: a testable proposal;
- `FICTION_GAME`: an intentionally imagined world rule.

These are not interchangeable with instrument measurements or scientific facts. A spiritual meaning may be important without being an experimentally verified physical mechanism. Never infer a participant's religion, belief, diagnosis or identity from voice, face or writing style.

## 8. SignalFrame → ConceptFrame → IntentFrame

Reuse the existing SignalFrame schema for observed source segments and optional measurements. Link those records to:

- **ConceptFrame:** what the utterance or text means, including alternative parses and semantic roles;
- **IntentFrame:** whether the speaker is asking, asserting, requesting, comparing, translating, measuring, simulating, correcting or authorizing an operation.

Neither frame executes code. An existing action resolver still checks permissions, schemas, allow-lists, budgets and human approval.

## 9. Example feature record (illustrative, not measured)

```json
{
  "segment_id": "seg.synthetic.001",
  "kind": "PROSODY_OBSERVATION",
  "start_ms": 120,
  "end_ms": 840,
  "speaker_ref": "speaker.synthetic.a",
  "speaker_attribution": "ANONYMIZED",
  "features": [
    {
      "name": "f0_median",
      "value": null,
      "unit": "Hz",
      "method": "Praat pitch tracker; parameters must be recorded"
    },
    {
      "name": "speech_rate",
      "value": null,
      "unit": "syllables/second",
      "method": "manual or validated syllable alignment"
    }
  ]
}
```

Null means no measurement has been made; never substitute an illustrative number and call it a real observation.

## 10. Initial research quests

1. Separate Unicode code point, UTF-8 bytes, grapheme cluster and model token.
2. Encode/decode a short ASCII test and verify the bytes independently.
3. Compare a Morse character sequence with its written character and timing boundaries.
4. Describe [p] using articulatory features.
5. Distinguish F0 from formant frequencies.
6. Explain why calibrated SPL differs from relative amplitude.
7. Identify which features are lost or altered by MP3 perceptual coding.
8. Compare an LLM activation record with an EEG record without equating their meanings.
9. Separate an observed gesture from an interpretation of intent.
10. Label a spiritual or fictional claim in the correct epistemic lane.

## 11. References

- International Phonetic Association, official IPA chart: https://www.internationalphoneticassociation.org/content/chart
- W3C Internationalization, character encoding basics: https://www.w3.org/International/questions/qa-what-is-encoding
- W3C, Internationalization Best Practices: https://www.w3.org/TR/2026/NOTE-international-specs-20260716/
- ITU-R Recommendation M.1677-1, International Morse code: https://www.itu.int/rec/R-REC-M.1677-1-200910-I/
- Praat manual, Pitch: https://praat.org/manual/Pitch.html
- Praat manual, Formant: https://praat.org/manual/Formant.html
- Library of Congress, MP3 / MPEG Layer III format description: https://www.loc.gov/preservation/digital/formats/fdd/fdd000012.shtml
- W3C PROV Data Model (provenance entities, activities and agents): https://www.w3.org/TR/prov-dm/

These references define notations, formats and measurement objects; they do not prove that a given feature identifies emotion, thought, personality or consciousness.
