#!/usr/bin/env bash
set -euo pipefail

# Give each suite independent synthetic state on the disposable CI emulator.
# Test offline so the background media feed cannot rewrite the storage snapshot.
report=app/build/qa
pkg=com.huntersystem.app
runner="$pkg.test/androidx.test.runner.AndroidJUnitRunner"
mkdir -p "$report"
trap 'adb logcat -d -s HunterStartup HunterProfile HunterBodyMap AndroidRuntime "*:S" > "$report/startup-logcat.txt" || true' EXIT

if [[ "${HUNTER_PROFILE_ALREADY_BUILT:-0}" != "1" ]]; then
  bash gradlew --no-daemon --max-workers=2 :app:assembleDebug :app:assembleDebugAndroidTest
fi
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell settings put secure show_ime_with_hard_keyboard 1
adb shell cmd connectivity airplane-mode enable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1

run_suite() {
  local suite="$1" count="$2"
  test "$(adb shell pm clear "$pkg" | tr -d '\r')" = Success || return 1
  adb shell am instrument -w -e class "$pkg.$suite" "$runner" | tee "$report/$suite.txt" || return 1
  grep -Eq "^OK \\(${count} tests?\\)" "$report/$suite.txt"
}

result=0
run_suite ProfileOnDeviceTest 1 || result=1
for name in 1-claro 1-teclado 1-teclado-letras 1-teclado-decimal 2-claro 3-claro 4-claro 1-oscuro 2-oscuro 2-filtros-pausados 2-filtros-activos 2-filtros-error 2-restricciones-oscuro 2-mapa-corporal-oscuro 2-mapa-ficha-oscuro 2-mapa-error 3-oscuro 4-oscuro 4-activacion-error reapertura-error; do
  capture="profile-$name.png"
  if ! adb exec-out run-as "$pkg" cat "files/$capture" > "$report/$capture"; then
    rm -f "$report/$capture"
  fi
done
adb exec-out run-as "$pkg" cat files/profile-activacion-error.xml > "$report/profile-activacion-error.xml" 2>/dev/null || rm -f "$report/profile-activacion-error.xml"
adb exec-out run-as "$pkg" cat files/profile-filtros-error.xml > "$report/profile-filtros-error.xml" 2>/dev/null || rm -f "$report/profile-filtros-error.xml"
adb exec-out run-as "$pkg" cat files/profile-reapertura.xml > "$report/profile-reapertura.xml" 2>/dev/null || rm -f "$report/profile-reapertura.xml"
run_suite ProfileRoutinePickerOnDeviceTest 1 || result=1
run_suite ProfileFiltersOnDeviceTest 2 || result=1
run_suite LoadRecommendationOnDeviceTest 3 || result=1
exit "$result"
