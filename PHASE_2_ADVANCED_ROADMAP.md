# PHASE_2_ADVANCED_ROADMAP.md

# SmartCam — Phase 2 Advanced Roadmap

## Purpose

This document defines the **post-foundation roadmap** for SmartCam after the current handoff is fully realized.

“Foundation realized” means the following are true:
- Android shell is build-clean
- device capability probing works
- burst manager exists and is stable
- frame scoring baseline exists
- alignment baseline exists
- first merge path exists
- tone/color/export path exists
- evaluation/debug harness exists

This document is **not** about finishing the starter repo.
It is about what comes **after** the starter becomes a trustworthy computational-photography base.

The goal of Phase 2 is to convert the project from:
- serious camera-app starter

into:
- a differentiated burst-centric consumer camera
- a non-AI-first imaging stack with a real technical identity
- a product whose “smart camera” feel comes from capture policy, merge reliability, motion handling, color/tone taste, and device-aware behavior

---

## Executive summary

The next moat is **not feature count**.
The next moat is:
- smarter capture policy
- stronger merge reliability
- better motion survival
- more premium output taste
- better device-specific behavior

After the current handoff is realized, the highest-value advanced work should be:

1. RAW premium path
2. smart metering / exposure brain
3. gyro-assisted alignment priors
4. motion-aware subject handling
5. advanced tone/color engine
6. moderate crop-zoom super-resolution
7. device-specific tuning profiles
8. video stabilization / rolling-shutter path later
9. tiny face helper only if justified
10. portrait helper only after the core product is already respected

The order matters.
Do not chase flashy extras before the real still-photo moat exists.

---

## Phase 2 design principles

### 1. Preserve the wedge
The wedge remains:
- indoor people
- mixed light
- backlight
- low-light casual photos
- moving kids / pets
- moderate zoom
- point-and-shoot reliability

Do not drift into “feature buffet camera app.”

### 2. Preserve the product identity
The app should feel:
- consumer-simple
- fast enough to trust
- smart because of engineering
- not dependent on giant AI
- not portrait-led
- not manual-camera-first

### 3. Optimize for visible gain, not paper sophistication
A theoretically elegant feature that users cannot feel is lower priority than a messy but obvious gain in real-world family / mixed-light / motion-heavy scenes.

### 4. Keep Android fragmentation in the loop
Every advanced feature must be evaluated through:
- capability detection
- fallback behavior
- performance tiering
- metadata availability
- device-specific constraints

### 5. Add optional ML only when it clearly earns its place
ML is allowed only as a helper, not as the image engine.

---

# Tier 1 — must-add advanced features

These are the highest-priority advanced features after the starter is real.
Together they form the real “smart camera identity” layer.

---

## 1. RAW premium path

### What it is
A device-capability-gated path that uses RAW burst capture when available and trustworthy, instead of relying only on YUV / post-ISP frames.

### Why it matters
This is the first major step from “camera app with computational tricks” to “camera app with its own imaging stack.”

RAW enables:
- stronger highlight retention
- better shadow recovery
- denoise before OEM damage accumulates
- better dynamic range handling
- more natural finishing on devices with aggressive ISP output

### User-visible value
- cleaner indoor shots
- less broken highlight rolloff
- less baked-in OEM oversharpening
- more premium HDR output

### Build implications
Needs:
- device capability ranking for RAW trustworthiness
- RAW burst scheduling
- metadata capture and validation
- RAW-specific merge route
- RAW/YUV routing policy
- memory and thermal guardrails

### Risks
- RAW availability is inconsistent
- some devices expose RAW but poorly
- performance cost rises fast
- metadata quality varies

### Recommendation
Treat RAW as a **premium path**, not a universal assumption.
Build the policy layer first.

### Success criteria
- measurable improvement over YUV on supported devices
- no severe UX regression in capture latency or thermal behavior
- capability-aware fallback on unsupported devices

---

## 2. Smart metering / exposure brain

### What it is
A higher-level capture policy engine that decides:
- exposure bias strategy
- burst length strategy
- highlight protection aggressiveness
- motion-risk response
- backlight response
- face-priority exposure bias when appropriate
- hold-steady / subject-moving guidance

### Why it matters
This is one of the biggest components of the “smart camera feel.”
The app should make better decisions **before** merge quality is even evaluated.

### User-visible value
- fewer blown highlights
- fewer muddy low-light shots
- fewer motion-broken family photos
- more trustworthy point-and-shoot behavior

### Build implications
Needs:
- preview-time scene-risk signals
- motion estimation signals
- clipping / dynamic range risk estimation
- subject-priority logic
- policy routing between capture modes
- policy logging for eval

