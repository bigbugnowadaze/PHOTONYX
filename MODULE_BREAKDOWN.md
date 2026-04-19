# Module Breakdown

## 1. app-shell
Responsibilities:
- app startup
- navigation
- mode selection
- permissions
- settings UI
- debug panel

## 2. camera-core
Responsibilities:
- camera provider access
- CameraX binding
- Camera2 interop
- capture request orchestration
- stream lifecycle
- metadata routing

## 3. device-capability
Responsibilities:
- inspect camera features
- detect RAW/YUV support
- detect burst feasibility
- store device policy profile
- provide mode constraints

Key outputs:
- capability report
- selected pipeline profile
- safe defaults

## 4. burst-manager
Responsibilities:
- ring buffer
- pre-shutter and post-shutter burst policy
- frame sequencing
- metadata association
- buffer eviction
- mode-specific frame count logic

## 5. frame-score
Responsibilities:
- sharpness scoring
- motion scoring
- exposure suitability
- clipping estimate
- reference-frame ranking
- support-frame rejection

## 6. alignment-engine
Responsibilities:
- coarse registration
- pyramid logic
- transform estimation
- confidence map generation
- tile confidence output
- optional gyro prior input

## 7. merge-engine
Responsibilities:
- exposure fusion lane
- temporal denoise lane
- hybrid policy routing
- per-region weighting
- motion rejection mask application

## 8. tone-color
Responsibilities:
- AWB / color constancy
- highlight rolloff
- tone map
- local contrast enhancement
- chroma cleanup
- sharpening policy

## 9. export-engine
Responsibilities:
- JPEG encode
- optional DNG persistence
- EXIF population
- debug output save
- naming and storage policy

## 10. stabilization
Responsibilities:
- gyro ingest
- motion statistics
- still capture stability score
- future RS correction hooks
- future video warp logic

## 11. eval-harness
Responsibilities:
- benchmark scenes
- golden-output references
- per-step timing
- regression tests
- debug overlays
- capture + metadata archive

## 12. native-core
Responsibilities:
- native buffer bridge
- image processing kernels
- alignment kernels
- merge kernels
- tone kernels
- profiling helpers

## 13. optional-vision-helpers
Responsibilities:
- tiny face detection
- face-priority mask
- optional portrait segmentation
- opt-in only, isolated from the image-quality core

## Dependency rules
- UI must not know image-processing details
- processing modules must consume shared frame abstractions
- device capability must gate mode exposure and algorithm choice
- debug and evaluation outputs must be easy to turn on in dev builds
