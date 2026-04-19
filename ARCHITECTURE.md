# Architecture

## 1. System view

The app has four primary runtime lanes:

1. **Preview lane**
   - low-cost live preview
   - histogram / motion / exposure state
   - face-priority hints
   - quality-risk hints
   - no expensive full pipeline processing

2. **Capture lane**
   - shutter request handling
   - burst orchestration
   - RAW/YUV capture negotiation
   - metadata collection
   - ring buffer and post-shutter extension

3. **Processing lane**
   - frame scoring
   - alignment
   - motion rejection
   - temporal denoise / HDR merge
   - tone/color/sharpen/export

4. **Evaluation lane**
   - logging
   - timing
   - per-device capability reports
   - scene dataset playback
   - regression checks

## 2. Architecture by version

### v1 — practical burst-smart still camera
Goal: ship obvious visible gains without exotic research debt.

Pipeline:
1. preview with cheap analysis only
2. burst capture (3–5 frames initially)
3. sharpness / motion scoring
4. reference-frame choice
5. alignment on luma or Bayer-like proxy
6. conservative motion rejection
7. temporal denoise or exposure fusion merge
8. global + local tone mapping
9. AWB / color finishing
10. mild edge-aware sharpening
11. JPEG export
12. optional DNG save on supported devices

### v2 — stronger fusion and zoom
Add:
- more robust alignment paths
- RAW-first path where viable
- hybrid denoise + HDR merge logic
- moderate multi-frame crop zoom
- better face-priority metering
- smarter scene-quality warnings
- improved capability-based policy selection

### long-term
Add:
- gyro-informed alignment priors
- rolling shutter correction
- deblurring rescue paths
- advanced local tone mapping
- optional tiny portrait helper models
- limited video stabilization lane
- deeper device-specific tuning bundles

## 3. Preview path

### Purpose
Preview should inform capture, not try to fully emulate final output.

### Responsibilities
- render preview
- surface AE/AWB/AF states
- estimate motion level
- detect likely blur risk
- show "hold steady" or "subject moving" hints
- optionally show face-priority indicator
- maintain a rolling buffer for pre-shutter capture

### Implementation guidance
- CameraX preview + analysis use case
- YUV/NV21 analysis is fine
- keep per-frame cost low
- no full-res fusion in preview
- use preview analysis for:
  - luma histogram
  - motion estimate
  - face boxes if tiny detector is enabled
  - device capability / scene-state logging

## 4. Capture path

### Capture policy
Use short-exposure burst-first logic.

Principles:
- prioritize highlight protection
- prefer multiple moderately underexposed frames over one bright noisy frame
- keep capture logic motion-aware
- allow per-scene fallback on weak devices

### Suggested v1 capture modes
1. **Auto Burst**
   - default mode
   - 3–5 short frames
   - YUV fallback supported
2. **HDR Burst**
   - 3 bracketed or pseudo-bracketed exposures
3. **Low-Light Burst**
   - 4–8 frames with longer budget and stricter rejection
4. **Quick Shot**
   - lower-latency burst policy for motion

### Ring buffer
Keep a small pre-shutter ring buffer so the final burst can include frames just before the user taps, improving the chance of a better reference frame.

## 5. Frame scoring

### Goals
Select:
- best reference frame
- usable supporting frames
- bad frames to reject early

### Scoring features
- blur/sharpness metric
- gyro motion estimate
- exposure suitability
- highlight clipping estimate
- face-eye sharpness if face detection exists
- alignment confidence after coarse registration

### v1 decision rule
Use weighted heuristic scoring.
Do not overcomplicate with ML.

## 6. Alignment engine

### v1
- image pyramid
- translation / Euclidean / affine options
- block matching or sparse feature alignment
- luma-domain alignment first
- tile-based confidence maps
- reject low-confidence regions

### v2
- hybrid gyro prior + CV refinement
- local warps where needed
- rolling-shutter-aware row/block adjustments

### Rules
- alignment must produce confidence maps
- merge engine must consume confidence, not assume perfect registration
- never blindly average full frames after a weak transform

## 7. Merge engine

Two strong lanes should exist in the architecture even if only one ships first.

### Lane A — exposure fusion
Use for:
- strong immediate HDR wins
- easier initial implementation
- bracketed or pseudo-bracketed frames

Properties:
- Laplacian pyramid blend
- per-pixel/per-level weights
- motion-aware masking
- natural-looking output target

### Lane B — temporal denoise / equal-exposure burst merge
Use for:
- low-light
- indoor shots
- moving scenes where highlight range is moderate

Properties:
- same- or near-same-exposure burst
- robust averaging / outlier rejection
- detail retention through alignment confidence and conservative weighting

### Hybrid policy
Long-term the product should choose which merge path dominates based on scene:
- high dynamic range -> more exposure-fusion emphasis
- low-light moderate DR -> more temporal denoise emphasis

## 8. Tone and color engine

### Goals
- natural, not crunchy
- preserve highlights
- lift shadows carefully
- keep skin plausible
- avoid fake HDR look

### v1
- conservative global curve
- local contrast enhancement via guided/local edge-aware method
- basic AWB / color-constancy path
- restrained sharpening
- chroma noise cleanup

### v2
- per-scene finishing presets driven by classical heuristics
- face-aware tone bias
- improved highlight color recovery
- device tuning tables

## 9. Stabilization path

### Still-photo relevance
Gyro helps:
- estimate capture instability
- assist alignment priors
- inform frame rejection
- support later deblur or RS correction work

### Video relevance
Treat video stabilization as a separate lane.
Do not let video complexity derail still-photo MVP.

## 10. Export path

### Outputs
- JPEG mandatory
- DNG optional
- EXIF and capture metadata preserved
- debug overlays and intermediate saves in dev builds only

### Dev outputs
Enable optional save of:
- frame scores
- alignment maps
- confidence masks
- merge preview
- tone-mapped intermediate
- processing time report

## 11. Fallback strategy

Because Android fragmentation is real, the app needs policy-based fallbacks:

1. RAW burst supported -> best path
2. YUV burst with strong metadata -> fallback path
3. limited burst + weak metadata -> simplified smart shot path
4. weak device -> reduce frame count / resolution / mode complexity

This must be baked into the architecture early.
