# MVP Plan

## Goal
Deliver the first obviously better "smart" result in everyday hard scenes as fast as possible.

## Top 5 MVP features

### 1. Burst capture manager
Why first:
Everything depends on this.
Without burst orchestration there is no product thesis.

Success:
- capture 3–5 frames reliably
- save metadata per frame
- maintain pre-shutter buffer

### 2. Frame scoring and reference selection
Why second:
Even an imperfect merge benefits from picking a good reference.
It also yields visible improvements early.

Success:
- blur/sharpness ranking
- simple motion risk estimate
- best-reference decision output

### 3. Robust alignment with confidence maps
Why third:
Merge quality lives or dies here.

Success:
- global alignment on downsampled frames
- tile confidence map
- frame rejection if alignment is weak

### 4. Merge engine v1
Why fourth:
This is where the first true "smart camera" effect shows up.

Suggested v1 merge order:
1. same-exposure temporal denoise merge for indoor/low-light
2. bracketed or pseudo-bracketed exposure fusion for HDR scenes

Success:
- visibly lower noise or better dynamic range than single frame
- no glaring ghosting in simple scenes

### 5. Tone / color / export finishing
Why fifth:
Bad finishing wastes all earlier work.

Success:
- natural global curve
- mild local enhancement
- basic AWB
- clean JPEG export
- no crunchy halos

## MVP modes

### Smart Auto
Default.
Selects a conservative burst policy and merge route.

### HDR
Bias toward dynamic range recovery.

### Low Light
Bias toward temporal denoise and stricter frame rejection.

## Explicitly postponed from MVP
- serious portrait mode
- video stabilization productization
- advanced super-resolution
- full rolling shutter correction
- per-device hand-tuned render bundles
- deep tiny-ML integrations

## MVP success test
Take side-by-side photos against:
- phone stock camera in default mode
- a basic third-party camera app

Win conditions:
- less noise indoors
- fewer blown highlights in backlit scenes
- better odds of a clean shot with motion
- output still looks natural
