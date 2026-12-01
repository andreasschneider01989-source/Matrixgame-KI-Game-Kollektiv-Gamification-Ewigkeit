import { readFile } from "node:fs/promises";
import { buildObservationEnvelope } from "./observation-envelope.mjs";

const scenarioUrl = new URL("./scenarios/perception-corridor-v1.json", import.meta.url);
const scenario = JSON.parse(await readFile(scenarioUrl, "utf8"));
const profiles = scenario.profiles.map(profile => {
  const envelope = buildObservationEnvelope({
    worldState: scenario.worldState,
    agent: scenario.agent,
    inbox: scenario.inbox,
    profile
  });
  const observationJson = JSON.stringify(envelope.observations);
  return {
    profileId: profile.id,
    enabledChannels: [...profile.channels].sort(),
    visibleLocalResources: envelope.observations.local?.resources.length ?? null,
    knownStaticResourceMarkers: envelope.observations.map?.resourceMarkers.length ?? null,
    visibleLiveResources: envelope.observations.liveWorld?.activeResources.length ?? null,
    receivedMessages: envelope.observations.messages?.length ?? null,
    observationBytes: Buffer.byteLength(observationJson)
  };
});

process.stdout.write(JSON.stringify({
  schemaVersion: "1.0.0",
  experiment: "LIFE_QUEST_016",
  scenario: { id: scenario.id, seed: scenario.seed },
  profiles
}, null, 2) + "\n");
