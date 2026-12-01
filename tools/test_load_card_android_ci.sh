#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
pkg=com.huntersystem.app.progressqa
runner="$pkg.test/androidx.test.runner.AndroidJUnitRunner"
test_class=com.huntersystem.app.ProfileOnDeviceTest
base="$RUNNER_TEMP/monarca-base"
report=app/build/qa
new_apk=app/build/outputs/apk/debug/app-debug.apk
new_test=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
mkdir -p "$report"
trap 'adb logcat -d -s HunterStartup HunterProfile AndroidRuntime ActivityManager > "$report/logcat.txt" || true' EXIT

run_test() {
  local name="$1"
  adb shell am instrument -w -e class "$test_class" "$runner" | tee "$report/$name.txt"
  grep -Eq 'OK \(1 test\)' "$report/$name.txt"
}
enter_existing() {
  # The QA application ID is suffixed, but the activity class keeps its Kotlin package.
  adb shell am start -W -n "$pkg/com.huntersystem.app.MainActivity" | tee "$report/upgrade-launch.txt"
  grep -Eq '^Status: ok[[:space:]]*
  local deadline=$((SECONDS + 60))
  while (( SECONDS < deadline )); do
    adb shell uiautomator dump /sdcard/monarca-upgrade.xml >/dev/null 2>&1 || true
    adb exec-out cat /sdcard/monarca-upgrade.xml > "$report/upgrade-ui.xml" || true
    if grep -Fq 'text="Ejercicios"' "$report/upgrade-ui.xml"; then return; fi
    sleep 2
  done
  echo "Existing profile did not reach app navigation" >&2
  return 1
}

adb install "$new_apk"
adb install "$new_test"
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
adb shell am instrument -w -e class com.huntersystem.app.LoadRecommendationOnDeviceTest "$runner" | tee "$report/load-card-offline.txt"
grep -Fq 'OK (3 tests)' "$report/load-card-offline.txt"
# The end-to-end card test deliberately writes a synthetic profile and workout.
# Clear only the emulator's isolated QA package before testing first launch.
test "$(adb shell pm clear "$pkg" | tr -d '\r')" = Success
run_test fresh-candidate
adb uninstall "$pkg.test"
adb uninstall "$pkg"

adb install "$base/app/build/outputs/apk/debug/app-debug.apk"
adb install "$base/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
run_test seed-baseline
adb shell am force-stop "$pkg"
adb exec-out run-as "$pkg" cat files/hunter-system-native.json > "$report/before.json"
python3 - "$report/before.json" "$base/app/src/main/assets/catalog.json" <<'PY'
import datetime,json,sys
path=sys.argv[1]
with open(path) as f: state=json.load(f)
assert state.get("p") or state.get("profile"), sorted(state)
with open(sys.argv[2]) as f:
    exercise=next(row for row in json.load(f) if row["id"]=="pushup")
history=state.setdefault("logs", {})
history[(datetime.date.today()-datetime.timedelta(days=10)).isoformat()] = {
    "complete":True,"rpe":6,"qaLegacyMarker":"retain-existing-session",
    "items":[{"id":exercise["id"],"sets":1,"target":10,
              "actual":[{"done":True,"value":10,"kg":0}]}]}
with open(path,"w") as f: json.dump(state,f,ensure_ascii=False)
PY
adb shell -T "run-as $pkg sh -c 'cat > files/hunter-system-native.json'" < "$report/before.json"
adb install -r "$new_apk"
adb shell dumpsys package "$pkg" | grep 'versionCode=135'
enter_existing
adb exec-out run-as "$pkg" cat files/hunter-system-native.json > "$report/after.json"
python3 - "$report/before.json" "$report/after.json" <<'PY'
import json,sys
before,after=[json.load(open(p)) for p in sys.argv[1:]]
key="profile" if "profile" in before else "p"
assert before[key] and after[key]==before[key], "Profile changed on update"
for date,entry in before["logs"].items():
    assert after["logs"][date]==entry, f"Saved session changed: {date}"
