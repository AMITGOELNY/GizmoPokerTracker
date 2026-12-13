#!/usr/bin/env bash
# Run from the repository root. The second argument controls Apple device linking.
set -euo pipefail

check_features() {
  local task="$1" suite
  for suite in auth:19 tracker:20 cards:20 feed:16; do
    python3 .github/scripts/check-tests.py \
      "feature/feature-${suite%:*}/build/test-results/$task" "${suite#*:}"
  done
}

case "${1:-}" in
  quality)
    ./gradlew ktlintCheck
    ./gradlew -p build-logic :convention:build
    ;;
  android)
    ./gradlew :androidApp:assembleDebug :androidApp:assembleRelease \
      :feature:feature-{auth,tracker,cards,feed}:testAndroidHostTest
    check_features testAndroidHostTest
    ;;
  desktop)
    ./gradlew :composeApp:createDistributable :composeApp:desktopTest \
      :core:core-database:desktopTest :core:core-database:verifySqlDelightMigration \
      :feature:feature-{auth,tracker,cards,feed}:desktopTest
    python3 .github/scripts/check-tests.py composeApp/build/test-results/desktopTest 4
    python3 .github/scripts/check-tests.py core/core-database/build/test-results/desktopTest 1
    check_features desktopTest
    ;;
  apple)
    tasks=(:composeApp:linkDebugFrameworkIosSimulatorArm64)
    case "${2:-}" in
      debug) ;;
      full) tasks+=(:composeApp:linkReleaseFrameworkIosArm64) ;;
      *) echo "Apple mode must be debug or full" >&2; exit 2 ;;
    esac
    xcodebuild -version
    ./gradlew "${tasks[@]}"
    xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
      -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO ARCHS=arm64 build
    ./gradlew :feature:feature-{auth,tracker,cards,feed}:iosSimulatorArm64Test
    check_features iosSimulatorArm64Test
    ;;
  *)
    echo "Usage: $0 quality|android|desktop|apple [debug|full]" >&2
    exit 2
    ;;
esac
