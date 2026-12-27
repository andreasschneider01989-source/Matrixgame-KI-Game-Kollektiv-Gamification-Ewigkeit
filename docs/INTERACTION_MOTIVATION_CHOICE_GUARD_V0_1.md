# Matrixgame — Interaction, Motivation & Choice Guard v0.1

**Version:** 0.1.0  
**Status:** Proposed model + local deterministic prototype  
**Implementation scope:** `matrixgame-protocol/choice-guard.js` and its Node.js tests  
**Not implemented:** browser automation, email or messaging integrations, monitoring, purchases, subscription cancellation, or autonomous contact with other people.

> Make the useful action easier. Make the costly or consequential action clearer. Keep the final choice with the person.

## 1. Why this module exists

Digital interactions can help people coordinate, learn, work and build relationships. The same interaction can also create pressure: a prominent button, urgency wording, an unclear free trial, an automatic renewal, an obligation to respond, guilt, or a request for payment details.

The module treats interaction as a decision process with a **human choice gate**. It aims to reduce avoidable cognitive and administrative work while preserving informed consent, the ability to decline, and a clear route to pause or exit.

It connects:
- the existing Karma Ledger proposal (contribution evidence and private reflections);
- the Communication Coordination schema (preferences, receipt acknowledgements, explicit agreements, revocable delegation);
- the motivation and learning quest model;
- consumer-choice protection for trials and recurring payments;
- a local deterministic rules engine.

This is a product and research design, not legal advice or a psychological diagnosis.

## 2. Evidence and design anchors

### Consumer choice and subscription transparency

- **EU Digital Services Act, Article 25:** online platforms must not design their interfaces to deceive or manipulate users or materially impair free and informed decisions. The recitals discuss unequal prominence of choices, repeated prompting, and making cancellation more difficult than sign-up. Applicability depends on the service and legal context; this design uses it as a product guardrail, not as a universal legal verdict. Source: https://eur-lex.europa.eu/eli/reg/2022/2065/oj/eng
- **German BGB § 312j:** before a paid online order, relevant information must be presented clearly and the final button must clearly communicate a payment obligation. Source: https://www.gesetze-im-internet.de/bgb/__312j.html
- **German BGB § 312k:** for covered continuing paid contracts concluded through a website, a continuously available and easily accessible cancellation function is required, with a confirmation step and confirmation of receipt. Exceptions apply. Source: https://www.gesetze-im-internet.de/bgb/__312k.html
- **BGH / Hessian consumer information, November 2026:** the obligation to provide an easy cancellation route can also be relevant when a paid subscription is concluded through an app. This is a jurisdiction-specific and fact-specific legal development; see the explanation and cited judgment I ZR 243/25: https://verbraucherfenster.hessen.de/ihr-gutes-recht/vertragsrecht/aufgepasst-bei-der-kuendigung-von-smartphone-apps
- **German Consumer Advice Centre:** trial memberships can convert into paid memberships; record the price, duration, renewal and cancellation terms before starting. Source: https://www.verbraucherzentrale.de/wissen/digitale-welt/onlinedienste/singleboersen-12-tipps-fuer-die-partnersuche-im-netz-23039

### Motivation and gamification

A 2024 meta-analysis and systematic review of 35 gamified educational interventions (about 2,500 participants) found a small average effect on intrinsic motivation, with more pronounced effects on perceived autonomy and relatedness; competence gains were smaller. The findings do not justify assuming that every reward system works. They support testing autonomy, useful feedback and social connection while checking for pressure and unintended effects. Source: https://link.springer.com/article/10.1007/s11423-023-10337-7

## 3. Interaction model

The common flow is:

~~~text
SIGNAL / OFFER / MESSAGE / TASK
              |
              v
       CAPTURE THE CONTEXT
              |
              v
     DISCLOSE COSTS & EFFECTS
              |
              v
       DETECT PRESSURE CUES
              |
              v
      PRESENT NEUTRAL OPTIONS
        /       |        \
     ACCEPT   DEFER     DECLINE
        \       |        /
              v
       HUMAN DECISION GATE
              |
              v
   OPTIONAL EXECUTION / RECORD
              |
              v
      REVIEW, EXIT OR REVOKE
