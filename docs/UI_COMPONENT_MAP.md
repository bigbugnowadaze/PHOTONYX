# UI Component Map

## Suggested component structure

### CameraRootScreen
Owns high-level screen layout and routes between consumer and debug surfaces.

### CameraPreviewPane
Contains the preview and any essential overlays.

### CaptureControlsBar
Contains:
- shutter
- gallery affordance
- camera switch
- flash / torch entry
- primary mode affordance

### ZoomControl
A restrained zoom surface that can be expanded later.

### ProcessingStatusOverlay
Handles:
- capturing
- processing
- saving
- temporary fallback messaging

### CapabilityBanner or CapabilityPill
Short capability or fallback messaging, only when needed.

### SettingsEntry
Lightweight entry to settings.

### SettingsScreen
Small and practical now.

### DebugEntry
Not visually dominant.

### DebugStatusScreen
Shows current route, policy, capabilities, and pipeline state.

## Component principle

Keep logic boundaries explicit so the visual pass can evolve without entangling capture logic.
