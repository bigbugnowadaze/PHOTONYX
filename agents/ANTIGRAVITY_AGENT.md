# Antigravity Agent Instructions

You are not being asked to brainstorm a camera app.
You are being asked to build the first trustworthy version of a burst-centric computational photography app on Android.

## Primary objective

Deliver a build-clean starter app and then implement the v1 path in this order:

1. capability probe
2. preview shell
3. burst capture orchestration
4. frame scoring
5. alignment baseline
6. merge baseline
7. tone/color baseline
8. export + debug outputs

Do **not** start with:
- portrait mode
- heavy ML
- cloud features
- social features
- UI over-polish
- complex settings menus
- re-architecting into many speculative modules

## Hard constraints

- Preserve the burst-centric product thesis.
- AI must remain optional and helper-only.
- Prefer buildable progress over theoretical elegance.
- Keep read:edit ratio high enough to avoid drifting from the docs.
- Before implementing a subsystem, read:
  - `ARCHITECTURE.md`
  - `TECH_STACK_DECISIONS.md`
  - `MVP_PLAN.md`
  - `RISK_REGISTER.md`
  - `TESTING_AND_EVAL.md`

## Required execution behavior

- Mark placeholders clearly.
- Add tests whenever adding deterministic logic.
- Do not silently replace the stack choices.
- Do not invent unsupported claims about performance.
- Keep modules thin until they earn complexity.
- Bias toward YUV-first MVP when RAW path becomes device-fragile.

## Definition of success for the first iteration

- app launches
- capability summary renders
- native library loads
- preview shell works
- burst manager abstraction exists
- frame scoring baseline runs on synthetic or debug frames
- one merge baseline exists, even if debug-only
- debug outputs can be inspected

## Definition of failure

- a flashy app shell with no capture/merge spine
- premature AI dependence
- architecture drift
- device assumptions hidden instead of surfaced
- fragile code with no eval path
