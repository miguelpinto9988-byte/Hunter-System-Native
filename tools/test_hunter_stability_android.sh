#!/usr/bin/env bash
set -euo pipefail

if [[ ${QA_ROLLOVER:-false} == true ]]; then
  # Never change clocks on a physical device. This case owns a disposable CI emulator.
  test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
  adb root
  adb wait-for-device
  test "$(adb shell id -u | tr -d '\r')" = 0
  adb shell settings put global auto_time 0
  monday="$(date -u -d 'next Monday 12:00' +%s)"
  if ! adb shell cmd alarm set-time "$((monday * 1000))"; then
    adb shell date -u "$(date -u -d "@$monday" +%m%d%H%M%Y.%S)"
  fi
  adb shell date | tee android-rollover-clock.txt
  test "$(adb shell date +%u | tr -d '\r')" = 1
fi

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
if [[ "$QA_CASE" == *'#advancedUpperBodyWithoutEquipmentFitsTwentyMinutes' ]]; then
  # Keep this end-to-end path independent of clipping in the compact viewport.
  # The Library and LibraryRealNavigation jobs still use the original viewport.
  adb shell wm size 480x920
fi
if [[ "$QA_CASE" == *'#createsAdvancedProfileFromScratchAfterDataClear' ]]; then
  test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
  adb shell am instrument -w -r -e class 'com.huntersystem.app.ProfileOnDeviceTest#seedProfileForClearData' \
    com.huntersystem.app.progressqa.test/androidx.test.runner.AndroidJUnitRunner | tee android-profile-seed.txt
  grep -q 'OK (' android-profile-seed.txt
  adb shell pm clear com.huntersystem.app.progressqa | tee android-profile-clear.txt
  grep -q 'Success' android-profile-clear.txt
fi
adb shell wm size | tee android-viewport.txt
adb shell wm density | tee -a android-viewport.txt
adb shell am instrument -w -r -e class "com.huntersystem.app.$QA_CASE" com.huntersystem.app.progressqa.test/androidx.test.runner.AndroidJUnitRunner | tee android-result.txt
adb logcat -d -b crash > android-crashes.txt
if [[ "$QA_CASE" == ProfileOnDeviceTest* ]]; then
  adb logcat -d -s HunterProfile:I | tee android-profile-phases.txt || true
fi
adb logcat -d -s System.out:I | grep -F "Hunter QA:" | tee android-timings.txt || true
adb pull /sdcard/Android/data/com.huntersystem.app.progressqa/files/hunter-qa android-screens >/dev/null 2>&1 || true
grep -q "OK (" android-result.txt
if grep -Eq "FAILURES|INSTRUMENTATION_FAILED|Process crashed" android-result.txt
then exit 1
fi

if [[ "$QA_CASE" == MissionCalendarOnDeviceTest || "$QA_CASE" == *'#opensRealCalendarAndBrowsesMonths' ]]; then
    pkg=com.huntersystem.app.progressqa
    adb shell am force-stop "$pkg"
    if adb shell pidof "$pkg" | grep -Eq "[0-9]"; then exit 1; fi
    adb logcat -c
    # Diagnostic only: unavailable kernel tracing must not fail functional QA.
    panel_trace=false
    if adb shell atrace --async_start -a "$pkg" -b 16384 gfx view am > android-panel-trace-start.txt 2>&1; then
      panel_trace=true
    fi
    start=$(date +%s%3N)
    adb shell am start -W -n "$pkg/com.huntersystem.app.MainActivity" | tee android-cold-launch.txt
    grep -q "Status: ok" android-cold-launch.txt
    found=false
    for attempt in $(seq 1 10); do
      # The dump may return success without creating the file while Android is animating.
      if ! timeout 8 adb shell 'rm -f /sdcard/hunter-cold.xml; uiautomator dump /sdcard/hunter-cold.xml >&2; test -s /sdcard/hunter-cold.xml && cat /sdcard/hunter-cold.xml' > android-cold-view.txt 2>> android-cold-dump.log; then
        continue
      fi
      if grep -Eq "content-desc=\"Misiones(, seleccionada)?\"" android-cold-view.txt; then
        found=true
        echo "Hunter QA: cold launch to first UI snapshot with navigation $(( $(date +%s%3N) - start )) ms" | tee -a android-timings.txt
        break
      fi
    done
    adb logcat -d -s HunterStartup:I > android-cold-phases.txt
    if [[ ${QA_ROLLOVER:-false} == true ]]; then
      grep -Fq "rollover +7 days" android-timings.txt
      grep -Fq "weekday=MONDAY" android-timings.txt
    fi
    # The saved route may be Misiones. Visit Panel explicitly while tracing.
    if [[ "$found" == true ]]; then
      panel_xy=$(python3 - android-cold-view.txt <<'PY' || true
import re
import sys
import xml.etree.ElementTree as ET
for node in ET.parse(sys.argv[1]).iter("node"):
    if node.get("content-desc") in ("Panel", "Panel, seleccionada"):
        points = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
        if len(points) == 4:
            print((points[0] + points[2]) // 2, (points[1] + points[3]) // 2)
            break
PY
)
      if [[ -n "$panel_xy" ]]; then
        read -r panel_x panel_y <<< "$panel_xy"
        adb shell input tap "$panel_x" "$panel_y"
        timeout 8 adb shell uiautomator dump /sdcard/hunter-panel.xml >/dev/null 2>&1 &&
          adb shell cat /sdcard/hunter-panel.xml > android-panel-view.txt || true
      fi
    fi
    if [[ "$panel_trace" == true ]]; then
      adb shell atrace --async_stop > android-panel-trace.txt 2>&1 || true
      grep -F "Hunter.Panel." android-panel-trace.txt > android-panel-markers.txt || true
    fi
    if [[ "$found" == true ]]; then
      adb shell dumpsys meminfo "$pkg" > android-panel-memory.txt || true
    fi
    test "$found" = true
fi
