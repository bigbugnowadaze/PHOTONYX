# Antigravity Start Here

Use this file if Antigravity is the builder.

## What this package is

A build handoff for a burst-centric Android camera app that aims to feel smart through:
- burst capture
- frame scoring
- alignment
- temporal fusion / HDR merge
- restrained tone and color
- sensor-aware policy

## What Antigravity should do first

1. Read:
   - `README.md`
   - `BUILD_STATUS.md`
   - `ARCHITECTURE.md`
   - `TECH_STACK_DECISIONS.md`
   - `MVP_PLAN.md`
   - `agents/ANTIGRAVITY_AGENT.md`
2. Make the Android shell build-clean on a real Android setup.
3. Preserve placeholder markers; do not fake pipeline completion.
4. Start implementing the v1 burst spine.

## What Antigravity should not do

- Do not pivot this into an AI camera app.
- Do not start with portrait.
- Do not spend the first cycle on polish or settings.
- Do not add dependency bloat unless justified in docs.

## First requested deliverable

A compile-clean debug build that:
- opens cleanly
- shows capability summary
- loads native lib successfully
- exposes debug actions for future burst scoring / pipeline work

## Second requested deliverable

A deterministic frame-scoring baseline on synthetic or debug inputs with tests.