~~~

The agent may explain, compare, summarize, flag missing details and prepare drafts. It may not silently accept a trial, enter payment details, subscribe, purchase, send an interpersonal message, or make another consequential external change.

## 4. Core variables and types

| Variable | Type | Meaning |
|---|---|---|
| `interaction_id` | String | Stable local record ID |
| `interaction_type` | Enum | subscription_offer / interpersonal_message / work_offer / learning_quest / general_request |
| `created_at` | ISO DateTime | Capture timestamp |
| `visibility` | Enum | private / shared_opt_in |
| `source_status` | Enum | provider_terms_verified / user_supplied / unverified / unknown |
| `product_name` | String | Name of offered service |
| `trial_days` | Integer | Trial duration |
| `trial_price_minor` | Integer | Trial price in minor currency units (e.g. cents) |
| `currency` | ISO-like 3-letter String | Currency, e.g. EUR |
| `payment_method_required` | Boolean | Whether payment data is requested before/during trial |
| `auto_renew` | Boolean | Whether the offer renews automatically |
| `renewal_price_minor` | Integer / null | Amount at renewal |
| `renewal_interval` | Enum / null | weekly / monthly / quarterly / yearly / other |
| `first_charge_at` | ISO DateTime / null | First expected paid charge |
| `cancellation_method` | String / null | Disclosed cancellation route |
| `cancellation_url` | URI / null | Direct cancellation information |
| `terms_url` | URI | Primary terms source |
| `pressure_flags` | Array of Enum | Heuristic signals requiring human review |
| `human_decision` | Enum | not_decided / request_information / defer / decline / accept_after_review |
| `agent_permission` | Enum | none / summarize / draft_only / user_approved_send |
| `retention` | Enum | session_only / user_saved / delete_after_review |

Money uses integer minor units to avoid floating-point rounding. Unknown information stays unknown; no price, charge date, or cancellation term is guessed.

## 5. Free-trial / subscription guard

Before an offer is marked ready for a human review, it needs:
- product/service name;
- trial duration and trial price;
- currency;
- whether payment details are required;
- whether the trial renews automatically;
- terms URL;
- if it renews: renewal amount, interval, first charge time and cancellation method.

The engine returns:
- `INVALID_DATA` — provided values have invalid types or formats;
- `BLOCKED_MISSING_DISCLOSURE` — essential information is missing;
- `READY_FOR_HUMAN_REVIEW` — the disclosure fields exist; this is not a recommendation or consent.

A warning is shown when a free trial still requires payment details or auto-renews. The user should verify the actual provider terms and record a cancellation reminder only after deciding to proceed. A reminder is an aid, not a substitute for understanding the contract.

**Example from a hypothetical offer:** a 14-day, €0 trial that asks for a payment method and renews at €19.99 per month must display the first charge date and cancellation route before it is considered decision-ready. It is still the user's decision whether the service is worth it.

## 6. Pressure-cue detector: limited and cautious

The first rule-based prototype looks for explicit wording patterns such as:
- urgency: “nur heute”, “letzte Chance”, countdowns;
- scarcity: “nur noch zwei Plätze”;
- guilt: “wenn du mich wirklich magst”, “du enttäuschst mich”;
- authority pressure: “du musst mir vertrauen”, “keine Fragen stellen”.

A detected cue means **review this wording**, not “the sender is manipulative”. A missed cue does not prove that the interaction is neutral. The detector cannot infer intent, mental state, truthfulness or coercion from text alone.

The UI should always offer balanced actions in comparable prominence: accept / request information / defer / decline. Decline must not require more work than accept.

## 7. Communication agent protocol

Agent capabilities are staged:

| Capability | Default | Required safeguard |
|---|---|---|
| Summarize a message the user supplied | Off until enabled | Private to the account owner |
| Classify request type or urgency | Off until enabled | Explain uncertainty; do not infer motives |
| Draft a reply | Off until enabled | User reviews and edits |
| Suggest a calendar slot | Off until enabled | No event created without user instruction |
| Send a reply | Disabled by default | Explicit per-message human approval |
| Shared mediation between people | Disabled | Separate informed opt-in by every participant |

