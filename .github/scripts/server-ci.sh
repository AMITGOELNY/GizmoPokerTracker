#!/usr/bin/env bash
set -euo pipefail

./gradlew :server:test :server:koverXmlReport :server:installShadowDist
python3 .github/scripts/check-tests.py server/build/test-results/test 85
python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse("server/build/reports/kover/report.xml").getroot()
lines = root.find("counter[@type='LINE']")
if lines is None or int(lines.get("covered", 0)) == 0:
    raise SystemExit("No server lines covered")
PY
test -x server/build/install/server-shadow/bin/server
test -s server/build/install/server-shadow/lib/server-all.jar

# Keep timing checks out of the coverage-instrumented test invocation.
./gradlew :server:performanceTest
python3 .github/scripts/check-tests.py server/build/test-results/performanceTest 5
