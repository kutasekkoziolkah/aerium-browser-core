#!/usr/bin/env bash
# Copyright 2026 Aerium Browser
# SPDX-License-Identifier: GPL-3.0-only
#
# Sourced by build.sh instead of its default refresh step when AERIUM_UI_DIR is
# set. Refresh the Chromium tree from the core patches plus the UI patches.

AERIUM_ENGINE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
AERIUM_CORE_DIR="${SCRIPT_DIR:-$(cd "$AERIUM_ENGINE_DIR/../.." && pwd)}"

python3 "$AERIUM_CORE_DIR/refresh.py" refresh \
    --src . \
    --cache out/aerium-pristine \
    --base "$AERIUM_CORE_DIR/patches" \
    "$AERIUM_CORE_DIR/patches" "$AERIUM_ENGINE_DIR/patches"
