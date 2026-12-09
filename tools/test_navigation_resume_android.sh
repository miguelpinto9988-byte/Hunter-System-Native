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
suite=com.huntersystem.app.NavigationResumeOnDeviceTest
runner=com.huntersystem.app.test/androidx.test.runner.AndroidJUnitRunner
for method in missionWindowRestoresOnNewActivityAndStaysClosedWhenDismissed registeredSetWindowAndGuidedRemainderSurviveBackgroundAndRecreation savedTaskBundleKeepsOptionalRoutineStackAndCursorButNotImportPayload; do
  adb shell pm clear com.huntersystem.app
  result="app/build/qa/navigation-resume-${method}.txt"
  adb shell am instrument -w -e class "$suite#$method" "$runner" | tee "$result"
  grep -Eq '^OK \(1 test\)' "$result"
done
