# Pipeline Overview

## Core idea
The app should act like a smart still camera, not an image editor bolted onto a shutter button.

## Capture philosophy
Instead of asking one frame to do everything:
- capture several short frames
- measure them
- choose a strong anchor
- align carefully
- merge conservatively
- finish naturally

## Dominant quality loops

### Loop 1 — stability
Capture policy + scoring + alignment confidence

### Loop 2 — dynamic range
Exposure strategy + fusion + tone mapping

### Loop 3 — low light
Short burst + temporal denoise + restrained sharpening

### Loop 4 — consistency
Capability-aware policy + color discipline + fallback logic

## Product identity
This is not:
- manual camera maximalism
- computational-photography cosplay
- giant AI hidden behind a "natural look"

This is:
- explainable smart capture
- practical engineering
- consumer-usable defaults
