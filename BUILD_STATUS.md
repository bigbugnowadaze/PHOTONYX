# Build Status

## What was validated in this environment

Validated:
- package unzips cleanly
- repository structure is coherent
- `STRUCTURE.json` and `tasks.json` are valid JSON
- native code under `app/src/main/cpp` compiles with CMake-compatible flags
- `native_tests/test_burst_pipeline.cpp` was compiled and executed successfully
- the Antigravity handoff files are present and aligned with the repo structure

Partially validated:
- Kotlin source structure looks coherent for an Android app shell
- Gradle files are internally consistent at the text level

Not validated here:
- full Gradle sync
- Android app compile
- Compose runtime
- CameraX / Camera2 runtime
- JNI wiring inside a real APK
- device permissions flow
- camera, RAW, gyro, metadata behavior on physical phones

## Why full Android build was not validated here

This environment does not provide a ready Android SDK + Gradle wrapper jar combination for a full app build. The repo therefore includes:
- real source scaffolding
- native smoke tests
- explicit placeholder markers
- helper scripts
- bootstrap instructions for Cowork / Antigravity

## Immediate next validation steps on a build machine

1. generate or restore Gradle wrapper
2. run `./gradlew :app:assembleDebug`
3. run `./gradlew :app:testDebugUnitTest`
4. install on one Pixel-class device and one non-Pixel Android device
5. confirm:
   - app launches
   - camera permission flow works
   - native library loads
   - capability summary renders
   - debug placeholder screen behaves cleanly

## Placeholder boundaries

These parts are intentionally starter-only:
- burst scoring metrics are heuristic placeholders
- no real capture pipeline yet
- no real frame alignment yet
- no real merge engine yet
- no real tone/color engine yet
- no real stabilization path yet

The starter repo is meant to eliminate setup ambiguity, not fake pipeline completion.
