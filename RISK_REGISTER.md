# Risk Register

## 1. Android fragmentation
Risk:
Different devices expose different levels of RAW support, metadata fidelity, burst behavior, and buffer performance.

Impact:
Can destroy assumptions and create wildly inconsistent behavior.

Mitigation:
- device capability layer from day one
- multiple pipeline profiles
- test on mid-range + flagship hardware
- degrade gracefully

## 2. Metadata limitations
Risk:
Sensor noise profiles, timestamps, exposure consistency, and gyro alignment quality may be weaker than expected.

Impact:
Weakens scoring, alignment, and color logic.

Mitigation:
- treat metadata as assistive, not gospel
- build image-based fallback logic
- log metadata reliability per device

## 3. Latency and thermals
Risk:
Burst processing, alignment, and merge can overheat or feel slow.

Impact:
Kills consumer usability.

Mitigation:
- asynchronous pipeline
- tiled processing
- dynamic frame-count policies
- profiling early
- quality/performance modes

## 4. Memory bandwidth
Risk:
Multi-frame full-res processing is expensive.

Impact:
Crashes, stalls, or unacceptable delay.

Mitigation:
- tile the pipeline
- keep preview cheap
- downsample for scoring/alignment where possible
- reuse buffers aggressively

## 5. Alignment failure in motion
Risk:
Subject motion and camera motion create ghosting, double edges, or mush.

Impact:
User distrust.

Mitigation:
- conservative merge weighting
- motion rejection masks
- frame rejection
- do not force all frames into every merge

## 6. Color inconsistency
Risk:
Classical AWB can still produce ugly or unstable output across devices and lighting.

Impact:
Users feel the app is unreliable even if noise/HDR improved.

Mitigation:
- evaluate color separately
- face-priority bias later
- per-device tuning hooks
- avoid overaggressive auto-corrections early

## 7. Portrait temptation
Risk:
Team spends too early on segmentation/bokeh because it is marketable.

Impact:
Core wedge gets delayed.

Mitigation:
- keep portrait out of MVP
- only add once burst-smart stills are clearly good

## 8. Zoom overpromising
Risk:
Marketing or roadmap assumes too much from non-neural SR.

Impact:
Disappointment and artifact-heavy output.

Mitigation:
- limit early zoom claims
- validate modest ranges only
- prefer honest crop + fusion over fake magic

## 9. Device tuning burden
Risk:
Last-mile quality improvements require device-specific tuning tables.

Impact:
Scales badly for a tiny team.

Mitigation:
- group devices by capability class
- expose a small number of tuning hooks
- do not chase perfect parity across all phones

## 10. Agent drift / architecture drift
Risk:
Cowork or other coding agents make local progress that breaks the intended product architecture.

Impact:
Messy codebase and wrong product.

Mitigation:
- AGENTS.md
- STRUCTURE.json
- tasks.json
- phase gates
- evaluation-first discipline
