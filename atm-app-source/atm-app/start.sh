#!/usr/bin/env bash
set -euo pipefail
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
BUILD_DIR="$(mktemp -d)"
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" "$ROOT/Customer.java" "$ROOT/Bank.java" "$ROOT/ATMTest.java" "$ROOT/ATMApplication.java"
if [[ "${1:-}" == "--test" ]]; then
  java -ea -cp "$BUILD_DIR" ATMApplication --test
else
  java -cp "$BUILD_DIR" ATMApplication
fi
