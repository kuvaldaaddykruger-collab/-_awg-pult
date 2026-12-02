#!/usr/bin/env bash
set -euo pipefail

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
PLATFORM_DIR=$(find "$SDK/platforms" -maxdepth 1 -type d -regex '.*/android-[0-9]+' 2>/dev/null | sort -V | tail -n 1 || true)
BUILD_TOOLS=$(find "$SDK/build-tools" -maxdepth 1 -type d -regex '.*/[0-9]+\.[0-9]+\.[0-9]+' 2>/dev/null | sort -V | tail -n 1 || true)

if [ -z "$PLATFORM_DIR" ] || [ -z "$BUILD_TOOLS" ]; then
  SDKMANAGER=$(find "$SDK/cmdline-tools" -name sdkmanager 2>/dev/null | head -n 1)
  yes | "$SDKMANAGER" --licenses >/dev/null 2>&1 || true
  "$SDKMANAGER" "platforms;android-34" "build-tools;34.0.0"
  PLATFORM_DIR="$SDK/platforms/android-34"
  BUILD_TOOLS="$SDK/build-tools/34.0.0"
fi

ANDROID_JAR="$PLATFORM_DIR/android.jar"
echo "Using ANDROID_JAR: $ANDROID_JAR"
echo "Using BUILD_TOOLS: $BUILD_TOOLS"

rm -rf build AWG_Pult.apk
mkdir -p build/gen build/classes build/dex

# 1. Compile resources with aapt2
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o build/res.zip

# 2. Link resources & AndroidManifest.xml and generate R.java
"$BUILD_TOOLS/aapt2" link \
  -o build/unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --java build/gen \
  build/res.zip

# 3. Compile Java sources (Java 11 bytecode for d8)
find app/src/main/java build/gen -name "*.java" > build/sources.txt
javac --release 11 -encoding UTF-8 -cp "$ANDROID_JAR" -d build/classes @build/sources.txt

# 4. Package classes into JAR and convert to DEX via d8
jar cf build/classes.jar -C build/classes .
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output build/dex build/classes.jar

# 5. Add classes.dex into APK without recompressing resources.arsc
zip -uj build/unsigned.apk build/dex/classes.dex

# 6. Align APK on 4-byte boundaries (required for Android 11+ / S25)
"$BUILD_TOOLS/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk

# 7. Generate signing key and sign with v1 + v2 + v3 schemes
keytool -genkeypair -v \
  -keystore build/release.keystore \
  -alias awgpult \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass awgpult123 -keypass awgpult123 \
  -dname "CN=AWGPult,O=HomeNet,C=RU"

"$BUILD_TOOLS/apksigner" sign \
  --ks build/release.keystore \
  --ks-pass pass:awgpult123 \
  --key-pass pass:awgpult123 \
  --v1-signing-enabled true \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --out AWG_Pult.apk \
  build/aligned.apk

"$BUILD_TOOLS/apksigner" verify --verbose AWG_Pult.apk
ls -lh AWG_Pult.apk
echo "SUCCESS: AWG_Pult.apk built successfully!"
