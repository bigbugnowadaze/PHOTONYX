# SmartCam Antigravity Build Handoff v2

This package is an **Antigravity-oriented tested scaffold + handoff bundle** for a burst-centric Android smart camera app built around computational photography, classical computer vision, and sensor fusion instead of proprietary OEM ISP code or heavy AI.

## What changed in v2

The original handoff had strong docs but too little trustworthy starter code. This v2 package adds:

- a fuller Android app shell
- Compose entry point and preview-oriented placeholder UI
- native bridge wiring
- pure-JVM unit-testable policy code
- native smoke tests that were actually run in this environment
- explicit placeholder boundaries so agents do not mistake stubs for finished logic
- an Antigravity-specific handoff pack in addition to the Cowork/Claude docs

## Product thesis

Build an Android camera app that feels smart because it:

- captures short bursts instead of trusting one weak frame
- uses frame scoring, alignment, motion rejection, and temporal fusion
- finishes with restrained, natural tone and color
- uses gyro data and camera metadata intelligently
- treats AI as optional helper logic only

The wedge is not “beat Pixel at everything.”

The wedge is:

- indoor people
- mixed lighting
- backlit scenes
- low-light casual shots
- moving kids and pets
- moderate zoom
- fast point-and-shoot reliability

## Package map

### Human-facing handoff docs
- `CLAUDE_COWORK_START_HERE.md`
- `PRODUCT_BRIEF.md`
- `ARCHITECTURE.md`
- `TECH_STACK_DECISIONS.md`
- `RESEARCH_TRANSLATION.md`
- `MODULE_BREAKDOWN.md`
- `MVP_PLAN.md`
- `ROADMAP.md`
- `RISK_REGISTER.md`
- `TESTING_AND_EVAL.md`
- `TASKS_BACKLOG.md`
- `AGENTS.md`

### Agent-specific handoff docs
- `ANTIGRAVITY_START_HERE.md`
- `agents/ANTIGRAVITY_AGENT.md`
- `agents/EXECUTION_RULES.md`
- `prompts/ANTIGRAVITY_KICKOFF_PROMPT.md`

### Machine-readable repo state
- `STRUCTURE.json`
- `tasks.json`
- `BUILD_STATUS.md`

### Starter scaffold
- Android app shell using Kotlin + Compose
- CameraX/Camera2-oriented structure
- NDK/CMake native stub
- unit-testable policy logic
- native smoke test harness

## Important honesty

This is still **not a finished camera app**.
It is now a **more trustworthy starting repo** with smoke-tested native code and a real starter shell, but it has **not** been fully compiled as an Android app inside this environment because no Android SDK / Gradle wrapper jar is available here.

## What was actually tested here

- zip/package integrity
- JSON validity
- native C++ code compilation
- native smoke test execution
- presence and coherence of Android shell files
- pure-source sanity review for Kotlin starter files

See `BUILD_STATUS.md` for exact details.
