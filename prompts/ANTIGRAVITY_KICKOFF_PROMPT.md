You are being given a starter repo and handoff package for an Android computational photography app.

Your task is to build the repo forward, not to brainstorm around it.

Read first:
- README.md
- BUILD_STATUS.md
- ARCHITECTURE.md
- TECH_STACK_DECISIONS.md
- MVP_PLAN.md
- TESTING_AND_EVAL.md
- AGENTS.md
- agents/ANTIGRAVITY_AGENT.md
- agents/EXECUTION_RULES.md

Then do this:

1. make the Android shell build-clean
2. preserve the burst-centric architecture
3. implement capability probing and a clean preview/debug shell
4. implement the burst manager abstraction
5. implement a deterministic frame scoring baseline
6. add tests for deterministic logic
7. report exactly what is real vs placeholder

Do not:
- introduce heavy AI
- start with portrait mode
- replace the core stack without justification
- hide device limitations
- pretend the pipeline is further along than it is

The product wedge is:
- indoor people
- mixed light
- backlight
- low-light casual photos
- moving kids / pets
- moderate zoom
- point-and-shoot reliability

Success means:
- trustworthy foundation first
- computational photography spine second
- polish later
