#!/usr/bin/env bash
set -eu
out="$RUNNER_TEMP/hunter-comets"
adb shell wm size 720x1600
adb shell wm density 280
adb shell settings put global animator_duration_scale 1
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class com.huntersystem.app.MissionWindowPreviewOnDeviceTest -e captureTheme "$1" -e captureComets true com.huntersystem.app.test/androidx.test.runner.AndroidJUnitRunner > "$out/result.txt" 2>&1 &
test_pid=$!
for i in $(seq 1 75); do
  if adb shell run-as com.huntersystem.app test -s files/hunter-mission-record-ready; then break; fi
  kill -0 "$test_pid" || { cat "$out/result.txt"; exit 1; }
  sleep 1
done
adb shell run-as com.huntersystem.app test -s files/hunter-mission-record-ready
adb exec-out run-as com.huntersystem.app cat files/hunter-mission-preview.png > "$out/Mision_del_dia.png"
adb shell screenrecord --size 720x1600 --bit-rate 5000000 --time-limit 11 /sdcard/hunter-comets.mp4
adb pull /sdcard/hunter-comets.mp4 "$out/Mision_del_dia.mp4"
wait "$test_pid"
cat "$out/result.txt"
grep -F 'OK (1 test)' "$out/result.txt"
test -s "$out/Mision_del_dia.mp4"
