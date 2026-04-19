# Android Build Bootstrap

Because this package was assembled in an environment without a ready Android SDK + Gradle wrapper jar, do this first on the target build machine:

1. open repo root
2. ensure Android Studio or command-line Android SDK is installed
3. if wrapper is absent, generate it once:
   - `gradle wrapper`
4. then run:
   - `./gradlew :app:assembleDebug`
   - `./gradlew :app:testDebugUnitTest`

## Minimum expected first-pass fixes

- dependency/version nudges if the target machine differs
- manifest or theme cleanup if Android Studio flags anything
- permission flow implementation
- replacing placeholder preview screen with real preview surface

Do not treat bootstrap friction as a reason to re-architect the repo.
