# UI Screen Spec

## Primary screens to build now

### 1. Main Camera Screen
Must include:
- preview area
- shutter button
- gallery/last-shot affordance or placeholder
- camera switch affordance if device supports it
- flash / torch / auto behavior affordance if supported
- lightweight mode / quality / processing indicator
- settings entry point
- visible but restrained zoom control path
- visible but restrained processing feedback

### 2. Processing State Layer
Must handle:
- capture in progress
- burst capture in progress
- processing / merging
- save success
- save failure
- temporary fallback mode
- cancel / retry behavior where appropriate

### 3. Capability / Fallback Surface
Must communicate when features are unavailable without turning the app into a debugging console.

Examples:
- RAW not available
- advanced burst mode reduced
- stabilization path unavailable
- device in fallback mode
- thermal/performance degradation policy active

### 4. Settings / Tuning Entry
Settings should be simple now.
Prefer:
- quality mode
- save options
- compatibility mode
- debug toggle access
- optional experimental features section hidden or clearly labeled

### 5. Debug / Internal Screen
Separate from main consumer flow.
May expose:
- capability list
- current policy
- frame scoring info
- current capture pipeline route
- merge state
- timing / perf stats

## Screens to postpone or keep lightweight

- final advanced zoom UI
- final portrait UI
- final comparison viewer
- final education/onboarding flow
- elaborate editing tools
- advanced gallery system
