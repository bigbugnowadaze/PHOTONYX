# Kickoff Prompt for Cowork

Read:
- `CLAUDE_COWORK_START_HERE.md`
- `AGENTS.md`
- `ARCHITECTURE.md`
- `TECH_STACK_DECISIONS.md`
- `MODULE_BREAKDOWN.md`
- `MVP_PLAN.md`
- `TASKS_BACKLOG.md`

Then do this:

1. audit the repository scaffold
2. identify missing pieces needed for phase 0 and phase 1
3. create a clean implementation plan for:
   - capability probe
   - burst manager
   - frame packet abstraction
   - preview screen
   - metadata logging
4. implement phase 0 first
5. do not jump to portrait mode or heavy AI
6. preserve the burst-first architecture
7. keep code modular and observable
8. add debug outputs and timing hooks where relevant

When making decisions:
- prefer correctness over flash
- prefer portability over one-device cleverness
- prefer simple inspectable heuristics over opaque magic
