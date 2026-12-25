# Start here

This repository is an evolving collection of Matrixgame / Collective AI Game concepts, prototypes, research notes, and historical source material. It is **not one finished, integrated simulator**. A proposal or transcript is not proof of implemented or validated functionality.

## Find your way

- [README](README.md): project status and current direction.
- [Documentation index](docs/INDEX.md): selected topics, files, and short descriptions.
- [AI reading guide](docs/AI_READING_GUIDE.md): evidence labels, privacy, and summarization guidance.
- [`llms.txt`](llms.txt): compact machine-readable orientation.
- [Game protocol](matrixgame-protocol/README.md): local prototype and its deployment boundaries.

## Development continuity

- [Development Orchestration & Continuity](docs/DEVELOPMENT_ORCHESTRATION_AND_CONTINUITY.md): read this first when continuing implementation; it contains the session-start protocol, verified task sequence, dependency checks, and next-step policy.

## Selected concrete artifacts

- [`MatrixgameBoulderDash.java`](MatrixgameBoulderDash.java): standalone Java Swing grid-game prototype.
- [`modellierung_des_kollektiven_bewusstseins.py`](modellierung_des_kollektiven_bewusstseins.py): Python model derived from a notebook; its assumptions are not automatically empirically validated.

Historical files may be repetitive and can include speculative claims or sensitive personal information. Verify claims against current code and reliable sources; do not copy private/contact/health details into summaries or indexes. See the [AI reading guide](docs/AI_READING_GUIDE.md).

## MatrixGameDemo V2 (Java, added 2026-12-22)

- [`java/MatrixGameDemo-V2/README.md`](java/MatrixGameDemo-V2/README.md): improved standalone Java Swing prototype based on `MatrixGameDemo.java` (2026-12-21, unchanged). Fixes the original's 16 compile errors, replaces merge-on-collision with elastic mass/impulse collisions, adjusts attack ranges, and adds 3D oblique projection with a Z axis, cursor-centered zoom, velocity vectors, speed controls, team kills and an event log. Includes a headless `SimTest` (8 checks, all passing). Review via draft PR; manual Swing playtest still pending.
