#!/bin/sh
# butuh: ANDROID_JAR, KEYSTORE, KEYSTORE_PASSWORD, VERSION_CODE, REPO, VERSION_NAME (opsional)
set -e
rm -rf out; mkdir -p out/cls out/assets
cp assets/* out/assets/
echo "$REPO" > out/assets/repo.txt
sed -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$VERSION_CODE\"/" \
    -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"${VERSION_NAME:-1.0}\"/" \
    AndroidManifest.xml > out/AndroidManifest.xml
javac -nowarn -source 8 -target 8 -classpath "$ANDROID_JAR" -d out/cls src/org/nux/node/*.java
if command -v d8 >/dev/null; then d8 --min-api 24 --lib "$ANDROID_JAR" --output out $(find out/cls -name '*.class')
else dalvik-exchange --dex --output=out/classes.dex out/cls; fi
aapt package -f -M out/AndroidManifest.xml -S res -A out/assets -I "$ANDROID_JAR" -F out/u.apk
cp -r lib out/lib
(cd out && zip -qr u.apk classes.dex lib)
zipalign -f -p 4 out/u.apk out/a.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASSWORD --out out/NusacoinNode-arm64.apk out/a.apk
apksigner verify out/NusacoinNode-arm64.apk
