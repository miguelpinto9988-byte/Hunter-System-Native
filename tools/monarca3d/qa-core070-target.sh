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
adb shell am instrument -w -r -e class com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_01,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_02,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_03,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_04,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_05,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_06,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_07,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_08,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_09,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_10,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_11,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_12,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_13,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_14,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_15,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_16,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_17,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_18,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_19,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_20,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_21,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_22,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_23,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum070_24 "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee app/build/qa/monarca3d-result.txt
grep -Eq '^OK \(24 tests\)' app/build/qa/monarca3d-result.txt
