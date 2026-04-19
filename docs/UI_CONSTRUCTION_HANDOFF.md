# UI Construction Handoff

## Mission

Construct the main SmartCam user interface for the current build phase.

This is **not** a design-only exercise.
It is a build-facing UI handoff that must respect the repo, state model, and current product wedge.

## Product wedge the UI must serve

The UI is for a camera app aimed at:
- indoor people
- mixed light
- backlight
- low-light casual photos
- moving kids / pets
- moderate zoom
- point-and-shoot reliability

The UI must feel:
- clean
- modern
- consumer-friendly
- confident
- not cluttered
- not enthusiast-junk-drawer
- not “manual camera app #40”
- not “AI gimmick camera”

## Phase-aware instruction

This UI is being built **before** the entire imaging roadmap is complete.

That means the UI must:
- support current real system states
- leave space for later advanced features
- avoid overcommitting to speculative interactions
- make placeholder boundaries obvious
- keep the main camera experience coherent right now

## Main UI construction goals

1. Establish the primary camera screen.
2. Establish the state architecture for preview / capture / processing / success / failure.
3. Make capability and fallback behavior understandable without exposing internal engineering jargon.
4. Build a design system direction that can be polished later without rethinking layout from scratch.
5. Keep advanced features latent rather than loudly exposed before they are ready.

## Required UI qualities

- strong visual hierarchy
- thumb-friendly controls
- minimal cognitive overhead
- obvious shutter action
- obvious processing feedback
- obvious saved/failure feedback
- clear settings access
- room for mode/quality/capability surfaces
- dark camera-first visual environment unless the provided screenshot clearly implies another direction

## Non-goals

- do not overdesign speculative modes
- do not expose unfinished computational photography controls unless required for debugging
- do not make the UI feel technical when the app itself is intended to feel consumer-simple
- do not scatter state across too many panels
- do not force final brand polish decisions too early

## Expected output

The builder should produce:
- a real camera screen implementation
- a reusable component structure
- a state-driven UI model
- placeholder surfaces for future advanced features
- a settings / status / fallback flow
- a debug-only surface if needed, separated from consumer UI