### Risks
- can become overcomplicated
- bad policy may overreact and reduce consistency
- preview-time estimates may be noisy across devices

### Recommendation
Keep the first version deterministic and debuggable.
Do not hide policy logic behind opaque heuristics.

### Success criteria
- fewer failed captures in mixed light and motion-heavy scenes
- policy choices can be inspected in logs / debug UI
- measurable improvement in evaluation set consistency

---

## 3. Gyro-assisted alignment priors

### What it is
Use gyro data as an actual prior for alignment search rather than treating it as passive telemetry.

### Why it matters
Improves reliability of:
- frame alignment
- frame rejection
- motion handling
- later still/video stabilization logic

This will not be the easiest feature to market, but it improves system robustness in ways users feel indirectly.

### User-visible value
- fewer merge artifacts
- better handheld behavior
- better low-light burst stability

### Build implications
Needs:
- synchronized sensor timestamps
- gyro sample buffering
- transform prior estimation
- alignment engine hooks for prior-constrained search
- debug visualization for sensor vs alignment estimates

### Risks
- timestamp mismatch
- device-specific sensor timing weirdness
- drift / bias errors
- false confidence if fusion is weak

### Recommendation
Do not try to solve all stabilization with gyro immediately.
Start by using gyro to narrow alignment search and improve rejection.

### Success criteria
- reduced alignment failures in shaky handheld conditions
- lower search cost or improved robustness versus image-only baseline
- meaningful gains in difficult indoor handheld shots

---

## 4. Motion-aware subject handling

### What it is
Upgrade burst policy and merge logic to better survive:
- moving faces
- moving hands
- kids
- pets
- partial-scene motion
- low-light subject movement

This includes:
- smarter frame rejection
- per-region weighting
- motion-corrupted support-frame suppression
- subject-priority merge behavior

### Why it matters
This is one of the biggest real-world failure points in burst photography.
If solved well, it becomes a major reason ordinary users trust the app.

### User-visible value
- fewer smeared faces
- fewer weird ghost limbs
- stronger family-photo reliability
- less “HDR broke the people to save the background” behavior

### Build implications
Needs:
- better motion estimation
- region-level confidence maps
- merge weighting logic
- subject-priority policy hooks
- evaluation sets with moving subjects

### Risks
- too much rejection can reduce denoise gains
- poor segmentation of motion may create texture instability
- tricky balance between background quality and subject fidelity

### Recommendation
Prioritize people/pet survival over maximal background purity.
That choice matches the actual product wedge.

### Success criteria
- significantly fewer visible motion artifacts in benchmark scenes
- better perceived subject quality in indoor family cases
- merge remains stable without making backgrounds collapse

---

## 5. Advanced tone/color engine

### What it is
A more mature finishing engine that defines the visual identity of the product.

It should improve:
- highlight rolloff
- shadow lift discipline
- mixed-light control
- local contrast taste
- skin-tone handling
- device-aware output consistency
- scene-dependent finishing policies

### Why it matters
Many apps can merge frames.
Far fewer can make the result look premium, restrained, and trustworthy.
This is where SmartCam gets a repeatable look.

### User-visible value
- premium-looking images
- less crunchy HDR feel
- more believable color
- more trust in output consistency

### Build implications
Needs:
- tone-curve routing policies
- local contrast strategies
- color profile hooks
- skin-tone safety checks
- per-device or per-tier finishing controls
- stronger visual evaluation process

### Risks
- easy to overdo and create artificial look
- cross-device color consistency is difficult
- finishing can hide or exaggerate upstream merge flaws

### Recommendation
Prefer restrained taste over aggressive “wow filter” output.
The long-term identity should feel engineered, not gimmicky.

### Success criteria
- users consistently prefer SmartCam output over baseline third-party camera output in wedge scenes
- fewer halos / crunchy textures / ugly shadow lift artifacts
- more stable appearance across device tiers

---

# Tier 2 — major differentiators

These are high-value advanced layers once Tier 1 is solid.
They are important, but not before the core still-photo moat exists.

---

## 6. Moderate crop-zoom super-resolution

### What it is
Burst-based super-resolution for moderate zoom ranges, approximately 1.5× to 3× depending on device quality.

### Why it matters
This is one of the clearest “smart camera” experiences normal users notice quickly.
When a casual zoom shot looks unexpectedly good, it feels like flagship behavior.

### User-visible value
- better stage shots
- better pet / kid / sign / street-detail zooms
- more useful point-and-shoot behavior

### Recommendation
Keep this honest.
Do not chase absurd zoom claims.
Make modest zoom look genuinely better.

---

## 7. Device-specific tuning profiles

