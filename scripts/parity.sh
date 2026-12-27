#!/usr/bin/env bash
#
# Checks the recorded values of the library (core's ParityTest, headless, so it also runs in
# `mvn test`).
#
#   ./scripts/parity.sh            check against core/src/test/resources/parity/expected.txt
#   ./scripts/parity.sh --record   write that file from what the library answers now
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

record=()
[ "${1:-}" = "--record" ] && record=(-Dparity.record=true)

mvn -q test -pl core -Dtest=ParityTest -Dsurefire.failIfNoSpecifiedTests=false "${record[@]}"
if [ ${#record[@]} -gt 0 ]; then
  echo "parity: recorded $(wc -l < core/src/test/resources/parity/expected.txt) values; read the diff."
else
  echo "parity: all $(wc -l < core/src/test/resources/parity/expected.txt) values match."
fi
