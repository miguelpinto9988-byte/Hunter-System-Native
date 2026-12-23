#!/usr/bin/env bash
set -euo pipefail
mkdir -p app/build/qa
trap 'adb logcat -d > app/build/qa/finite-replay-logcat.txt || true; adb exec-out screencap -p > app/build/qa/finite-replay-screen.png || true; adb exec-out run-as com.huntersystem.app.progressqa tar -C files -cf - finite-replay-captures > app/build/qa/finite-replay-captures.tar || true' EXIT
SDK_ROOT="${ANDROID_HOME:-/usr/local/lib/android/sdk}"
yes | "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null || true
"$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" "platforms;android-36" "build-tools;36.0.0"
bash gradlew --no-daemon --max-workers=2 -PmonarcaParallelQa=true :app:assembleDebug :app:assembleDebugAndroidTest
adb shell wm size 480x960
adb shell wm density 160
adb shell svc wifi disable
for attempt in {1..15}; do
  if adb shell svc data disable; then break; fi
  sleep 2
done
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class com.huntersystem.app.MonarcaFinitePlaybackOnDeviceTest com.huntersystem.app.progressqa.test/androidx.test.runner.AndroidJUnitRunner | tee app/build/qa/finite-replay-result.txt
grep -Eq 'OK \(7 tests\)' app/build/qa/finite-replay-result.txt
! grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED|Error in ' app/build/qa/finite-replay-result.txt
