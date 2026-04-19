# Test Report

This report covers checks actually executed while assembling this package.

## Executed checks

### 1. Package verification
Command intent:
- verify required files exist
- validate JSON files parse cleanly

Result:
- PASS

### 2. Native smoke test
Command intent:
- compile starter native burst pipeline code
- run a deterministic smoke test against synthetic frames

Result:
- PASS

Observed output:
- native library description string emitted
- sharp synthetic frame scored above flat frame
- process exited successfully

### 3. Kotlin policy smoke test
Command intent:
- compile and run pure Kotlin policy logic without Android SDK
- verify a strong-capability device maps to RAW burst policy

Result:
- PASS

## Important limitations

These checks do **not** prove Android app build success.
They prove:
- the package is structurally real
- some core starter logic compiles and runs
- the repo is more trustworthy than a docs-only handoff