A neutral receipt acknowledgement may be enabled by the account owner. It must not imply agreement, promise a response time, or reveal private information.

For interpersonal messages, silence is ambiguous. A request remains `pending` until an explicit event changes it. Elapsed time alone is not a state transition and does not create Karma penalties. A person can decline, pause, block or withdraw.

## 8. Motivation protocol

The motivation model is not a dopamine meter and does not infer neurotransmitter levels, “alpha status”, trust in God, consciousness or mental state. It is a design checklist for making learning and useful action easier.

| Variable | Type | Preferred design |
|---|---|---|
| `user_chosen` | Boolean | Goal is selected by the learner |
| `goal` | String | Personally meaningful outcome |
| `task_scope` | Enum | micro / short / medium |
| `estimated_effort_minutes` | Integer | Visible effort estimate |
| `observable_success_criterion` | String | What a learner can demonstrate |
| `difficulty_fit` | Self-report / enum | Too easy / suitable / too hard / unsure |
| `choice_count` | Integer | Number of meaningful alternatives |
| `feedback_mode` | Enum | explanatory / example / peer review / none |
| `social_component_opt_in` | Boolean | Social support is optional |
| `breaks_allowed` | Boolean | Pauses are allowed |
| `no_penalty_for_pause` | Boolean | No loss for taking a break |
| `streak_penalty` | Boolean | Must remain false |
| `variable_reward_pressure` | Boolean | Must remain false |
| `recovery_margin_minutes` | Integer | Planned buffer/rest |

Keep autonomy, competence feedback, relatedness and recovery as separate dimensions. Do not combine them into a single score for a person's worth or mental state.

Useful mechanics: small finishable quests, clear next steps, visible progress artifacts, user-selected challenge level, optional collaboration, and a deliberate stop point.

Forbidden mechanics: guilt notifications, punitive streak loss, endless scroll, surprise billing, random reward loops designed to prolong engagement, social-pressure rankings, and hiding the decline or exit path.

## 9. Karma protocol

Karma has separate ledgers; it must not reward persuasion that overrides another person's choice.

Contribution XP is awarded only for a recognized contribution type with a human-reviewed evidence artifact. Example rules:
- reproducible question: 5 XP;
- sourced synthesis: 10 XP;
- reproducible test: 15 XP;
- accepted accessibility/documentation work: 15 XP;
- reviewed code/model improvement: 20 XP;
- independent reproduction: 20 XP;
- accepted release-quality contribution: 25 XP.

No XP or penalty is given for another person's silence, delay, refusal, pause, blocking or rest. Do not reward message volume, click-through rate, conversion, intimate disclosure, sexual activity, time online or pressure tactics.

Social reflection remains private by default and describes the user's own experience: observation, interpretation, feeling, need, request and uncertainty. Do not turn named family members, friends or romantic contacts into public reputation scores.

## 10. TypeScript-style interface sketch

This is an interface sketch for future adapters; the runnable MVP is CommonJS JavaScript in `choice-guard.js`.

The runnable module exports four stateless classes. Persistent record shapes are defined separately in [choice-guard.schema.json](../matrixgame-protocol/choice-guard.schema.json), [motivation-quest.schema.json](../matrixgame-protocol/motivation-quest.schema.json), and [contribution-karma-event.schema.json](../matrixgame-protocol/contribution-karma-event.schema.json).

~~~javascript
const {
  ChoiceGuardEngine,
  CommunicationCoordinator,
  MotivationProtocol,
  ContributionKarmaLedger
} = require("./choice-guard");

const choiceGuard = new ChoiceGuardEngine();
const communication = new CommunicationCoordinator();
const motivation = new MotivationProtocol();
const karma = new ContributionKarmaLedger();

choiceGuard.assessOffer(offer);
choiceGuard.inspectMessage(messageText);
communication.transition("pending", "acknowledge");
motivation.assessQuest(quest);
karma.award(reviewedContribution);
~~~


