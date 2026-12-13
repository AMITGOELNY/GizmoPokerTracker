#!/usr/bin/env bash
# Run from the repository root on an Apple Silicon host.
set -euo pipefail

case "${1:-}" in
  debug|full)
    xcodebuild -version
    tasks=(:composeApp:linkDebugFrameworkIosSimulatorArm64)
    if [[ "$1" == full ]]; then
      tasks+=(:composeApp:linkReleaseFrameworkIosArm64)
    fi
    ./gradlew "${tasks[@]}"
    xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
      -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO ARCHS=arm64 build
    ;;
  tests)
    ./gradlew :feature:feature-{auth,tracker,cards,feed}:iosSimulatorArm64Test
    for suite in auth:19 tracker:20 cards:20 feed:16; do
      python3 .github/scripts/check-tests.py "feature/feature-${suite%:*}/build/test-results/iosSimulatorArm64Test" "${suite#*:}"
    done
    ;;
  *)
    echo "Usage: $0 debug|full|tests" >&2
    exit 2
    ;;
esac
