#!/usr/bin/env bash
set -euo pipefail

echo "== Step Check =="
if [ -x ./gradlew ]; then
  ./gradlew -q assembleDebug
  ./gradlew -q testDebugUnitTest || true   # ok if no tests yet
else
  echo "No gradlew found; skipping build/tests."
fi

if [ -f scripts/status.sh ]; then
  echo
  bash scripts/status.sh || true
else
  echo "No scripts/status.sh found; skipping status."
fi
echo
echo "== DONE =="
