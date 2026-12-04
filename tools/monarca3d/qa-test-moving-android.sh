#!/usr/bin/env bash
set -euo pipefail
[[ "${GITHUB_REF:-}" == 'refs/heads/qa/monarca-deadlift-bars-279-280' ]]
[[ "${GITHUB_EVENT_NAME:-}" == 'push' ]]
mkdir -p app/build/qa
adb shell wm size 480x960
adb shell wm density 160
adb shell svc wifi disable
adb shell svc data disable
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
device_id=com.huntersystem.app.progressqa
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
trap 'adb logcat -d > app/build/qa/monarca3d-device.log || true; adb exec-out screencap -p > app/build/qa/monarca3d-device.png || true' EXIT
cases='com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymDeadBb23Tempo23,com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymDeadBb23Pause23,com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymDeadBb23,com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymSumoBb23Tempo23,com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymSumoBb23Pause23,com.huntersystem.app.MonarcaDemoOnDeviceTest#qaBarGymSumoBb23'
for width in 480 344; do
  adb shell wm size "${width}x960"
  sleep 2
  log="app/build/qa/monarca3d-result-${width}.txt"
  adb shell am instrument -w -r -e class "$cases" "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee "$log"
  grep -Eq '^OK \(6 tests\)' "$log"
done
