/**
 * Small, inspectable decision layer for the gravity workbench.
 * These rules are engineering heuristics, not an empirically calibrated
 * prediction model and not a claim about real-world probabilities.
 */
export function evaluateSimulation(metrics, config, limits = {}) {
  const driftLimit = limits.driftLimit ?? 1e-4;
  const closeFactor = limits.closeFactor ?? 2.5;
  const closeThreshold = Math.max(config.softening * closeFactor, 0.02);
  const reasons = [];

  const finiteCoreMetrics = [metrics.total, metrics.energyDrift, metrics.momentum].every(Number.isFinite);
  const validPairDistance = metrics.minDistance === null || Number.isFinite(metrics.minDistance);
  if (!finiteCoreMetrics || !validPairDistance) {
    return {
      status: "HALT",
      title: "Simulation anhalten",
      action: "reset",
      reason: "Mindestens ein Messwert ist nicht endlich. Zustand und Eingaben prüfen.",
      reasons: ["Nicht-endlicher Messwert erkannt."]
    };
  }
  if (metrics.energyDrift > driftLimit) {
    reasons.push("Relativer Energie-Drift liegt über dem eingestellten Grenzwert.");
    reasons.push("Ein kleinerer Integrationsschritt kann den Diskretisierungsfehler reduzieren.");
    return {
      status: "REVIEW",
      title: "Numerische Prüfung empfohlen",
      action: "halve-dt",
      reason: "Zeitintegration prüfen; Δt halbieren und den Lauf erneut vergleichen.",
      reasons
    };
  }
  if (metrics.minDistance !== null && metrics.minDistance < closeThreshold) {
    reasons.push("Zwei Körper befinden sich nahe beieinander; die Dynamik kann schnell variieren.");
    if (config.softening === 0) reasons.push("Ohne Softening ist das Punktmassenpotential am Zusammenfallen singulär.");
    return {
      status: "CAUTION",
      title: "Nahbegegnung beobachten",
      action: "halve-dt",
      reason: "Kleinere Zeitschritte wählen und die minimale Distanz weiter beobachten.",
      reasons
    };
  }
  return {
    status: "CONTINUE",
    title: "Lauf innerhalb der Prüfregeln",
    action: "none",
    reason: "Die aktuell definierten numerischen Prüfregeln melden keinen Eingriff.",
    reasons: ["Energie-Drift und Nahbegegnungsgrenze liegen innerhalb der eingestellten Regeln."]
  };
}
