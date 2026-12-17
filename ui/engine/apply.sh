#!/usr/bin/env bash
# Copyright 2026 Aerium Browser
# SPDX-License-Identifier: GPL-3.0-only
#
# Sourced by build.sh from inside the Chromium checkout, right after the core
# apply.sh. Copies the Purple Swag UI sources into aerium/ui and opens the
# visibility of Material Components for that target.

AERIUM_ENGINE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

mkdir -p aerium/ui/java/src/com/aeriumbrowser/android/ui
cp "$AERIUM_ENGINE_DIR/BUILD.gn" aerium/ui/BUILD.gn
cp "$AERIUM_ENGINE_DIR/java/src/com/aeriumbrowser/android/ui/AeriumUiProvider.java" \
    aerium/ui/java/src/com/aeriumbrowser/android/ui/
cp "$AERIUM_ENGINE_DIR/java/src/com/aeriumbrowser/android/ui/PurpleSwagUi.java" \
    aerium/ui/java/src/com/aeriumbrowser/android/ui/

# Material Components is only visible to its own GN directory upstream. Let the
# Aerium UI depend on it without touching the vendored AAR itself.
python3 - <<'PY'
path = "third_party/android_deps/BUILD.gn"
with open(path, encoding="utf-8") as f:
    text = f.read()
old = 'visibility = [ "//third_party/android_deps:*" ]'
new = 'visibility = [ "//third_party/android_deps:*", "//aerium/*" ]'
if old in text:
    with open(path, "w", encoding="utf-8") as f:
        f.write(text.replace(old, new))
    print("[aerium] material visibility opened for //aerium/*")
PY

echo "[aerium] Purple Swag UI sources staged in aerium/ui"
