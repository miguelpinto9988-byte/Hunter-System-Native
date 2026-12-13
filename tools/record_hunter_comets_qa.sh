#!/usr/bin/env bash
set -euo pipefail
out="$RUNNER_TEMP/hunter-comets"
pkg=com.huntersystem.app.progressqa
runner="$pkg.test/androidx.test.runner.AndroidJUnitRunner"
timeout 30s adb shell wm size 720x1600
timeout 15s adb shell wm density 280
timeout 15s adb shell settings put global animator_duration_scale 1
timeout 65s adb install -r app/build/outputs/apk/debug/app-debug.apk
timeout 35s adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
timeout 15s adb shell pm list instrumentation | tee "$out/instrumentation.txt"
grep -F "$runner" "$out/instrumentation.txt"
result=0
timeout 100s adb shell am instrument -w -e class com.huntersystem.app.MissionWindowPreviewOnDeviceTest -e captureTheme "$1" -e captureComets true "$runner" > "$out/result.txt" 2>&1 || result=$?
cat "$out/result.txt"
for i in {0..4}; do
  name="hunter-comet-frame-$i.png"
  if ! timeout 12s adb exec-out run-as "$pkg" cat "files/$name" > "$out/$name"; then
    rm -f "$out/$name"
  fi
done
if ! timeout 12s adb exec-out run-as "$pkg" cat files/hunter-mission-preview.png > "$out/Mision_del_dia.png"; then
  rm -f "$out/Mision_del_dia.png"
fi
test "$result" = 0
grep -F 'OK (1 test)' "$out/result.txt"
test -s "$out/hunter-comet-frame-0.png"
