#!/usr/bin/env bash
# 不用 Gradle 打 APK：aapt2 → javac → d8 → zipalign → apksigner
#
# 用法：
#   ANDROID_HOME=~/Android/Sdk ./build.sh
#   KEYSTORE=~/my.jks KS_PASS=xxx KEY_PASS=xxx KS_ALIAS=my ./build.sh
#
# 需要：Android SDK build-tools（34 及以上）+ platform android-34 + JDK 8 及以上

set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
BT="${BUILD_TOOLS:-$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)}"
PLAT="${PLATFORM:-$SDK/platforms/android-34/android.jar}"
HTML="${APP_HTML:-../web/index.html}"
OUT="${OUT:-build}"
APK="${APK_OUT:-../dist/shuatiqi-dev.apk}"

[[ -x "$BT/aapt2" ]] || { echo "找不到 aapt2：先装 Android SDK build-tools（$SDK）"; exit 1; }
[[ -f "$PLAT" ]] || { echo "找不到 android.jar：先装 platform android-34"; exit 1; }
[[ -f "$HTML" ]] || { echo "找不到网页源文件 $HTML"; exit 1; }

VCODE=$(grep -o 'android:versionCode="[0-9]*"' AndroidManifest.xml | grep -o '[0-9]*')
VNAME=$(grep -o 'android:versionName="[^"]*"' AndroidManifest.xml | sed 's/.*="//; s/"//')

echo "==> 打包 $HTML  →  $APK  (versionCode $VCODE / $VNAME)"
rm -rf "$OUT"
mkdir -p "$OUT"/{flat,gen,classes,dex,assets}
cp "$HTML" "$OUT/assets/index.html"

echo "==> aapt2 compile"
"$BT/aapt2" compile --dir res -o "$OUT/flat/"

echo "==> aapt2 link"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$PLAT" \
  --manifest AndroidManifest.xml \
  -A "$OUT/assets" \
  --java "$OUT/gen" \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VCODE" --version-name "$VNAME" \
  "$OUT"/flat/*.flat

echo "==> javac"
javac --release 8 -nowarn -cp "$PLAT" -d "$OUT/classes" \
  $(find java "$OUT/gen" -name "*.java")

echo "==> d8"
"$BT/d8" --lib "$PLAT" --min-api 24 --output "$OUT/dex" \
  $(find "$OUT/classes" -name "*.class")

echo "==> 装 dex 进 apk"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
cp "$OUT/dex/classes.dex" "$OUT/classes.dex"          # 必须在包根目录，不能是 dex/classes.dex
( cd "$OUT" && zip -q unsigned.apk classes.dex )

echo "==> zipalign"
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [[ -n "${KEYSTORE:-}" ]]; then
  echo "==> 签名"
  "$BT/apksigner" sign \
    --ks "$KEYSTORE" --ks-pass "pass:${KS_PASS:?}" --key-pass "pass:${KEY_PASS:-$KS_PASS}" \
    --ks-key-alias "${KS_ALIAS:?}" --out "$APK" "$OUT/aligned.apk"
  "$BT/apksigner" verify --print-certs "$APK" | head -3
else
  echo "==> 未提供 KEYSTORE，输出未签名包"
  cp "$OUT/aligned.apk" "$APK"
fi

echo "==> 结果"
ls -lh "$APK"
"$BT/aapt2" dump badging "$APK" | head -3
