#!/usr/bin/env bash
set -euo pipefail
mkdir -p app/build/qa
adb shell wm size 480x960
adb shell wm density 160
adb shell svc wifi disable
adb shell svc data disable
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
device_id=com.huntersystem.app.progressqa
apk=app/build/outputs/apk/debug/app-debug.apk
test_apk=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb install -r "$apk"
adb install -r "$test_apk"
trap 'adb logcat -d > app/build/qa/monarca3d-device.log || true; adb exec-out screencap -p > app/build/qa/monarca3d-device.png || true' EXIT
adb shell am instrument -w -r -e class com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_01,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_02,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_03,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_04,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_05,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_06,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_07,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_08,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_09,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_10,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_11,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum067_12 "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee app/build/qa/monarca3d-result.txt
grep -Eq '^OK \(12 tests\)' app/build/qa/monarca3d-result.txt
