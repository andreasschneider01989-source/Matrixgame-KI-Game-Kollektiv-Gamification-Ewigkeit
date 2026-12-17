# Disease Cards 01–02: Cholera and Rabies

**Matrixgame learning atlas — first two cards**  
**Status:** educational summary; not a diagnostic or treatment guideline

These two contrasting infections demonstrate why prevention and early care must be matched to the biological mechanism. The goal is to learn the chain of cause and protection, not to memorize frightening details.

## Card 01 — Cholera

**FACT — Core mechanism**

Cholera is an acute diarrhoeal infection caused by *Vibrio cholerae* in contaminated food or water. In severe cases, the loss of water and electrolytes can cause life-threatening dehydration. WHO notes that most people have mild or moderate illness, while severe cases require rapid medical treatment. Oral rehydration solution is central to treatment; severe dehydration requires intravenous fluids and clinical care.

### The six learning layers

**1. Language and logic**

- *Infection* means that an infectious agent enters and establishes itself in a host.
- *Toxin* is a substance produced by an organism that can disrupt normal biological functions.
- *Dehydration* is a deficit of body water; electrolyte loss can occur at the same time.
- Do not use “diarrhoea” and “cholera” as synonyms. Many diseases cause diarrhoea; diagnosis requires appropriate clinical assessment.

**Quest:** explain the difference between symptom, cause, mechanism, complication, and intervention in one short paragraph.

**2. Mathematics**

Use a transparent causal chain:

