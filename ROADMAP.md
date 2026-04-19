# Roadmap

## Phase 0 — repository + observability
Deliver:
- scaffold compiles
- camera preview opens
- capability report works
- debug screen works
- sample capture storage works

## Phase 1 — burst foundation
Deliver:
- burst manager
- metadata capture
- ring buffer
- frame-score metrics
- debug save of raw inputs and scores

Validation:
- can capture repeatable 3–5 frame bursts on target devices
- no severe UI jank
- stable storage and metadata logging

## Phase 2 — alignment
Deliver:
- coarse alignment baseline
- confidence maps
- alignment visual debug outputs
- frame rejection policy

Validation:
- alignment succeeds on static and mildly handheld scenes
- weak frames get rejected instead of poisoning merge

## Phase 3 — first merge
Deliver:
- temporal denoise merge
- exposure fusion merge
- scene policy to choose between them
- processing timing metrics

Validation:
- visible gain over single frame in indoor and backlit cases
- merge failures understood and logged

## Phase 4 — finishing
Deliver:
- tone/color/sharpen path
- export engine
- compare view in debug build

Validation:
- outputs look natural
- no heavy artifacts
- repeatability on at least two device classes

## Phase 5 — product polish
Deliver:
- simple UX
- settings for quality/performance
- shot-quality hints
- performance tuning
- crash/error recovery

## Phase 6 — advanced differentiators
Deliver candidates:
- RAW premium path
- gyro-assisted alignment priors
- moderate crop-zoom SR
- optional tiny face helper
- optional portrait helper
