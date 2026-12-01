import { readFile } from "node:fs/promises";
import { generateScenario } from "./seeded-scenario-generator.mjs";
import { runScenarioV2, summarizeRuns } from "./survival-simulation-v2.mjs";

const staticPaths = [
  new URL("../scenarios/open-field-v1.json", import.meta.url),
  new URL("../scenarios/narrow-corridor-v1.json", import.meta.url),
  new URL("../scenarios/resource-poor-v1.json", import.meta.url),
  new URL("../scenarios/resource-rich-v1.json", import.meta.url),
  new URL("../scenarios/obstacle-maze-v1.json", import.meta.url)
];
const scenarios = await Promise.all(staticPaths.map(async path => JSON.parse(await readFile(path, "utf8"))));
const generated = [42, 1337, 2026].map(seed => generateScenario(seed));
const runs = [...scenarios, ...generated].map(scenario => runScenarioV2(scenario));
process.stdout.write(JSON.stringify({
  schemaVersion: "2.0.0", experiment: "LIFE_QUEST_014",
  generatorVersion: generated[0].generatorVersion,
  scenarios: runs.map(run => run.scenario.id),
  rawRuns: runs, aggregate: summarizeRuns(runs)
}, null, 2) + "\n");
