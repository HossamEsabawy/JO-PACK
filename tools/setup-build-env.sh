#!/usr/bin/env bash
# Sets up the Android build toolchain in /tmp (fast local disk) and builds JO PACK.
# Usage: bash tools/setup-build-env.sh [assembleRelease|assembleDebug]
set -euo pipefail
TASK="${1:-assembleRelease}"
SDK=/tmp/sdk
GRADLE=/tmp/gradle-7.6.4
KEYSTORE="${JOPACK_KEYSTORE:-/workspace/jo-pack-keys/release.jks}"

if [ ! -x "$SDK/build-tools/33.0.2/aapt2" ]; then
  mkdir -p /tmp/dl /tmp/ex/plat /tmp/ex/bt "$SDK/platforms" "$SDK/build-tools" "$SDK/licenses"
  cd /tmp/dl
  curl -sSL -o platform-33.zip https://dl.google.com/android/repository/platform-33_r02.zip
  curl -sSL -o build-tools-33.zip https://dl.google.com/android/repository/build-tools_r33.0.2-linux.zip
  unzip -q -o platform-33.zip -d /tmp/ex/plat
  unzip -q -o build-tools-33.zip -d /tmp/ex/bt
  mv /tmp/ex/plat/android-13 "$SDK/platforms/android-33"
  mv /tmp/ex/bt/android-13 "$SDK/build-tools/33.0.2"
  printf '8933bad161af4178b1185d1a37fbf41ea5269c55\nd56f5187479451eabf01fb78af6dfcb131a6481e\n24333f8a63b6825ea9c5514f83c2829b004d1fee\n' > "$SDK/licenses/android-sdk-license"
fi

if [ ! -x "$GRADLE/bin/gradle" ]; then
  curl -sSL -o /tmp/dl/gradle.zip https://services.gradle.org/distributions/gradle-7.6.4-bin.zip
  unzip -q -o /tmp/dl/gradle.zip -d /tmp
fi

cd "$(dirname "$0")/.."
echo "sdk.dir=$SDK" > local.properties
export ANDROID_HOME="$SDK" ANDROID_SDK_ROOT="$SDK" GRADLE_USER_HOME=/tmp/gradle-home
"$GRADLE/bin/gradle" "$TASK" --no-daemon --console=plain \
  -PjopackStore="$KEYSTORE" -PjopackStorePass=jopack2026 \
  -PjopackKeyAlias=jopack -PjopackKeyPass=jopack2026

cp app/build/outputs/apk/release/app-release.apk /downloads/JO-PACK-release.apk 2>/dev/null || true
cp app/build/outputs/apk/debug/app-debug.apk /downloads/JO-PACK-debug.apk 2>/dev/null || true
ls -la /downloads/JO-PACK-*.apk 2>/dev/null || true
