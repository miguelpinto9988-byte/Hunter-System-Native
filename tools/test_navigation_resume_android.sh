#!/usr/bin/env bash
set -euo pipefail
mkdir -p app/build/qa
trap 'adb logcat -d -s HunterGuide HunterStartup AndroidRuntime "*:S" > app/build/qa/navigation-resume-logcat.txt || true' EXIT
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
adb shell am instrument -w -e class com.huntersystem.app.NavigationResumeOnDeviceTest com.huntersystem.app.test/androidx.test.runner.AndroidJUnitRunner | tee app/build/qa/navigation-resume-result.txt
grep -Eq '^OK \(2 tests\)' app/build/qa/navigation-resume-result.txt