entry=next(e for e in after["logs"].values() if e.get("qaLegacyMarker")=="retain-existing-session")
assert entry["rpe"] == 6 and entry["items"][0]["id"]=="pushup"
assert entry["items"][0]["actual"] == [{"done":True,"value":10,"kg":0}]
print("Existing profile, legacy workout item, and completed set kept after update")
PY

printf 'Baseline APK bytes: %s\n' "$(stat -c %s "$base/app/build/outputs/apk/debug/app-debug.apk")"
printf 'Candidate APK bytes: %s\n' "$(stat -c %s "$new_apk")"
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --print-certs "$new_apk"
 "$report/upgrade-launch.txt"
  local deadline=$((SECONDS + 60))
  while (( SECONDS < deadline )); do
    adb shell uiautomator dump /sdcard/monarca-upgrade.xml >/dev/null 2>&1 || true
    adb exec-out cat /sdcard/monarca-upgrade.xml > "$report/upgrade-ui.xml" || true
    if grep -Fq 'text="Ejercicios"' "$report/upgrade-ui.xml"; then return; fi
    sleep 2
  done
  echo "Existing profile did not reach app navigation" >&2
  return 1
}

adb install "$new_apk"
adb install "$new_test"
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
adb shell am instrument -w -e class com.huntersystem.app.LoadRecommendationOnDeviceTest "$runner" | tee "$report/load-card-offline.txt"
grep -Fq 'OK (3 tests)' "$report/load-card-offline.txt"
# The end-to-end card test deliberately writes a synthetic profile and workout.
# Clear only the emulator's isolated QA package before testing first launch.
test "$(adb shell pm clear "$pkg" | tr -d '\r')" = Success
run_test fresh-candidate
adb uninstall "$pkg.test"
adb uninstall "$pkg"

adb install "$base/app/build/outputs/apk/debug/app-debug.apk"
adb install "$base/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
run_test seed-baseline
adb shell am force-stop "$pkg"
adb exec-out run-as "$pkg" cat files/hunter-system-native.json > "$report/before.json"
python3 - "$report/before.json" "$base/app/src/main/assets/catalog.json" <<'PY'
import datetime,json,sys
path=sys.argv[1]
with open(path) as f: state=json.load(f)
assert state.get("p") or state.get("profile"), sorted(state)
with open(sys.argv[2]) as f:
    exercise=next(row for row in json.load(f) if row["id"]=="pushup")
history=state.setdefault("logs", {})
history[(datetime.date.today()-datetime.timedelta(days=10)).isoformat()] = {
    "complete":True,"rpe":6,"qaLegacyMarker":"retain-existing-session",
    "items":[{"id":exercise["id"],"sets":1,"target":10,
              "actual":[{"done":True,"value":10,"kg":0}]}]}
with open(path,"w") as f: json.dump(state,f,ensure_ascii=False)
PY
adb shell -T "run-as $pkg sh -c 'cat > files/hunter-system-native.json'" < "$report/before.json"
adb install -r "$new_apk"
adb shell dumpsys package "$pkg" | grep 'versionCode=135'
enter_existing
adb exec-out run-as "$pkg" cat files/hunter-system-native.json > "$report/after.json"
python3 - "$report/before.json" "$report/after.json" <<'PY'
import json,sys
before,after=[json.load(open(p)) for p in sys.argv[1:]]
key="profile" if "profile" in before else "p"
assert before[key] and after[key]==before[key], "Profile changed on update"
for date,entry in before["logs"].items():
    assert after["logs"][date]==entry, f"Saved session changed: {date}"
entry=next(e for e in after["logs"].values() if e.get("qaLegacyMarker")=="retain-existing-session")
assert entry["rpe"] == 6 and entry["items"][0]["id"]=="pushup"
assert entry["items"][0]["actual"] == [{"done":True,"value":10,"kg":0}]
print("Existing profile, legacy workout item, and completed set kept after update")
PY

printf 'Baseline APK bytes: %s\n' "$(stat -c %s "$base/app/build/outputs/apk/debug/app-debug.apk")"
printf 'Candidate APK bytes: %s\n' "$(stat -c %s "$new_apk")"
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --print-certs "$new_apk"
