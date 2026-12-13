#!/usr/bin/env bash
# 纯命令行手工打包（不依赖 Gradle / Android Studio）
# 依赖：JDK 17、Android SDK（platform 33 + build-tools 33.0.2）
#
# 用法：
#   ANDROID_SDK=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 ./scripts/build_apk.sh
#
# 可选环境变量：
#   BUILD_TOOLS_VERSION  默认 33.0.2
#   OUT_DIR              默认 <工程>/build/apk
#   VER_NAME / VER_CODE  默认 1.0 / 1
#   KEYSTORE / KS_ALIAS / KS_PASS / KEY_PASS  缺省则输出未签名包
set -euo pipefail

PROJ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SDK="${ANDROID_SDK:?请设置 ANDROID_SDK 指向你的 Android SDK}"
BT="$SDK/build-tools/${BUILD_TOOLS_VERSION:-33.0.2}"
PLATFORM="$SDK/platforms/android-33/android.jar"
: "${JAVA_HOME:?请设置 JAVA_HOME 指向 JDK 17}"
export PATH="$JAVA_HOME/bin:$PATH"

OUT="${OUT_DIR:-$PROJ/build/apk}"
VER_NAME="${VER_NAME:-1.0}"
VER_CODE="${VER_CODE:-1}"
PKG=com.crazydeer.browser

rm -rf "$OUT"; mkdir -p "$OUT/res" "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "== 1. aapt2 compile =="
"$BT/aapt2" compile --dir "$PROJ/app/src/main/res" -o "$OUT/res.zip"

echo "== 2. aapt2 link =="
# 手工打包时 aapt2 需要 manifest 自带 package 属性，这里临时补上（不改原文件）
sed "s#<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">#<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"$PKG\">#" \
  "$PROJ/app/src/main/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"

"$BT/aapt2" link -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$OUT/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 21 --target-sdk-version 33 \
  --version-code "$VER_CODE" --version-name "$VER_NAME" \
  --auto-add-overlay \
  "$OUT/res.zip"

echo "== 3. javac =="
find "$OUT/gen" "$PROJ/app/src/main/java" -name "*.java" > "$OUT/sources.txt"
javac -source 1.8 -target 1.8 -nowarn -Xlint:-options \
  -classpath "$PLATFORM" \
  -d "$OUT/classes" @"$OUT/sources.txt"

echo "== 4. d8 =="
find "$OUT/classes" -name "*.class" > "$OUT/classes.txt"
"$BT/d8" --release --min-api 21 \
  --lib "$PLATFORM" \
  --output "$OUT/dex" $(cat "$OUT/classes.txt")

echo "== 5. package =="
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q -j "$OUT/unsigned.apk" classes.dex)

echo "== 6. align =="
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [[ -n "${KEYSTORE:-}" && -f "$KEYSTORE" ]]; then
  echo "== 7. sign =="
  : "${KS_ALIAS:?签名需设置 KS_ALIAS}"
  : "${KS_PASS:?签名需设置 KS_PASS}"
  : "${KEY_PASS:=$KS_PASS}"
  "$BT/apksigner" sign --ks "$KEYSTORE" \
    --ks-key-alias "$KS_ALIAS" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KEY_PASS" \
    --out "$OUT/CrazyDeerBrowser-v$VER_NAME.apk" "$OUT/aligned.apk"
  echo "== 8. verify =="
  "$BT/apksigner" verify --print-certs "$OUT/CrazyDeerBrowser-v$VER_NAME.apk"
else
  echo "== 7. 未配置 KEYSTORE，输出未签名包 =="
  cp "$OUT/aligned.apk" "$OUT/CrazyDeerBrowser-v$VER_NAME-unsigned.apk"
fi

ls -lh "$OUT"/*.apk
echo BUILD_OK
