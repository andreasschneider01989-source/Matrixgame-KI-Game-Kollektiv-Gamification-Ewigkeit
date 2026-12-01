import { readFile } from "node:fs/promises";
import { runSocialStrategySuite, serializeSocialSuite } from "./repeated-interaction-simulation.mjs";

const scenarioPath = process.argv[2] ?? new URL("./scenarios/repeated-dilemma-v1.json", import.meta.url);
const scenario = JSON.parse(await readFile(scenarioPath, "utf8"));
process.stdout.write(serializeSocialSuite(runSocialStrategySuite(scenario)));
