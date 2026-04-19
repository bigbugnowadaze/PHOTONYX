# Research Translation

This file maps the research ideas into what actually survives translation into an Android product.

## 1. Mertens-style exposure fusion

### Survives translation
Yes, strongly.

### Why it survives
- clear visual upside in HDR scenes
- practical to implement with pyramids and weights
- no explicit HDR radiance reconstruction required
- good fit for post-capture merge

### Best use
- bracketed or pseudo-bracketed burst scenes
- backlit people
- windows / interiors
- daylight contrast scenes

### Product role
Strong subsystem and likely early user-facing wow feature.

### Caveat
Needs good alignment and motion handling or it will ghost.

## 2. HDR+ style burst denoising / temporal fusion

### Survives translation
Yes, with care.

### Why it survives
- directly relevant to phone camera constraints
- short-burst equal-exposure logic is good for motion and highlight retention
- provides visible low-light and indoor quality gains

### Best use
- low-light stills
- indoor scenes
- moderate dynamic range scenes
- "night but not extreme night"

### Product role
Core competitive advantage.

### Caveat
Alignment failure, memory bandwidth, and latency become very real.
Must be conservative before trying to be magical.

## 3. Gyro-assisted stabilization / rolling shutter correction

### Survives translation
Partly in v1, more fully later.

### Why it survives
- Android devices expose inertial sensors
- still useful even before full video stabilization
- can improve confidence scoring and later alignment priors

### Best use
- capture instability estimation
- frame rejection
- later video / RS work

### Product role
Strong subsystem, especially once video or harder alignment arrives.

### Caveat
Do not let this dominate early still-photo MVP.

## 4. Lucky imaging / best-frame scoring

### Survives translation
Absolutely.

### Why it survives
- cheap relative to full merge complexity
- improves results even before the merge engine is perfect
- intuitive product value

### Best use
- every burst mode
- moving subjects
- low light

### Product role
Immediate v1 necessity.

## 5. Classical AWB / color constancy

### Survives translation
Yes, but with more pain than people expect.

### Why it survives
- still useful
- no training set required
- explainable
- fits product identity

### Best use
- all scenes
- especially mixed-light stabilization of output look

### Product role
Necessary subsystem, not the first marketing hook.

### Caveat
This is where OEM tuning often crushes naive third-party apps.
Needs disciplined evaluation and device tuning.

## 6. Guided filter / local tone mapping / local Laplacian style finishing

### Survives translation
Yes.

### Why it survives
- strong natural-looking finishing tools
- avoids crude overprocessed HDR look
- computationally manageable if used carefully

### Best use
- post-merge finishing
- shadow lift without halos
- detail preservation

### Product role
Critical for making merged output look premium.

## 7. Multi-frame super-resolution

### Survives translation
Partly.

### Why it survives
- real moderate zoom upside exists
- especially valuable for 1.5x–3x style crop zoom behavior

### Best use
- later mode
- devices with enough resolution and processing headroom

### Product role
Differentiator after core burst pipeline works.

### Caveat
Do not lead with it.
Bad SR is worse than modest honest sharpening.

## 8. Sensor-fusion smart metering

### Survives translation
Yes.

### Why it survives
- metadata and motion state can guide exposure decisions
- improves "point and shoot intelligence"
- low conceptual cost compared to heavy vision models

### Best use
- capture policy
- shot warnings
- face-priority decisions

### Product role
Important feel-level differentiator.

## 9. Classical portrait from skin heuristics / focus tricks

### Survives translation
Weakly.

### Why it survives only weakly
- can work in constrained cases
- not competitive as the main portrait answer

### Product role
Low priority and should not be the wedge.

### Caveat
Do not market this early.

## 10. Tiny neural helpers

### Survives translation
Only in narrow roles.

### Worth considering
- tiny face detection
- tiny person segmentation for optional portrait mode
- tiny scene hint model if classical heuristics plateau badly

### Product role
Optional helper only.

### Rule
The image-quality core must still stand without them.
