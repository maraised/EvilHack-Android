#!/bin/sh
# Build the EvilHack Android port.
# Produces sys/android/app/build/outputs/apk/debug/app-debug.apk
#
# Needs: make, gcc, flex, bison, m4, JDK 17, Android SDK (platform 34,
# build-tools), Android NDK 26.1.x, and network access for Gradle.
# Set JAVA_HOME, ANDROID_HOME and ANDROID_NDK_HOME first.
set -e

ROOT=$(cd "$(dirname "$0")" && pwd)
cd "$ROOT"

: "${JAVA_HOME:?set JAVA_HOME to a JDK 17}"
: "${ANDROID_HOME:?set ANDROID_HOME to your Android SDK}"

if [ -z "$ANDROID_NDK_HOME" ] && [ -d "$ANDROID_HOME/ndk" ]; then
  # Use the newest installed NDK.
  ANDROID_NDK_HOME=$(ls -d "$ANDROID_HOME"/ndk/* 2>/dev/null | sort -V | tail -n 1)
  export ANDROID_NDK_HOME
fi
if [ ! -d "$ANDROID_NDK_HOME/toolchains" ]; then
  echo "Set ANDROID_NDK_HOME to your Android NDK folder." >&2
  exit 1
fi

if command -v gradle >/dev/null 2>&1; then
  GRADLE=gradle
else
  GRADLE="$ROOT/sys/android/gradlew"
fi

# 1. Game library (libnethack.so) and game data files.
sh sys/android/setup.sh
make install

# 2. APK.
cd sys/android
"$GRADLE" --no-daemon assembleDebug
echo "APK: sys/android/app/build/outputs/apk/debug/app-debug.apk"
