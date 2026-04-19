# AGENTS.md

## Mission

Build a burst-centric Android smart camera app whose primary value comes from computational photography, classical CV, and sensor fusion — not giant AI or proprietary OEM shortcuts.

## Hard rules

1. Protect the product wedge:
   - HDR
   - low light
   - consistency
   - motion handling
   - moderate zoom
   - point-and-shoot intelligence

2. Do not let portrait mode hijack the roadmap.

3. Do not replace engineering with handwavey AI dependencies.

4. Keep the architecture inspectable:
   - every major stage should be observable
   - debug outputs should exist in dev builds
   - performance should be measurable

5. Favor conservative correctness over fake magic.

6. Device capability gating is mandatory.

## Build order discipline

Always ask:
- does this strengthen the burst-first smart still-photo core?
- does this improve output in hard everyday scenes?
- does this make the system more portable and testable?

If not, it is probably not priority work.

## Read-before-edit files
- `ARCHITECTURE.md`
- `TECH_STACK_DECISIONS.md`
- `RESEARCH_TRANSLATION.md`
- `MVP_PLAN.md`
- `RISK_REGISTER.md`
- `TASKS_BACKLOG.md`
- `STRUCTURE.json`
- `tasks.json`

## Coding discipline
- small, reviewable commits
- explicit interfaces between modules
- no giant hidden utility dumping grounds
- document any algorithmic shortcut
- add debug and timing hooks alongside major processing code

## Evaluation discipline
Do not declare success from one pretty sample.
Every major change should be tested against:
- at least one indoor scene
- at least one backlit scene
- at least one low-light scene
- timing and memory inspection

## AI helper policy
Tiny on-device helpers are acceptable only if:
- they are optional
- they are isolated behind interfaces
- the image-quality core still works without them

## What not to do
- do not jump straight to full GPU compute
- do not overengineer video before stills work
- do not market or build fake portrait miracles early
- do not assume RAW works well everywhere
- do not average frames blindly without alignment confidence


## v2 additions
- Keep placeholder boundaries explicit.
- Prefer YUV burst MVP if RAW path blocks progress.
- Add deterministic tests for policy and scoring logic before optimization.
- Preserve the product wedge: HDR, low light, consistency, motion handling.
