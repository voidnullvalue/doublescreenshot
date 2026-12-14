#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac --release 8 -d "$T" $(find stubs src tests -name '*.java')
java -cp "$T" dev.dualscreenshot.Test
