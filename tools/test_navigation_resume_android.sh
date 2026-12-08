#!/usr/bin/env bash
set -euo pipefail
mkdir -p app/build/qa
trap 'adb logcat -d -s HunterGuide HunterStartup AndroidRuntime "*:S" > app/build/qa/navigation-resume-logcat.txt || true' EXIT
adb shell wm size 480x960
adb shell wm density 160
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
runner="$(adb shell pm list instrumentation | tr -d '\r' | awk '$1 ~ /^instrumentation:com\.huntersystem\.app(\.progressqa)?\.test\/androidx\.test\.runner\.AndroidJUnitRunner$/ {sub(/^instrumentation:/, "", $1); print $1}')"
test -n "$runner"
adb shell am instrument -w -e class com.huntersystem.app.NavigationResumeOnDeviceTest "$runner" | tee app/build/qa/navigation-resume-result.txt
grep -Eq '^OK \(2 tests\)' app/build/qa/navigation-resume-result.txt
