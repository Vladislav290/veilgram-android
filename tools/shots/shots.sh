#!/bin/bash
# Starts the release build in an emulator, then takes pictures of its screens.
# Usage: shots.sh <x86_64 apk> <out folder>. Needs KVM and the Android SDK.
set -euo pipefail
apk=$(realpath "$1"); mkdir -p "$2"; out=$(realpath "$2")
here=$(cd "$(dirname "$0")" && pwd); work=$(mktemp -d); app=io.github.veilgram
sdk=$ANDROID_HOME; adb=$sdk/platform-tools/adb
tools=$(ls -d "$sdk"/build-tools/3[4-9]* | sort -V | tail -1)
jar=$(ls "$sdk"/platforms/android-3[4-9]/android.jar | sort -V | tail -1)

# The key is made here and thrown away: the pictures need an app and a helper with the same signature.
keytool -genkeypair -keystore "$work/key" -storepass shots123 -keypass shots123 -alias k -dname CN=shots -keyalg RSA -validity 2 2>/dev/null
mkdir "$work/classes" "$work/dex"
javac -nowarn --release 11 -cp "$jar" -d "$work/classes" "$here/Shots.java"
find "$work/classes" -name '*.class' -print0 | xargs -0 "$tools/d8" --min-api 29 --lib "$jar" --output "$work/dex"
"$tools/aapt2" link -I "$jar" --manifest "$here/AndroidManifest.xml" -o "$work/helper.apk"
(cd "$work/dex" && zip -q "$work/helper.apk" classes.dex)
cp "$apk" "$work/app.apk"
for f in app helper; do
  "$tools/zipalign" -f -P 16 4 "$work/$f.apk" "$work/$f-a.apk"
  "$tools/apksigner" sign --ks "$work/key" --ks-pass pass:shots123 "$work/$f-a.apk"
done

"$adb" wait-for-device
for _ in $(seq 90); do [ "$("$adb" shell getprop sys.boot_completed | tr -d '\r')" = 1 ] && break; sleep 3; done
"$adb" root || true; sleep 3; "$adb" wait-for-device
"$adb" shell settings put global hidden_api_policy 1
"$adb" shell settings put global sysui_demo_allowed 1
"$adb" shell settings put secure immersive_mode_confirmations confirmed

# First the APK exactly as people get it: it has to start and stay alive.
"$adb" install -g "$apk"
"$adb" logcat -c
"$adb" shell am start -W -n $app/org.telegram.ui.LaunchActivity
sleep 20
"$adb" exec-out screencap -p > "$out/start.png"
if ! "$adb" shell pidof $app > /dev/null; then
  "$adb" logcat -d -b crash | tail -60; echo "::error::Veilgram does not start"; exit 1
fi
echo "Veilgram starts"
"$adb" uninstall $app

"$adb" install -g "$work/app-a.apk"; "$adb" install "$work/helper-a.apk"
demo() { "$adb" shell am broadcast -a com.android.systemui.demo -e command "$@" > /dev/null; }
demo enter; demo clock -e hhmm 1200; demo battery -e level 100 -e plugged false
demo network -e wifi show -e level 4 -e mobile hide; demo notifications -e visible false
"$adb" logcat -c
timeout 600 "$adb" shell am instrument -w io.github.veilgram.shots/.Shots | tee "$work/log" || true
"$adb" logcat -d -s VeilShots | tail -50
"$adb" logcat -d -b crash > "$out/crash.txt" || true; head -45 "$out/crash.txt"
"$adb" pull "/sdcard/Android/data/$app/files/shots/." "$out" || true
ls -la "$out"
grep -q 'pictures=' "$work/log" || echo "::warning::the pictures are not complete"