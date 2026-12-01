export const SOCIAL_POLICIES = Object.freeze(["TIT_FOR_TAT", "FORGIVER", "DEFECTOR"]);
export const ACTIONS = Object.freeze(["COOPERATE", "DEFECT"]);

function validateHistory(history) {
  if (!Array.isArray(history)) throw new Error("history must be an array.");
  for (const entry of history) {
    if (!entry || !ACTIONS.includes(entry.selfAction) || !ACTIONS.includes(entry.opponentAction)) {
      throw new Error("History entries require valid selfAction and opponentAction.");
    }
  }
}

/**
 * Pure strategy proposal. The policy sees only its own recorded interaction history.
 * FORGIVER retaliates once after an opponent defection, then returns to cooperation.
 */
export function proposeSocialAction(policy, history = []) {
  if (!SOCIAL_POLICIES.includes(policy)) throw new Error("Unknown social policy: " + policy);
  validateHistory(history);

  if (policy === "DEFECTOR") return "DEFECT";
  if (history.length === 0) return "COOPERATE";

  const last = history[history.length - 1];
  if (policy === "TIT_FOR_TAT") return last.opponentAction;

  if (policy === "FORGIVER") {
    return last.opponentAction === "DEFECT" && last.selfAction === "COOPERATE"
      ? "DEFECT"
      : "COOPERATE";
  }

  throw new Error("Unsupported social policy: " + policy);
}
