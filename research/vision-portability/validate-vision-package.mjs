import { readFile } from "node:fs/promises";
import { validateVisionPackage } from "./vision-package-contract.mjs";
const pkg = JSON.parse(await readFile(new URL("../../examples/vision-package.matrixgame.v1.json", import.meta.url), "utf8"));
const result = validateVisionPackage(pkg);
process.stdout.write(JSON.stringify({
  schemaVersion: "vision-package-validation-result.v1",
  packageId: pkg.packageId,
  packageVersion: pkg.version,
  ...result,
  boundary: "offline fixture validation only; no external contacts, profiling or resource commitments",
}, null, 2) + "\n");
if (!result.valid) process.exitCode = 1;
