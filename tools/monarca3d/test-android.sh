#!/usr/bin/env bash
set -euo pipefail
mkdir -p app/build/qa
adb shell wm size 480x960
adb shell wm density 160
adb shell svc wifi disable
# The emulator can report boot complete before the Android phone service is ready.
# Only retry network setup; the actual offline assertions and tests remain unchanged.
phone_ready=false
for attempt in {1..15}; do
    if adb shell svc data disable; then
        phone_ready=true
        break
    fi
    sleep 2
done
if [[ "$phone_ready" != true ]]; then
    echo "Android phone service did not start; offline verification not run." >&2
    exit 1
fi
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
device_id=com.huntersystem.app.progressqa
apk=app/build/outputs/apk/debug/app-debug.apk
test_apk=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb install -r "$apk"
adb install -r "$test_apk"
trap 'adb logcat -d > app/build/qa/monarca3d-device.log || true; adb exec-out screencap -p > app/build/qa/monarca3d-device.png || true' EXIT
probe="${MONARCA_DEMO_TEST_ID:-hs379-scapular}"
shard_count="${MONARCA_QA_SHARD_COUNT:-1}"
shard_index="${MONARCA_QA_SHARD_INDEX:-0}"
total_expected=1186
classes="$(python3 tools/monarca3d/android_shard.py select "$total_expected" "$shard_count" "$shard_index")"
printf '%s\n' "$classes" > app/build/qa/monarca3d-expected-methods.txt
adb shell am instrument -w -r -e monarca_demo_id "$probe" -e class "$classes" "$device_id.test/androidx.test.runner.AndroidJUnitRunner" | tee app/build/qa/monarca3d-result.txt
python3 tools/monarca3d/android_shard.py check "$total_expected" "$shard_count" "$shard_index" app/build/qa/monarca3d-result.txt
