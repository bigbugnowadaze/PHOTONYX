# Tasks Backlog

## Milestone 1 — foundation
- [x] set up Android project shell
- [x] camera permission flow
- [x] preview screen
- [x] capability probe
- [x] dev settings panel
- [x] save frame + metadata for inspection

## Milestone 2 — burst capture
- [x] ring buffer abstraction
- [x] burst policy types
- [x] capture sequence orchestration
- [x] frame packet abstraction
- [x] mode-specific frame count rules

## Milestone 3 — scoring
- [x] sharpness metric baseline
- [x] motion metric from image + optional gyro
- [x] clipping estimate
- [x] reference-frame ranker
- [x] debug score display

## Milestone 4 — alignment
- [x] translation-only baseline
- [x] affine / Euclidean fallback
- [x] tile confidence map
- [x] frame rejection rule
- [x] alignment overlay debug renderer
- [x] robust multi-tile search + median consensus (Phase 2)

## Milestone 5 — merge v1
- [x] temporal denoise merge baseline
- [x] exposure fusion baseline
- [x] scene-selection heuristic
- [x] artifact inspection hooks
- [x] weighted de-ghosting (Phase 2)

## Milestone 6 — finishing
- [x] basic AWB path
- [x] global tone curve
- [x] local contrast enhancement
- [x] mild sharpening
- [x] JPEG export

## Milestone 7 — product polish
- [x] capture progress UX
- [x] compare single vs merged debug view
- [x] save/share output
- [ ] quality/performance setting
- [x] failure fallback path

## Milestone 8 — advanced
- [x] RAW premium path
- [x] gyro alignment prior
- [ ] zoom fusion mode
- [ ] tiny face-priority helper
- [ ] optional portrait helper

## Nice-to-have infra
- [ ] benchmark replay harness
- [ ] image-diff/regression suite
- [ ] per-device tuning config
- [ ] automated debug bundle export
