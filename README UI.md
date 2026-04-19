# SmartCam UI Construction Handoff Package

This package is for the **UI construction phase** of the SmartCam project.

It is intentionally separate from the core computational photography / build handoff.
The goal here is **not** to redesign the product thesis.
The goal is to give Antigravity or Cowork a clean UI-specific handoff that matches the current build phase.

## What this package is for

Use this package when:
- the Android shell is build-clean
- the preview screen exists or is about to exist
- device capability probing exists or is being finalized
- the capture state model is defined enough to build real screens around
- you want the main camera UI structure built **before** final imaging polish is done

Do **not** use this package as a full replacement for the core build handoff.
This package is a UI layer that sits on top of the existing repo and roadmap.

## What to do with it

1. Give the builder the current repo.
2. Attach your screenshot.
3. Attach your own UI prompt if you already have one.
4. Give them `prompts/ANTIGRAVITY_UI_KICKOFF_PROMPT.md` or `prompts/COWORK_UI_KICKOFF_PROMPT.md`.
5. Make sure they also read the docs in `docs/`.

## Files to copy into an active repo

If the repo is already active, the only files that usually need to live in-repo are:

- `docs/UI_CONSTRUCTION_HANDOFF.md`
- `docs/UI_SCREEN_SPEC.md`
- `docs/UI_STATE_SURFACE_MAP.md`
- `docs/UI_ACCEPTANCE_CRITERIA.md`
- `docs/SCREENSHOT_INTEGRATION_GUIDE.md`
- optionally `prompts/ANTIGRAVITY_UI_KICKOFF_PROMPT.md`

Keep the rest as a handoff packet if you prefer.

## Main principle

Build the **structural UI now**.
Delay the **final premium polish** until later.

That means:
- yes to a real camera screen now
- yes to real state handling now
- yes to capture/processing/progress/fallback states now
- no to pretending the final polished consumer UI should be frozen before the pipeline is real
