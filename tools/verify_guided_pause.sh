#!/usr/bin/env bash
set -euo pipefail
pkg=com.huntersystem.app
report=app/build/tablet-sesion
mkdir -p "$report"
adb shell wm size 1200x1920
adb shell wm density 220
adb shell wm size > "$report/tablet.txt"
adb shell wm density >> "$report/tablet.txt"
adb shell settings put global hide_error_dialogs 1
adb shell settings put secure anr_show_background 0
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell cmd connectivity airplane-mode enable
set +e
adb shell am instrument -w -e class "$pkg.GuidedSessionPauseControlsTest" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee "$report/instrumentacion.txt"
set -e
for item in 01-calentamiento 02-ejercicio; do
  adb exec-out run-as "$pkg" cat "files/gallery-dark-tablet-$item.png" > "$report/$item.png" || true
done
grep -Eq '^OK \(1 test\)' "$report/instrumentacion.txt"
