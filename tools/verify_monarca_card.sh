#!/usr/bin/env bash
set -euo pipefail
pkg=com.huntersystem.app
report=app/build/tarjeta-qa
mkdir -p "$report"
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell settings put global hide_error_dialogs 1
adb shell settings put secure anr_show_background 0
adb shell cmd connectivity airplane-mode enable
adb shell pm clear "$pkg"
adb shell wm size 768x1536
adb shell wm density 320
set +e
adb shell am instrument -w -e class "$pkg.HunterCardArtOnDeviceTest" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee "$report/instrumentacion.txt"
set -e
for name in perfil panel; do
  adb exec-out run-as "$pkg" cat "files/tarjeta-$name.png" > "$report/tarjeta-$name.png" || true
done
adb logcat -d -s AndroidRuntime > "$report/AndroidRuntime.txt" || true
grep -Eq '^OK \(2 tests\)' "$report/instrumentacion.txt"
