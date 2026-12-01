import { readFile } from "node:fs/promises";
import { runSurvivalComparison, serializeComparison } from "./survival-simulation.mjs";

const scenarioPath = process.argv[2] ?? new URL("./scenarios/corridor-forage-v1.json", import.meta.url);
const scenario = JSON.parse(await readFile(scenarioPath, "utf8"));
const result = runSurvivalComparison(scenario);
process.stdout.write(serializeComparison(result));