~~~typescript
type HumanDecision =
  | "not_decided"
  | "request_information"
  | "defer"
  | "decline"
  | "accept_after_review";

type OfferStatus =
  | "INVALID_DATA"
  | "BLOCKED_MISSING_DISCLOSURE"
  | "READY_FOR_HUMAN_REVIEW";

interface SubscriptionOffer {
  product_name: string;
  trial_days: number;
  trial_price_minor: number;
  currency: string;
  payment_method_required: boolean;
  auto_renew: boolean;
  renewal_price_minor: number | null;
  renewal_interval: "weekly" | "monthly" | "quarterly" | "yearly" | "other" | null;
  first_charge_at: string | null;
  cancellation_method: string | null;
  cancellation_url: string | null;
  terms_url: string;
}

interface InteractionGuard {
  assessOffer(offer: SubscriptionOffer): OfferStatus;
  detectPressureSignals(text: string): string[];
  proposeNeutralOptions(): HumanDecision[];
}

interface CommunicationAgent {
  summarize(userSuppliedMessage: string): string;
  draftReply(context: string, goal: string): string;
  sendOnlyAfterExplicitApproval(draftId: string, approval: HumanApproval): Promise<void>;
}

interface MotivationQuest {
  goal: string;
  user_chosen: boolean;
  breaks_allowed: boolean;
  no_penalty_for_pause: boolean;
  observable_success_criterion: string;
}
~~~

## 11. API boundary and event record

MVP functions:
- `assessOffer(offer)`
- `detectPressureSignals(text)`
- `createInteractionGuardReport(input)`
- `transitionContactState(currentState, explicitEvent)`
- `assessMotivationQuest(quest)`
- `awardContributionXp(event)`

The event record should contain only the minimum needed fields:
- record ID and schema version;
- event time;
- user-chosen interaction purpose;
- evidence/status and source;
- human decision, if any;
- explicit scope and expiry for any agent permission.

Private conversation text, payment details, passwords, recovery codes, health details and other sensitive information must not be stored in public repository artifacts. The current module has no network access and creates no account-level persistence.

## 12. Test plan and MVP acceptance criteria

- [x] Incomplete trial disclosures are blocked.
- [x] A complete offer is only marked ready for human review.
- [x] Payment-method requirement and auto-renewal are surfaced as warnings.
- [x] Pressure wording is flagged as a review prompt, not proof.
- [x] Contact state changes require explicit events.
- [x] Silence, decline, pause and rest receive no points or penalties.
- [x] Verified contribution XP is deterministic.
- [x] Motivation quests require user choice, stop option, breaks and no pause penalty.
- [x] External actions are never automated by this module.
- [ ] Validate `choice-guard.schema.json` with a Draft 2020-12 JSON Schema validator in CI.
- [ ] Add property-based tests for malformed prices, currencies, timestamps and state transitions.
- [ ] Add a neutral comparison UI with equal prominence for accept / ask / defer / decline.
- [ ] Add user-controlled local storage, export and deletion only after a threat model and privacy review.

## 13. References

- EU Digital Services Act, Article 25: https://eur-lex.europa.eu/eli/reg/2022/2065/oj/eng
- BGB § 312j: https://www.gesetze-im-internet.de/bgb/__312j.html
- BGB § 312k: https://www.gesetze-im-internet.de/bgb/__312k.html
- Hessian consumer information on app subscriptions and BGH I ZR 243/25 (November 2026): https://verbraucherfenster.hessen.de/ihr-gutes-recht/vertragsrecht/aufgepasst-bei-der-kuendigung-von-smartphone-apps
- Verbraucherzentrale, trial memberships and online dating subscriptions: https://www.verbraucherzentrale.de/wissen/digitale-welt/onlinedienste/singleboersen-12-tipps-fuer-die-partnersuche-im-netz-23039
- Li, Hew & Du (2024), gamification, autonomy, relatedness and competence: https://link.springer.com/article/10.1007/s11423-023-10337-7

**Maturity:** MODEL / PROTOTYPE. The JavaScript rules are executable locally and tested, but not a validated psychological instrument, consumer-law checker, messaging agent, browser extension or production payment guard.
