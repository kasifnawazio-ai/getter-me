#!/usr/bin/env bash
# Builds the signed release version, installs it on the connected phone, opens it,
# and checks for a crash after 15 seconds. Existing app data is kept.
# Usage: tools/test-release.sh
set -euo pipefail
cd "$(dirname "$0")/.."
# Optional local toolchain setup; otherwise JAVA_HOME, ANDROID_HOME and adb must be available.
if [ -f "$HOME/Dev/env.sh" ]; then set +u; . "$HOME/Dev/env.sh"; set -u; fi

PKG=com.getter.me
[ -f keystore.properties ] || { echo "keystore.properties is missing, so the release can't be signed."; exit 1; }
adb get-state >/dev/null 2>&1 || { echo "No phone found. Connect one with USB debugging allowed."; exit 1; }

./gradlew testDebugUnitTest assembleRelease

model="$(adb shell getprop ro.product.model | tr -d '\r')"
manufacturer="$(adb shell getprop ro.product.manufacturer | tr -d '\r' | tr '[:upper:]' '[:lower:]')"
abi="$(adb shell getprop ro.product.cpu.abi | tr -d '\r')"
sdk="$(adb shell getprop ro.build.version.sdk | tr -d '\r')"
if [ "$manufacturer" != "infinix" ] || [[ "$model" != *"X670"* ]]; then
    echo "This smoke test is restricted to the Infinix X670. Detected: $manufacturer $model"; exit 1
fi
if [ "$abi" != "arm64-v8a" ] || [ "$sdk" -lt 33 ]; then
    echo "Expected arm64-v8a and Android 13/API 33+. Detected ABI=$abi SDK=$sdk"; exit 1
fi
apk="app/build/outputs/apk/release/app-arm64-v8a-release.apk"
[ -f "$apk" ] || { echo "X670 arm64 release APK was not produced."; exit 1; }
echo "Installing $apk"
adb install -r "$apk"

adb shell am force-stop "$PKG"
since="$(adb shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r')"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
echo "Opened $PKG. Waiting 15 seconds..."
sleep 15

crash="$(adb logcat -b crash -d -t "$since" | grep -v '^-----' || true)"
if grep -q "$PKG" <<<"$crash"; then
    echo "CRASHED:"; tail -60 <<<"$crash"; exit 1
fi
pid="$(adb shell pidof "$PKG" | tr -d '\r' || true)"
[ -n "$pid" ] || { echo "The app is no longer running, and no crash was logged."; exit 1; }
adb shell dumpsys package "$PKG" | grep -m2 -E 'versionCode|versionName'
echo "OK: running with no crash."
