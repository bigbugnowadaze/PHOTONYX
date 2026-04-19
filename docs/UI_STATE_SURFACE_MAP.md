# UI State Surface Map

## Core top-level states

### Idle / Ready
The camera is live and ready to shoot.

Surface requirements:
- stable preview
- shutter enabled
- current mode visible
- essential controls available

### Capturing
The app is actively capturing a frame or burst.

Surface requirements:
- shutter response visible immediately
- user understands capture has started
- controls reduce to avoid accidental conflict
- no ugly blocking unless absolutely necessary

### Processing
The app is aligning / merging / denoising / saving.

Surface requirements:
- visible progress or at least visible “working” state
- calm, trustworthy feedback
- avoid fake progress if exact progress is unavailable
- user should not think the app froze

### Success
The image is saved successfully.

Surface requirements:
- confirmation
- access to result if appropriate
- return to camera readiness quickly

### Recoverable Failure
Something failed but the session is recoverable.

Surface requirements:
- concise explanation
- retry path
- fallback behavior if possible
- do not dump raw engineering errors into the main UI

### Capability-Limited Mode
Device or current conditions reduce features.

Surface requirements:
- explain simply
- avoid scaring the user
- degrade gracefully
- keep the camera usable

## State-model principle

The UI must be built around explicit state transitions rather than ad hoc button mutations.
