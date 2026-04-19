#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT_DIR}/.policy_test_build"

rm -rf "${BUILD_DIR}"
mkdir -p "${BUILD_DIR}"

kotlinc   "${ROOT_DIR}/app/src/main/java/com/harrowhaus/smartcam/policy/DeviceCapability.kt"   "${ROOT_DIR}/tools/policy_smoke.kt"   -include-runtime   -d "${BUILD_DIR}/policy-smoke.jar"

java -jar "${BUILD_DIR}/policy-smoke.jar"
