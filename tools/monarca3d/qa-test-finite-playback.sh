#!/usr/bin/env bash
set -euo pipefail
[[ "${GITHUB_REF:-}" == 'refs/heads/qa/monarca-replay-189-254-267-268' ]]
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
cases='com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaHomeWalkingLunge23,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaHomeWalkingLunge23Pause23,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaHomeWalkingLunge23Tempo23,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaSquatstepShort,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaNew46Toewalk,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaNew46Heelwalk,com.huntersystem.app.MonarcaDemoOnDeviceTest#travelQaSquat'
adb shell am instrument -w -r -e class "$cases" "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee app/build/qa/monarca3d-result.txt
grep -Eq '^OK \(7 tests\)' app/build/qa/monarca3d-result.txt
