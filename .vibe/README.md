# Mistral Vibe permission profile

This folder contains a project-scoped, reviewable permission profile for Mistral Vibe.

## Intended behavior

- Default policy: `smart-approve`. Safe routine calls can proceed without repeated prompts; risky or ambiguous calls still require confirmation.
- `read_file`: always allowed for ordinary files inside the working directory.
- Sensitive-file protections such as `.env` and `.envrc` remain enabled.
- Reads or commands outside the working directory still require approval.
- File edits and shell commands are not globally auto-approved.
- No credentials, account permissions, MCP connections, or external services are configured here.

## One-time trust step

Mistral Vibe only loads project-level `.vibe/` configuration after the user explicitly trusts the repository. Review `config.toml`, then choose **Trust folder** in Vibe when starting the project. This is a one-time project-trust decision stored by Vibe, not an instruction to approve every future action. If the folder is not trusted, Vibe ignores this profile and uses the user-level configuration.

## Why this is not blanket Always Allow

A project cannot safely promise that every future command, path, connector, or external action is harmless. Smart Approve reduces repetitive prompts while preserving confirmation for consequential actions. This is a classifier, not a sandbox; use isolated environments for untrusted code.

## If prompts still repeat

Check the active policy, whether the working directory changed, whether the path is outside the trusted workspace, and whether the action touches a sensitive file. A prompt for a changed path or a consequential action is not the same permission request as a previously approved read.
