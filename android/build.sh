#!/bin/bash
# Gera o mack-beach.apk sem Gradle. Uso: ANDROID_HOME=... KEYSTORE=... KS_PASS=... ./build.sh
set -e
SDK=${ANDROID_HOME:?defina ANDROID_HOME}; BT=$SDK/build-tools/35.0.0; JAR=$SDK/platforms/android-34/android.jar
cd "$(dirname "$0")"; rm -rf build; mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -I $JAR --manifest AndroidManifest.xml -o build/base.apk build/res.zip --auto-add-overlay
javac -nowarn -source 8 -target 8 -cp $JAR -d build/classes $(find src -name '*.java') 2>&1 | grep -v "bootstrap\|^1 warning\|source value\|target value\|suppress" || true
$BT/d8 --min-api 24 --lib $JAR --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../base.apk classes.dex)
$BT/zipalign -f 4 build/base.apk build/aligned.apk
$BT/apksigner sign --ks "${KEYSTORE:?defina KEYSTORE}" --ks-pass env:KS_PASS --out build/mack-beach.apk build/aligned.apk
$BT/apksigner verify build/mack-beach.apk && echo "OK: build/mack-beach.apk"
