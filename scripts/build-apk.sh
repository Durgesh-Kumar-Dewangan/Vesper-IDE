#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

BUILD_TYPE="${1:-debug}"
mkdir -p ./repo

if [ "$BUILD_TYPE" = "release" ]; then
  echo "Building Vesper IDE Release APK..."
  ./gradlew :app:assembleRelease
  APK_SRC="app/build/outputs/apk/release/app-release.apk"
else
  echo "Building Vesper IDE Debug APK..."
  ./gradlew :app:assembleDebug
  APK_SRC="app/build/outputs/apk/debug/app-debug.apk"
fi

if [ ! -f "$APK_SRC" ]; then
  echo "Error: APK not found at $APK_SRC" >&2
  exit 1
fi

cp "$APK_SRC" "./repo/vesper-ide.apk"
echo "Packaged APK successfully -> ./repo/vesper-ide.apk"
ls -lh "./repo/vesper-ide.apk"
