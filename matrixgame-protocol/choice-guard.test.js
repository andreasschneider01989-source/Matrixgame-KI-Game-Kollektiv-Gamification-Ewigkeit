"use strict";

const test = require("node:test");
const assert = require("node:assert/strict");
const guard = require("./choice-guard");

const completeOffer = {
  product_name: "Example learning app",
  trial_days: 14,
  trial_price_minor: 0,
  currency: "EUR",
  payment_method_required: true,
  auto_renew: true,
  renewal_price_minor: 1999,
  renewal_interval: "monthly",
  first_charge_at: "2027-01-10T00:00:00+01:00",
  cancellation_method: "In-app cancellation button",
  cancellation_url: "https://example.org/cancel",
  terms_url: "https://example.org/terms",
  source_status: "provider_terms_verified"
};

test("blocks incomplete free-trial disclosures", () => {
  const result = guard.assessOffer({ product_name: "App", trial_days: 30, trial_price_minor: 0, currency: "EUR" });
  assert.equal(result.status, "BLOCKED_MISSING_DISCLOSURE");
  assert.ok(result.missing_fields.includes("payment_method_required"));
  assert.equal(result.agent_may_accept, false);
});

test("complete offer is only ready for a human review", () => {
  const result = guard.assessOffer(completeOffer);
  assert.equal(result.status, "READY_FOR_HUMAN_REVIEW");
  assert.ok(result.warnings.includes("payment_method_required_even_if_trial_is_free"));
  assert.equal(result.agent_may_click_purchase_or_subscribe, false);
});

test("flags urgency and guilt wording without treating it as proof", () => {
  const result = guard.detectPressureSignals("Nur heute! Letzte Chance. Wenn du mich wirklich magst, klick jetzt.");
  assert.ok(result.flags.includes("urgency"));
  assert.ok(result.flags.includes("guilt"));
  assert.match(result.interpretation, /NOT_PROOF/);
});

test("contact request only changes after an explicit event", () => {
  assert.equal(guard.transitionContactState("pending", "acknowledge").state, "acknowledged");
  assert.throws(() => guard.transitionContactState("pending", "timeout"), /silence or elapsed time/);
});

test("no XP is awarded or deducted for silence, refusal, pause or rest", () => {
  for (const kind of ["non_response", "decline", "pause", "rest"]) {
    const result = guard.awardContributionXp({ kind });
    assert.equal(result.xp, 0);
    assert.equal(result.awarded, false);
  }
});

test("verified reproducible contribution earns deterministic game XP", () => {
  const result = guard.awardContributionXp({
    kind: "reproducible_test",
    evidence_status: "human_reviewed",
    artifact_uri: "https://github.com/example/project/pull/42"
  });
  assert.equal(result.xp, 15);
  assert.equal(result.value_class, "GAME");
});

test("motivation quest requires autonomy, pause and recovery controls", () => {
  const result = guard.assessMotivationQuest({
    goal: "Learn a small Java feature",
    user_chosen: true,
    clear_stop_option: true,
    breaks_allowed: true,
    no_penalty_for_pause: true,
    streak_penalty: false,
    variable_reward_pressure: false,
    observable_success_criterion: "One passing unit test"
  });
  assert.equal(result.status, "AUTONOMY_SUPPORTING_DRAFT");
  assert.equal(result.single_motivation_score, null);
});

test("external actions are never automated", () => {
  const report = guard.createInteractionGuardReport({ offer: completeOffer, message_text: "Free trial" });
  assert.equal(report.automatic_external_action, false);
  assert.equal(report.offer_review.agent_may_accept, false);
});

test("reusable engine classes expose the same deterministic rules", () => {
  const engine = new guard.ChoiceGuardEngine();
  const coordinator = new guard.CommunicationCoordinator();
  const motivation = new guard.MotivationProtocol();
  const ledger = new guard.ContributionKarmaLedger();

  assert.equal(engine.assessOffer(completeOffer).status, "READY_FOR_HUMAN_REVIEW");
  assert.equal(coordinator.transition("pending", "decline").state, "declined");
  assert.equal(motivation.assessQuest({
    goal: "Complete one test",
    user_chosen: true,
    clear_stop_option: true,
    breaks_allowed: true,
    no_penalty_for_pause: true,
    streak_penalty: false,
    variable_reward_pressure: false,
    observable_success_criterion: "One passing test"
  }).status, "AUTONOMY_SUPPORTING_DRAFT");
  assert.equal(ledger.award({
    kind: "reproducible_test",
    evidence_status: "human_reviewed",
    artifact_uri: "https://github.com/example/project/pull/42"
  }).xp, 15);
});