### What it is
A structured capability and tuning layer that tailors policy, routes, and output behavior to device classes or specific devices.

### Why it matters
This is one of the least glamorous but most important survival layers for Android reality.

### User-visible value
- fewer broken behaviors
- better consistency
- more stable public release quality

### Recommendation
Treat this as infrastructure, not polish.
If SmartCam grows beyond a narrow supported-device set, this becomes mandatory.

---

## 8. Stronger stabilization intelligence

### What it is
A more mature stabilization path for stills and later video that builds on gyro priors, alignment, and motion estimation.

### Why it matters
It broadens the product from still-photo specialist toward full camera identity.

### Recommendation
Still photos remain first.
Do not let video stabilization steal focus too early.

---

## 9. Scene-policy routing

### What it is
Explicit routing between different capture/merge/finish strategies depending on conditions such as:
- backlight
- low light
- motion risk
- subject dominance
- zoom state
- RAW availability

### Why it matters
A real smart camera is not one pipeline for every scene.
It is a policy system that picks the least-wrong route for the current risk profile.

### Recommendation
Build this on top of logging and evaluation, not intuition alone.

---

# Tier 3 — optional expansion features

These should come later and only if they clearly help the core product.

---

## 10. Tiny face helper

### What it is
A small on-device helper for:
- face-priority metering
- face-region quality weighting
- optional blink / risk hints

### Why it matters
People are a large share of real-world shots.

### Recommendation
Allowed if it clearly earns its place.
It is a helper, not the image engine.

---

## 11. Optional portrait helper

### What it is
A later path using tiny segmentation or similar helpers for optional portrait blur or subject emphasis.

### Why it matters
This may matter commercially, but it is not the wedge and is easy to do badly.

### Recommendation
Do not prioritize this before the still-photo moat is respected.
Bad portrait is worse than no portrait.

---

## 12. Richer shot coaching

### What it is
Preview-time guidance such as:
- hold steady
- subject moving
- backlight risk
- better shot likely if you pause

### Why it matters
Can reinforce the “smart” feel without changing the core image engine.

### Recommendation
Useful later, but only if the underlying logic is good.
Do not add naggy UX on top of weak capture behavior.

---

## 13. Video extension path

### What it is
Later-stage expansion into:
- gyro-assisted video stabilization
- rolling-shutter correction
- hybrid still/video motion intelligence

### Why it matters
Expands the product identity, but adds significant complexity.

### Recommendation
Do this after still-photo identity is real.

---

# Recommended order of execution

## Phase 2A — still-photo intelligence core
1. Smart metering / exposure brain
2. Motion-aware subject handling
3. Gyro-assisted alignment priors
4. Advanced tone/color engine
5. RAW premium path on validated devices

## Phase 2B — product differentiation layer
6. Moderate crop-zoom super-resolution
7. Device-specific tuning profiles
8. Scene-policy routing

## Phase 2C — optional expansion
9. Tiny face helper
10. Richer shot coaching
11. Video stabilization / rolling-shutter extension
12. Optional portrait helper

---

# What to postpone on purpose

Do not prioritize these too early:
- portrait mode as a marketing crutch
- large neural enhancement models
- broad multi-feature UI complexity
- desktop-style research tooling that does not translate to device reality
- extreme zoom claims
- deep video investment before still-photo moat exists

---

# Required supporting infrastructure for Phase 2

Phase 2 work should not proceed without strengthening:
- evaluation scene set
- deterministic logging of policy decisions
- side-by-side output review workflow
- performance / thermal profiling
- per-device capability database
- fallback routing
- visual artifact taxonomy for debugging

This is not optional.
Advanced imaging features without evaluation discipline will collapse into taste drift and anecdotal tuning.

---

# Deliverables expected from Antigravity / Cowork during Phase 2

For each advanced subsystem, require:
1. problem statement
2. implementation proposal
3. interface design
4. fallback behavior
5. logging/debug hooks
6. evaluation plan
7. known failure modes
8. device-tier assumptions
9. rollout recommendation

Do not accept “implemented” without evaluation notes and failure characterization.

---

# Final strategic recommendation

Once the current handoff is fully realized, the next job is not to spray features across the app.

The next job is to create a **capture-policy and image-quality moat**.

The five most important advanced priorities are:
1. smart metering / exposure brain
2. motion-aware subject handling
3. gyro-assisted alignment priors
4. advanced tone/color engine
5. RAW premium path

These are the features that most directly increase:
- smart-camera feel
- real-world reliability
- image quality trust
- product identity
- technical defensibility

Everything else should be sequenced around those.

If Phase 2 is executed well, SmartCam stops being “a serious starter repo” and starts becoming “a genuinely differentiated imaging product.”
