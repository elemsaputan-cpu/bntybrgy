#!/bin/sh
# Builds BantayBarangay.apk. Run by GitHub Actions (see .github/workflows/build.yml).
set -e
ANDROID_JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
python3 -c "import numpy" 2>/dev/null || sudo apt-get install -y python3-numpy
rm -rf out && mkdir -p out/classes out/res/drawable out/res/raw
cp res/drawable/icon.png out/res/drawable/
python3 tools/sounds.py src/com/bantay/barangay/Game.java out/res/raw
javac -nowarn --release 8 -classpath "$ANDROID_JAR" -d out/classes src/com/bantay/barangay/*.java
dalvik-exchange --dex --min-sdk-version=24 --output=out/classes.dex out/classes
if [ -d assets ]; then
  aapt package -f -0 arsc -M AndroidManifest.xml -S out/res -A assets -I "$ANDROID_JAR" -F out/unaligned.apk
else
  aapt package -f -0 arsc -M AndroidManifest.xml -S out/res -I "$ANDROID_JAR" -F out/unaligned.apk
fi
(cd out && aapt add unaligned.apk classes.dex >/dev/null)
zipalign -f -p 4 out/unaligned.apk out/aligned.apk
apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out BantayBarangay.apk out/aligned.apk
apksigner verify BantayBarangay.apk
echo "Done: BantayBarangay.apk"
