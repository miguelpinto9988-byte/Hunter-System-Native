#!/usr/bin/env bash
set -euo pipefail
pkg=com.huntersystem.app
runner="$pkg.test/androidx.test.runner.AndroidJUnitRunner"
report=app/build/fitness-gallery
mkdir -p "$report"
bash gradlew --no-daemon --max-workers=2 :app:assembleDebug :app:assembleDebugAndroidTest 2>&1 | tee "$report/compilacion.txt"
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# The CI launcher can raise its own background ANR on slow emulators. Keep
# system error sheets out of capture frames; instrumentation still fails on app crashes.
adb shell settings put global hide_error_dialogs 1
adb shell settings put secure anr_show_background 0
adb shell cmd connectivity airplane-mode enable
rc=0
for suite in FitnessGalleryOnDeviceTest ProfileOnDeviceTest; do
  adb shell pm clear "$pkg"
  adb shell am instrument -w -e class "$pkg.$suite" "$runner" | tee "$report/$suite.txt"
  adb shell run-as "$pkg" ls files | tr -d '\r' | grep -E '^(gallery|profile)-.*\.png$' | while read -r name; do
     adb exec-out run-as "$pkg" cat "files/$name" > "$report/$name"
  done || true
  grep -Eq '^OK \([1-9][0-9]* tests?\)' "$report/$suite.txt" || rc=1
done
adb logcat -d -s AndroidRuntime > "$report/AndroidRuntime.txt" || true
exit "$rc"
