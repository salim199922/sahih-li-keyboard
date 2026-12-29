#!/usr/bin/env bash
# بناء APK «صحّح لي» بلا Gradle: aapt2 + javac + d8 + zipalign + apksigner
# يحتاج: JDK 17 و Android SDK (platforms;android-34 و build-tools;34.0.0)
set -euo pipefail
export LANG=C.UTF-8 LC_ALL=C.UTF-8
cd "$(dirname "$0")"
: "${JAVA_HOME:?عيّن JAVA_HOME على JDK 17}"
: "${ANDROID_HOME:?عيّن ANDROID_HOME على مجلد SDK}"
BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
AJAR=$(ls "$ANDROID_HOME"/platforms/*/android.jar | sort -V | tail -1)
OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/gen"
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$AJAR" --manifest AndroidManifest.xml \
  --java "$OUT/gen" --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0 "$OUT/res.zip"
find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath "$AJAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$OUT" $(find "$OUT/classes" -name '*.class')
cd "$OUT" && zip -q unsigned.apk classes.dex && cd ..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f sahihli.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore sahihli.keystore -alias sahihli \
    -keyalg RSA -keysize 2048 -validity 10000 -storepass sahihli -keypass sahihli \
    -dname "CN=Sahih Li, O=Free for everyone, C=OM" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks sahihli.keystore --ks-pass pass:sahihli \
  --out sahih-li-keyboard.apk "$OUT/aligned.apk"
"$BT/apksigner" verify sahih-li-keyboard.apk
echo "✅ APK جاهز: android/sahih-li-keyboard.apk"
