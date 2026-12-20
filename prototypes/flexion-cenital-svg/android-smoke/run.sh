#!/usr/bin/env bash
set -euo pipefail
q="$RUNNER_TEMP/hunter-offline"
trap 'timeout 8 adb logcat -d -s HunterOfflineQA:* AndroidRuntime:E > "$q/run.log" || true; cat "$q/run.log"' EXIT
# Older system images may stop the svc process after changing radio state.
# The APK also has no INTERNET permission and explicitly blocks network loading.
timeout 8 adb shell cmd connectivity airplane-mode enable || true
timeout 8 adb shell settings put global airplane_mode_on 1
timeout 8 adb shell am broadcast -a android.intent.action.AIRPLANE_MODE --ez state true || true
timeout 8 adb shell svc wifi disable || true
timeout 8 adb shell svc data disable || true
test "$(timeout 8 adb shell settings get global airplane_mode_on | tr -d '\r')" = "1"
echo 'Airplane mode flag verified; diagnostic APK does not request Internet'
timeout 25 adb install "$q/offline.apk"
timeout 12 adb shell am start -n pe.hunter.offlineqa/.OfflineProbe
end=$((SECONDS+65))
while ((SECONDS<end)); do
    line="$(timeout 4 adb logcat -d -s HunterOfflineQA:* | grep -E 'HUNTER_OFFLINE_QA_(PASS|FAIL) sdk=' | tail -1 || true)"
    if [[ "$line" == *HUNTER_OFFLINE_QA_PASS* ]]; then exit 0; fi
    if [[ "$line" == *HUNTER_OFFLINE_QA_FAIL* ]]; then exit 1; fi
    sleep 1
done
echo 'No terminal signal from the standalone QA Activity' >&2
exit 1
