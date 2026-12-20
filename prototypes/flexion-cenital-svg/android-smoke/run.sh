#!/usr/bin/env bash
set -euo pipefail
q="$RUNNER_TEMP/hunter-offline"
trap 'adb logcat -d -s HunterOfflineQA:* > "$q/run.log"; cat "$q/run.log"' EXIT
adb shell svc wifi disable
adb shell svc data disable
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
