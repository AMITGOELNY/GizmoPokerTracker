"""Check that a Gradle test task reported the expected cases on this runner."""
import argparse
import os
import xml.etree.ElementTree as ET
from pathlib import Path

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("results", type=Path)
parser.add_argument("minimum", type=int)
args = parser.parse_args()
reports = list(args.results.glob("TEST-*.xml"))
counts = {"tests": 0, "skipped": 0, "errors": 0, "failures": 0}
for report in reports:
    suite = ET.parse(report).getroot()
    for key in counts:
        counts[key] += int(suite.get(key, "0"))
executed = counts["tests"] - counts["skipped"]
print(f"{args.results}: {executed} executed across {len(reports)} suites, {counts}")
if os.environ.get("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
        print(f"- `{args.results}` — {executed} executed, {counts['skipped']} skipped", file=summary)
if executed < args.minimum or counts["skipped"] or counts["errors"] or counts["failures"]:
    raise SystemExit(f"Expected at least {args.minimum} executed tests with no skips or failures")
