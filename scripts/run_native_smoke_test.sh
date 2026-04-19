#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT_DIR}/.native_test_build"

rm -rf "${BUILD_DIR}"
mkdir -p "${BUILD_DIR}"

c++ -std=c++20   "${ROOT_DIR}/app/src/main/cpp/burst_pipeline.cpp"   "${ROOT_DIR}/native_tests/test_burst_pipeline.cpp"   -o "${BUILD_DIR}/test_burst_pipeline"

"${BUILD_DIR}/test_burst_pipeline"
