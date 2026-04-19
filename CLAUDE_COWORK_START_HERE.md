# SmartCam — Cowork Start Here

You are being asked to build a **burst-centric Android smart camera app** whose intelligence comes from computational photography, classical CV, and sensor fusion rather than proprietary ISP code or giant neural models.

## Non-negotiable product truth

Do **not** build:
- manual camera app #40
- a cloud-enhanced camera
- an AI-first camera that hides behind a big model
- a desktop research toy that won't translate to Android
- a pipeline that assumes perfect OEM metadata or privileged ISP access

Do build:
- a clean consumer-facing camera app
- burst-first still capture
- frame scoring and motion-aware reference choice
- robust alignment
- temporal denoise / HDR merge
- restrained natural tone and color
- gyro-aware stabilization logic
- device capability detection and graceful fallback

## Product wedge

The app must win in:
- indoor family photos
- mixed light
- backlit portraits
- low-light casual shots
- moving kids and pets
- moderate zoom
- "I just pointed and shot" reliability

## High-level technical thesis

A Pixel-like "smart camera" feel is most realistically approached by:
1. capturing several short frames
2. picking a strong reference frame
3. aligning frames with classical methods
4. rejecting motion-corrupted regions
5. merging to improve noise/detail/highlights
6. finishing with classical tone/color work
7. exposing a simple UX that hides complexity

## Priority order

Build this order:

1. burst capture manager
2. frame scoring
3. alignment + motion rejection
4. temporal denoise / merge
5. tone map + color finishing
6. face-priority metering
7. moderate crop-zoom super-res
8. stabilization refinements
9. optional portrait helpers

## Architectural choices to preserve

- Kotlin + CameraX shell
- Camera2 where low-level control is required
- RAW where available, YUV fallback otherwise
- NDK / C++ for heavy processing
- Halide-ready architecture even if first kernels are straight C++
- OpenCV acceptable for prototypes and some CV utilities
- Vulkan/OpenGL only when profiling proves it is worth added complexity

## Research spine to respect

Translate these into practical Android implementation:
- Mertens-style exposure fusion
- HDR+ style short-exposure burst denoising / temporal fusion
- gyro-assisted stabilization and rolling-shutter correction
- lucky-imaging / best-frame scoring
- classical AWB / color constancy
- local tone mapping and edge-aware detail enhancement
- moderate multi-frame super-resolution for zoom
- sensor-fusion smart metering
- anti-ghosting during merge

## What to avoid overpromising

Without proprietary tuning or heavier ML, the app will still struggle with:
- universal portrait segmentation quality
- perfect skin rendering on all devices
- extreme low-light miracles
- very high zoom ranges
- identical output across fragmented Android hardware

## Working mode

Read these files before coding:
- `AGENTS.md`
- `ARCHITECTURE.md`
- `TECH_STACK_DECISIONS.md`
- `MODULE_BREAKDOWN.md`
- `MVP_PLAN.md`
- `RISK_REGISTER.md`
- `TASKS_BACKLOG.md`

Then build from the scaffold already included in this package.

Do not skip evaluation. The project needs:
- device capability logging
- reproducible sample scenes
- latency measurement
- merge-quality inspection
- subjective quality checks in real everyday use
