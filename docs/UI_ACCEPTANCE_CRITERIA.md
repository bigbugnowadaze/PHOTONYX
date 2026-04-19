# UI Acceptance Criteria

The UI construction pass is successful when the following are true.

## Structural success

- the main camera screen exists as a real implementation
- the screen hierarchy is clean and reusable
- there is a clear separation between consumer UI and debug UI
- settings access exists
- state-driven rendering exists for the major camera states

## Experience success

- the app does not feel like a manual camera utility
- the main controls are obvious
- capture feedback is immediate
- processing does not feel like a freeze
- failure states are understandable
- the app still feels coherent when advanced features are missing or stubbed

## Build success

- UI components compile cleanly
- placeholders are clearly marked
- speculative features are not presented as complete
- layout and component names are sane enough for future iteration
- the design can be polished later without needing a full structural rewrite

## Phase-aware success

- enough UI exists for real product progress now
- the final premium polish is not prematurely frozen
- room remains for later advanced surfacing
