#!/usr/bin/env bash
set -euo pipefail
q="$RUNNER_TEMP/hunter-offline"
trap 'adb logcat -d -s HunterOfflineQA:* > "$q/run.log"; cat "$q/run.log"' EXIT
# Older system images may stop the svc process after changing radio state.
# The APK also has no INTERNET permission and explicitly blocks network loading.
adb shell cmd connectivity airplane-mode enable || true
adb shell settings put global airplane_mode_on 1
adb shell am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true || true
adb shell svc wifi disable || true
adb shell svc data disable || true
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = "1"
echo 'Airplane mode flag verified; diagnostic APK does not request Internet'
adb install "$q/offline.apk"
adb logcat -c
adb shell am start -W -n pe.hunter.offlineqa/.OfflineProbe
for _ in $(seq 1 55); do
    line="$(adb logcat -d -s HunterOfflineQA:* | grep -E 'HUNTER_OFFLINE_QA_(PASS|FAIL) sdk=' | tail -1 || true)"
    if [[ "$line" == *HUNTER_OFFLINE_QA_PASS* ]]; then exit 0; fi
    if [[ "$line" == *HUNTER_OFFLINE_QA_FAIL* ]]; then exit 1; fi
    sleep 1
done
echo 'No terminal signal from the standalone QA Activity' >&2
exit 1
