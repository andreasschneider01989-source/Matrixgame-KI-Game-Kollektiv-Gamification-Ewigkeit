'use strict';

/*
 * OMNI × Matrixgame — Life Systems teaching models v0.1.0
 * Deterministic educational models only. They are NOT biological,
 * medical, lifespan, fertility, mental-health or cancer-risk predictors.
 */
(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.MatrixgameLifeModels = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  const clamp = (n, min = 0, max = 100) => Math.max(min, Math.min(max, Number.isFinite(n) ? n : min));
  const round = n => Math.round(n * 10) / 10;
  const MODES = Object.freeze(['mosaic', 'continuum', 'regulative']);

  function normalizeDevelopment(input = {}) {
    const mode = MODES.includes(input.mode) ? input.mode : 'continuum';
    const cells = [1, 2, 4, 8].includes(Number(input.cells)) ? Number(input.cells) : 4;
    return {
      cells, mode,
      isolatedPotential: clamp(Number(input.isolatedPotential ?? 70)),
      groupSupport: clamp(Number(input.groupSupport ?? 65)),
      regulation: clamp(Number(input.regulation ?? 60)),
      heterogeneity: clamp(Number(input.heterogeneity ?? 25)),
      cellLoss: clamp(Number(input.cellLoss ?? 1), 0, Math.max(0, cells - 1))
    };
  }

  function simulateDevelopment(input = {}) {
    const s = normalizeDevelopment(input);
    const modeFactor = { mosaic: 0.25, continuum: 0.6, regulative: 0.9 }[s.mode];
    const basePotential = s.isolatedPotential * 0.5 + s.groupSupport * 0.25 + s.regulation * 0.25;
    const compensation = (s.groupSupport * 0.4 + s.regulation * 0.6) * modeFactor;
    const lossFraction = s.cells ? s.cellLoss / s.cells : 0;
    const resilienceIndex = clamp(basePotential * (1 - lossFraction) + compensation * lossFraction);
    const asymmetryIndex = clamp(s.heterogeneity * 0.7 + (100 - s.regulation) * 0.3);
    return {
      inputs: s, remainingCells: Math.max(0, s.cells - s.cellLoss),
      basePotentialIndex: round(basePotential), resilienceIndex: round(resilienceIndex),
      asymmetryIndex: round(asymmetryIndex),
      interpretation: s.mode === 'mosaic'
        ? 'Mosaic-Modus: frühe Festlegung ist im Spielmodell stark; Zellverlust lässt sich nur begrenzt ausgleichen.'
        : s.mode === 'regulative'
          ? 'Regulativer Modus: der Gruppenkontext kann einen Teil des Verlusts ausgleichen.'
          : 'Kontinuums-Modus: Potenzial, Zellunterschiede und Gruppenkontext wirken zusammen; keine harte Entweder-oder-Grenze.',
      caveat: 'Illustrative Indizes, keine gemessenen Embryo-Wahrscheinlichkeiten. Menschliche und tierische Befunde dürfen nicht gleichgesetzt werden.'
    };
  }

  function normalizeAging(input = {}) {
    return {
      telomereStart: clamp(Number(input.telomereStart ?? 70)),
      divisions: clamp(Number(input.divisions ?? 20), 0, 60),
      telomerase: clamp(Number(input.telomerase ?? 20)),
      damageStart: clamp(Number(input.damageStart ?? 25)),
      damagePerDivision: clamp(Number(input.damagePerDivision ?? 1.2), 0, 5),
      repairCapacity: clamp(Number(input.repairCapacity ?? 55)),
      immuneClearance: clamp(Number(input.immuneClearance ?? 35))
    };
  }

  function simulateAgingRepair(input = {}) {
    const s = normalizeAging(input);
    const attrition = s.divisions * 1.35 * (1 - s.telomerase / 100);
    const telomereReserve = clamp(s.telomereStart - attrition);
    const accumulatedDamage = clamp(s.damageStart + s.divisions * s.damagePerDivision * 0.45 - s.divisions * s.repairCapacity * 0.012);
    const checkpointSignal = clamp((100 - telomereReserve) * 0.55 + accumulatedDamage * 0.45);
    const persistentSenescenceSignal = clamp(checkpointSignal * (1 - s.immuneClearance / 100));
    const escapeTradeoffSignal = clamp((s.telomerase / 100) * accumulatedDamage * 0.85);
    return {
      inputs: s, telomereReserve: round(telomereReserve), accumulatedDamage: round(accumulatedDamage),
      checkpointSignal: round(checkpointSignal), persistentSenescenceSignal: round(persistentSenescenceSignal),
      escapeTradeoffSignal: round(escapeTradeoffSignal),
      interpretation: 'Mehr Telomerase hält den Telomer-Vorrat im Toy-Modell länger aufrecht. Bei gleichzeitigem Schaden kann das aber auch die Umgehung einer Zellteilungsbremse illustrieren. Seneszenz kann nützlich und schädlich sein.',
      caveat: 'Keine Prognose für Alter, Krebs, Lebenserwartung, einzelne Personen oder einen konkreten Zelltyp. Es fehlen reale Einheiten, Zelltyp, Genetik, Immunumgebung und viele Mechanismen.'
    };
  }

  function normalizeBudget(input = {}) {
    let maintenance = clamp(Number(input.maintenance ?? 45));
    let defense = clamp(Number(input.defense ?? 35));
    const sum = maintenance + defense;
    if (sum > 100) {
      const scale = 100 / sum;
      maintenance = round(maintenance * scale);
      defense = round(defense * scale);
    }
    return { maintenance, defense, growth: round(100 - maintenance - defense) };
  }

  function simulateResourceBudget(input = {}) {
    const b = normalizeBudget(input);
    return {
      allocation: b, repairInvestmentIndex: round(b.maintenance * 0.85),
      defenseInvestmentIndex: round(b.defense * 0.9), growthInvestmentIndex: round(b.growth),
      interpretation: 'Das Budget macht einen Zielkonflikt sichtbar: In diesem Toy-Modell konkurrieren Wartung/Reparatur, Schutz und Wachstum um begrenzte Ressourcen. Es gibt keinen universell optimalen Anteil.',
      caveat: 'Kein biologisches Fitness-, Reproduktions- oder Gesundheitsmodell. Evolutionäre Konzepte wie disposable soma und antagonistische Pleiotropie erklären mögliche Trade-offs, nicht eine bewusste Planung der Evolution.'
    };
  }

  return Object.freeze({version:'0.1.0',normalizeDevelopment,simulateDevelopment,normalizeAging,simulateAgingRepair,normalizeBudget,simulateResourceBudget});
});
