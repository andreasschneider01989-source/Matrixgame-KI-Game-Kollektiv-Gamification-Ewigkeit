const LABELS = new Set([
  "FACT_MEASUREMENT", "MODEL", "HYPOTHESIS", "FORECAST", "DECISION", "FICTION_GAME_MODEL",
]);
const PRIVACY = new Set(["public", "internal", "restricted", "contains-personal-data"]);
const FORMATS = new Set(["json", "markdown"]);
const text = value => typeof value === "string" && value.trim().length > 0;
const record = value => value !== null && typeof value === "object" && !Array.isArray(value);
const strings = value => Array.isArray(value) && value.every(text);
const exactKeys = (value, allowed, path, errors) => {
  for (const key of Object.keys(value)) if (!allowed.includes(key)) errors.push(`${path}: unknown field "${key}"`);
};
export function validateVisionPackage(pkg) {
  const errors = [];
  if (!record(pkg)) return { valid: false, errors: ["package: expected object"] };
  exactKeys(pkg, ["schemaVersion","packageId","version","title","summary","audience","goals","evidenceLabels","architecture","dependencies","openQuestions","provenance","license","privacy","export"], "package", errors);
  if (pkg.schemaVersion !== "vision-package.v1") errors.push("schemaVersion: unsupported version");
  for (const key of ["packageId","title","summary","license"]) if (!text(pkg[key])) errors.push(`${key}: expected non-empty string`);
  if (typeof pkg.version !== "string" || !/^\d+\.\d+\.\d+$/.test(pkg.version)) errors.push("version: expected semantic version x.y.z");
  if (!strings(pkg.audience) || pkg.audience.length === 0) errors.push("audience: expected non-empty string array");
  if (!Array.isArray(pkg.goals) || pkg.goals.length === 0) errors.push("goals: expected non-empty array");
  else pkg.goals.forEach((goal, i) => {
    const path = `goals[${i}]`;
    if (!record(goal)) { errors.push(`${path}: expected object`); return; }
    exactKeys(goal, ["id","description","status","acceptanceCriteria"], path, errors);
    for (const key of ["id","description"]) if (!text(goal[key])) errors.push(`${path}.${key}: expected non-empty string`);
    if (!["proposed","active","blocked","completed"].includes(goal.status)) errors.push(`${path}.status: unsupported status`);
    if (goal.acceptanceCriteria !== undefined && !strings(goal.acceptanceCriteria)) errors.push(`${path}.acceptanceCriteria: expected string array`);
  });
  if (!Array.isArray(pkg.evidenceLabels) || pkg.evidenceLabels.length === 0 || pkg.evidenceLabels.some(label => !LABELS.has(label)) || new Set(pkg.evidenceLabels).size !== pkg.evidenceLabels.length) errors.push("evidenceLabels: expected unique supported evidence labels");
  for (const key of ["architecture","dependencies","openQuestions"]) if (!strings(pkg[key])) errors.push(`${key}: expected string array`);
  if (!record(pkg.provenance)) errors.push("provenance: expected object");
  else {
    exactKeys(pkg.provenance, ["sourceRepository","sourceRefs","createdAt","maintainer"], "provenance", errors);
    for (const key of ["sourceRepository","createdAt","maintainer"]) if (!text(pkg.provenance[key])) errors.push(`provenance.${key}: expected non-empty string`);
    if (Number.isNaN(Date.parse(pkg.provenance.createdAt))) errors.push("provenance.createdAt: invalid date");
    if (pkg.provenance.sourceRefs !== undefined && !strings(pkg.provenance.sourceRefs)) errors.push("provenance.sourceRefs: expected string array");
  }
  if (!PRIVACY.has(pkg.privacy)) errors.push("privacy: unsupported classification");
  if (!record(pkg.export)) errors.push("export: expected object");
  else {
    exactKeys(pkg.export, ["formats","lossPolicy"], "export", errors);
    if (!Array.isArray(pkg.export.formats) || pkg.export.formats.length === 0 || pkg.export.formats.some(format => !FORMATS.has(format))) errors.push("export.formats: expected supported non-empty format array");
    if (pkg.export.lossPolicy !== "report-unsupported-fields-never-silently-drop") errors.push("export.lossPolicy: unsupported loss policy");
  }
  return { valid: errors.length === 0, errors };
}
