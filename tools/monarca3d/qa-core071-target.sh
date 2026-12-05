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
adb shell am instrument -w -r -e class com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_01,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_02,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_03,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_04,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_05,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_06,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_07,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_08,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_09,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_10,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_11,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_12,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_13,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_14,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_15,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_16,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_17,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_18,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_19,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_20,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_21,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_22,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_23,com.huntersystem.app.MonarcaDemoOnDeviceTest#exactCoreAddendum071_24 "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee app/build/qa/monarca3d-result.txt
grep -Eq '^OK \(24 tests\)' app/build/qa/monarca3d-result.txt
