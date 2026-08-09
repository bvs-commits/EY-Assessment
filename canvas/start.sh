#!/usr/bin/env bash
set -euo pipefail
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
BUILD_DIR="$(mktemp -d)"
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" "$ROOT/Canvas.java" "$ROOT/CanvasApplication.java" "$ROOT/CanvasTest.java"
if [[ "${1:-}" == "--test" ]]; then
  java -ea -cp "$BUILD_DIR" CanvasTest
else
  java -cp "$BUILD_DIR" CanvasApplication
fi