\`fluid loss over time → net body-fluid deficit → reduced circulating volume → risk of circulatory compromise\`

A teaching model may track a normalized fluid-balance variable:

\`balance(t+1) = clamp(balance(t) + intake(t) - loss(t), 0, 1)\`

This is a conceptual simulation variable, not a medical formula or a way to estimate an individual patient's condition. Do not invent incidence, mortality, or personal risk values when the source provides none.

**Quest:** compare two synthetic scenarios with identical initial conditions but different delays before care. Report assumptions and uncertainty.

**3. Physics**

Water and dissolved substances move across biological barriers. Severe fluid loss can reduce the volume available to maintain circulation. The important distinction is between water being present in the environment and water being retained and distributed appropriately inside the body.

**Quest:** draw a simple flow diagram linking intestinal fluid loss, circulating volume, blood pressure, and tissue perfusion.

**4. Chemistry**

Electrolytes are charged particles such as sodium, potassium, and chloride. Their distribution contributes to fluid balance, electrical signalling, and muscle function. Oral rehydration solution works because water and salts are supplied in a form that supports intestinal absorption.

**Quest:** identify the roles of water, sodium, glucose, and other electrolytes at a conceptual level. Do not turn this into a recipe or a substitute for clinical treatment.

**5. Biology**

The intestinal lining is a selective barrier. Cholera toxin interferes with normal ion transport in intestinal cells, which can drive substantial water loss into the gut. The body then faces both fluid and electrolyte deficits.

**Quest:** label the chain: bacterium → toxin effect → intestinal transport change → fluid loss → dehydration risk.

**6. Psychology and public health**

A person may underestimate a rapidly worsening illness, especially when early symptoms appear familiar. Clear public information, safe water, sanitation, oral rehydration access, and quick referral all matter. Severe diarrhoea, inability to keep fluids down, marked weakness, confusion, or signs of severe dehydration warrant urgent medical assessment.

**Quest:** design a short, calm public-health message that explains why quick access to treatment matters without using fear or blame.

### System-level lesson

Cholera is not just a microbiology problem. It is also a water, sanitation, logistics, communication, and access-to-care problem. In the collective simulator, the most meaningful levers are prevention, clean water, timely recognition, treatment access, and resilient healthcare capacity.

## Card 02 — Rabies

**FACT — Core mechanism**

Rabies is a viral zoonosis. After a risky animal exposure, the infection can reach the central nervous system. Once clinical symptoms appear, rabies is almost invariably fatal. However, prompt post-exposure prophylaxis can prevent disease. WHO recommends immediate thorough wound washing and urgent medical assessment after a potentially relevant bite or scratch; vaccination and, when indicated, rabies immunoglobulin or monoclonal antibodies are part of professional post-exposure care.

### The six learning layers

**1. Language and logic**

- *Zoonosis* is an infection naturally transmitted between animals and humans.
- *Exposure* is a contact that may carry infection risk; not every animal contact is an exposure.
- *Post-exposure prophylaxis* means preventive medical measures after a possible exposure but before symptoms develop.
- Symptoms are not a safe trigger for waiting in suspected rabies exposure.

**Quest:** distinguish an ordinary animal encounter, a possible exposure, clinical symptoms, and the post-exposure prevention window.

**2. Mathematics**

The decision structure is time-sensitive:

\`possible exposure → risk assessment → immediate professional evaluation → indicated prophylaxis\`

A model can represent the delay between exposure and medical assessment. It must not predict an individual's outcome from invented probabilities. The key educational point is that timely prevention can interrupt the causal path before clinical disease appears.

**Quest:** compare two synthetic care pathways: same hypothetical exposure, different care delay. Measure only process time and whether the correct referral gate was reached.

**3. Physics**

The nervous system is an information and control network. Nerve cells transmit electrochemical signals, allowing coordinated perception, movement, swallowing, and autonomic control. Damage to neural function can disrupt systems that normally operate automatically.

**Quest:** map the nervous system as a network of connected control functions, without trying to simulate real rabies neuroinvasion.

**4. Chemistry**

Neural signalling depends on ion gradients, membrane potentials, and chemical messengers. Viral infection can alter cell function and trigger inflammation. The learning goal is to understand why nervous-system function depends on carefully regulated electrical and chemical processes.

**Quest:** label the roles of ion gradients, membrane signalling, and immune response. No viral engineering or experimental pathogen work is part of this quest.

**5. Biology**

Rabies virus can move from a bite or scratch site toward the central nervous system. The risk is unusual because a person may initially feel well while the disease process is developing. This is why medical prevention must happen promptly after a potentially relevant exposure.

**Quest:** connect animal health, exposure prevention, wound care, vaccination, and clinical assessment in a One Health diagram.

**6. Psychology and public health**

People may delay seeking help because a wound looks small, the animal has disappeared, or the person feels healthy. A clear message should reduce hesitation and make the next step obvious.

**Quest:** write a concise safety message: after a potentially relevant bite or scratch, wash the wound thoroughly with soap and water for at least 15 minutes and seek urgent medical advice. Do not wait for symptoms.

### System-level lesson

Rabies demonstrates that the best intervention may occur before illness is visible. The collective game should reward timely referral, accessible vaccination, veterinary prevention, and trustworthy communication — not the number of cases “defeated” after the fact.

## Comparison — two different protection strategies

| Dimension | Cholera | Rabies |
|---|---|---|
| Main vulnerable system | Intestinal fluid and electrolyte balance | Nervous system |
| Key danger | Rapid fluid and electrolyte loss | Progression toward central nervous system disease |
| High-value protection | Safe water, sanitation, rapid rehydration and care | Immediate assessment and indicated post-exposure prophylaxis |
| System bottleneck | Water, sanitation, rehydration access, clinical capacity | Recognition of exposure, rapid referral, vaccine and immunoglobulin access |
| Game lesson | Restore essential flows | Act before the critical threshold |

## Source references

- WHO, [Cholera fact sheet](https://www.who.int/news-room/fact-sheets/detail/Cholera), 29 September 2026.
- WHO, [Cholera outbreaks — questions and answers](https://www.who.int/news-room/questions-and-answers/item/cholera-outbreaks), 29 September 2026.
- WHO, [Rabies fact sheet](https://www.who.int/news-room/fact-sheets/detail/rabies), 17 September 2026.

**Important:** these cards teach mechanisms and protection principles. They do not diagnose disease, give individual treatment instructions, replace professional medical advice, or model pathogen propagation.
