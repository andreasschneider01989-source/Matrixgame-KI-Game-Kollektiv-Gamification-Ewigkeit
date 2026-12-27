"use strict";

/**
 * Matrixgame Choice Guard v0.1
 * Deterministic local prototype. No network, browser control, purchase,
 * contact monitoring, or message sending is performed by this module.
 * Flags are review prompts, not proof of manipulation or intent.
 */

const CONTACT_TRANSITIONS = Object.freeze({
  pending: Object.freeze({
    acknowledge: "acknowledged",
    need_time: "needs_time",
    decline: "declined",
    withdraw: "withdrawn",
    resolve: "resolved"
  }),
  acknowledged: Object.freeze({
    need_time: "needs_time",
    decline: "declined",
    withdraw: "withdrawn",
    resolve: "resolved"
  }),
  needs_time: Object.freeze({
    acknowledge: "acknowledged",
    decline: "declined",
    withdraw: "withdrawn",
    resolve: "resolved"
  })
});

const XP_RULES = Object.freeze({
  clear_reproducible_question: 5,
  sourced_synthesis: 10,
  reproducible_test: 15,
  accepted_accessibility_or_docs: 15,
  reviewed_code_or_model: 20,
  independent_reproduction: 20,
  accepted_release_contribution: 25
});

const PRESSURE_PATTERNS = Object.freeze({
  urgency: /\b(nur heute|jetzt sofort|sofort handeln|letzte chance|läuft ab|countdown|limited time|act now|hurry)\b/i,
  scarcity: /\b(nur noch \d+|letzte \d+|begrenzte plätze|nur \d+ plätze|limited spots|only \d+ left)\b/i,
  guilt: /\b(wenn du mich wirklich|du enttäuschst|lass mich nicht hängen|du schuldest mir|if you really care|don't let me down)\b/i,
  authority_pressure: /\b(du musst mir vertrauen|keine fragen stellen|alle machen das|everyone is doing it)\b/i
});

function isNonEmptyString(value) {
  return typeof value === "string" && value.trim().length > 0;
}

function assessOffer(offer) {
  if (!offer || typeof offer !== "object" || Array.isArray(offer)) {
    throw new TypeError("offer must be an object");
  }
  const required = [
    "product_name", "trial_days", "trial_price_minor", "currency",
    "payment_method_required", "auto_renew", "terms_url"
  ];
  const missing = required.filter((key) => offer[key] === undefined || offer[key] === null || offer[key] === "");

  if (offer.auto_renew === true) {
    for (const key of ["renewal_price_minor", "renewal_interval", "first_charge_at", "cancellation_method"]) {
      if (offer[key] === undefined || offer[key] === null || offer[key] === "") missing.push(key);
    }
  }

  const invalid = [];
  if (offer.trial_days !== undefined && (!Number.isInteger(offer.trial_days) || offer.trial_days < 0)) invalid.push("trial_days");
  if (offer.trial_price_minor !== undefined && (!Number.isInteger(offer.trial_price_minor) || offer.trial_price_minor < 0)) invalid.push("trial_price_minor");
  if (offer.currency !== undefined && !/^[A-Z]{3}$/.test(String(offer.currency))) invalid.push("currency");
  if (offer.payment_method_required !== undefined && typeof offer.payment_method_required !== "boolean") invalid.push("payment_method_required");
  if (offer.auto_renew !== undefined && typeof offer.auto_renew !== "boolean") invalid.push("auto_renew");
  if (offer.auto_renew === true && offer.renewal_price_minor !== undefined &&
      (!Number.isInteger(offer.renewal_price_minor) || offer.renewal_price_minor < 0)) invalid.push("renewal_price_minor");
  if (offer.terms_url !== undefined && offer.terms_url !== "" && !/^https:\/\//i.test(String(offer.terms_url))) invalid.push("terms_url_https");
  if (offer.cancellation_url && !/^https:\/\//i.test(String(offer.cancellation_url))) invalid.push("cancellation_url_https");

  const pressure = detectPressureSignals(offer.presentation_text || "");
  const warnings = [];
  if (offer.payment_method_required === true) warnings.push("payment_method_required_even_if_trial_is_free");
  if (offer.auto_renew === true) warnings.push("automatic_renewal_disclosed");
  if (pressure.flags.length) warnings.push("presentation_contains_pressure_signals_review_wording");
  if (offer.source_status && offer.source_status !== "provider_terms_verified") warnings.push("offer_terms_not_independently_verified");

  return {
    status: invalid.length ? "INVALID_DATA" : missing.length ? "BLOCKED_MISSING_DISCLOSURE" : "READY_FOR_HUMAN_REVIEW",
    missing_fields: [...new Set(missing)],
    invalid_fields: [...new Set(invalid)],
    warnings,
    pressure_signals: pressure.flags,
    requires_human_decision: true,
    agent_may_accept: false,
    agent_may_enter_payment_details: false,
    agent_may_click_purchase_or_subscribe: false,
    note: "A complete disclosure is not a recommendation. The person decides after reviewing price, renewal, payment and cancellation terms."
  };
}

function detectPressureSignals(text) {
  const value = typeof text === "string" ? text : "";
  const flags = Object.entries(PRESSURE_PATTERNS)
    .filter(([, pattern]) => pattern.test(value))
    .map(([name]) => name);
  return {
    flags,
    interpretation: flags.length
      ? "REVIEW_PROMPT_NOT_PROOF: wording contains signals that deserve a deliberate human review."
      : "NO_RULE_FLAGGED: this simple heuristic cannot establish that the wording is neutral."
  };
}

function transitionContactState(currentState, explicitEvent) {
  if (!isNonEmptyString(currentState) || !isNonEmptyString(explicitEvent)) {
    throw new TypeError("currentState and explicitEvent must be non-empty strings");
  }
  const next = CONTACT_TRANSITIONS[currentState]?.[explicitEvent];
  if (!next) {
    throw new Error("Transition not allowed; silence or elapsed time is not an event.");
  }
  return {
    previous_state: currentState,
    state: next,
    event: explicitEvent,
    automated_from_silence: false
  };
}

function awardContributionXp(event) {
  if (!event || typeof event !== "object") throw new TypeError("event must be an object");
  if (["non_response", "decline", "pause", "rest"].includes(event.kind)) {
    return { xp: 0, awarded: false, reason: "No points or penalties for silence, refusal, pause or rest." };
  }
  const amount = XP_RULES[event.kind];
  const verified = event.evidence_status === "human_reviewed" && isNonEmptyString(event.artifact_uri);
  if (!amount || !verified) {
    return { xp: 0, awarded: false, reason: "Contribution requires a recognized type, review status and an evidence-linked artifact." };
  }
  return {
    xp: amount,
    awarded: true,
    ledger: "contribution_xp",
    value_class: "GAME",
    ruleset: "matrixgame-karma-0.1.0",
    evidence: event.artifact_uri
  };
}

function assessMotivationQuest(quest) {
  if (!quest || typeof quest !== "object") throw new TypeError("quest must be an object");
  const requiredTrue = ["user_chosen", "clear_stop_option", "breaks_allowed", "no_penalty_for_pause"];
  const missing = requiredTrue.filter((key) => quest[key] !== true);
  if (!isNonEmptyString(quest.goal)) missing.push("goal");
  if (quest.streak_penalty === true) missing.push("streak_penalty_must_be_false");
  if (quest.variable_reward_pressure === true) missing.push("variable_reward_pressure_must_be_false");
  return {
    status: missing.length ? "NEEDS_DESIGN_CHANGE" : "AUTONOMY_SUPPORTING_DRAFT",
    missing_requirements: missing,
    dimensions: {
      autonomy: quest.user_chosen === true,
      competence_feedback: isNonEmptyString(quest.observable_success_criterion),
      relatedness: quest.social_component_opt_in === true ? "OPT_IN" : "NOT_REQUIRED",
      recovery: quest.breaks_allowed === true && quest.no_penalty_for_pause === true
    },
    single_motivation_score: null,
    note: "Keep autonomy, competence feedback, relatedness and recovery separate; this is a design check, not a psychological measurement."
  };
}

function createInteractionGuardReport(input) {
  if (!input || typeof input !== "object") throw new TypeError("input must be an object");
  const pressure = detectPressureSignals(input.message_text || "");
  const offer = input.offer ? assessOffer({ ...input.offer, presentation_text: input.message_text || input.offer.presentation_text || "" }) : null;
  return {
    interaction_id: input.interaction_id || "local-review",
    pressure_signals: pressure,
    offer_review: offer,
    recommended_state: offer && offer.status !== "READY_FOR_HUMAN_REVIEW"
      ? "PAUSE_AND_REQUEST_DISCLOSURE"
      : pressure.flags.length
        ? "PAUSE_FOR_HUMAN_REVIEW"
        : "PRESENT_NEUTRAL_OPTIONS",
    automatic_external_action: false,
    note: "This report supports a choice; it never accepts, subscribes, pays, contacts another person or sends a message."
  };
}

class ChoiceGuardEngine {
  assessOffer(offer) {
    return assessOffer(offer);
  }

  inspectMessage(text) {
    return detectPressureSignals(text);
  }

  inspectInteraction(input) {
    return createInteractionGuardReport(input);
  }
}

class CommunicationCoordinator {
  transition(currentState, explicitEvent) {
    return transitionContactState(currentState, explicitEvent);
  }
}

class MotivationProtocol {
  assessQuest(quest) {
    return assessMotivationQuest(quest);
  }
}

class ContributionKarmaLedger {
  award(event) {
    return awardContributionXp(event);
  }
}

module.exports = {
  CONTACT_TRANSITIONS,
  XP_RULES,
  assessOffer,
  detectPressureSignals,
  transitionContactState,
  awardContributionXp,
  assessMotivationQuest,
  createInteractionGuardReport,
  ChoiceGuardEngine,
  CommunicationCoordinator,
  MotivationProtocol,
  ContributionKarmaLedger
};
