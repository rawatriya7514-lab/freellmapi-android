#!/data/data/com.termux/files/usr/bin/bash
# Build FreeLLMAPI Android APK without Gradle (aapt2 + javac + d8 + apksigner).
set -euo pipefail

cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$HOME/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-35/android.jar"
MIN_SDK=24
TARGET_SDK=34
VERSION_CODE="${VERSION_CODE:-4}"
VERSION_NAME="${VERSION_NAME:-2.1.0}"

KS_DIR="$HOME/.freellmapi-keystore"
KS="$KS_DIR/release.jks"
KS_PASS="${KS_PASS:-freellmapi}"

OUT=build
APK_NAME="FreeLLMAPI-${VERSION_NAME}.apk"
DEPS=third_party/admob

command -v rsvg-convert >/dev/null || { echo "rsvg-convert missing"; exit 1; }
[ -f "$PLATFORM" ] || { echo "android.jar missing: $PLATFORM"; exit 1; }

echo "==> 1/8 icons"
python3 scripts/make_icons.py "$(command -v rsvg-convert)"

echo "==> 2/8 clean"
rm -rf "$OUT"
mkdir -p "$OUT/compiled" "$OUT/classes" "$OUT/gen" "$OUT/dex" "$OUT/dep-res"

echo "==> 3/8 ads dependencies"
if [ ! -f "$DEPS/unpacked/play-services-ads-lite-23.6.0/classes.jar" ]; then
  scripts/fetch-admob.sh
fi

echo "==> 4/8 resources"
[ -f assets/payload.zip ] || { echo "assets/payload.zip missing (server payload)"; exit 1; }
"$BT/aapt2" compile --dir res -o "$OUT/compiled/res.zip"
for d in "$DEPS"/unpacked/*/res; do
  [ -d "$d" ] || continue
  name=$(basename "$(dirname "$d")")
  "$BT/aapt2" compile --dir "$d" -o "$OUT/dep-res/$name.zip"
done

DEP_RES=()
for z in "$OUT"/dep-res/*.zip; do DEP_RES+=(-R "$z"); done

"$BT/aapt2" link \
  -o "$OUT/app-unsigned.apk" \
  -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  -R "$OUT/compiled/res.zip" \
  "${DEP_RES[@]}" \
  --java "$OUT/gen" \
  --extra-packages com.google.android.gms.ads:androidx.core:com.google.android.gms.common:androidx.startup:androidx.work \
  -A assets \
  --auto-add-overlay \
  --min-sdk-version "$MIN_SDK" \
  --target-sdk-version "$TARGET_SDK" \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME"

echo "==> 5/8 compile java"
DEP_JARS=$(find "$DEPS/unpacked" "$DEPS/jar" -name '*.jar' \
  ! -name 'lint.jar' ! -name 'inspector.jar' | sort)
CP="$PLATFORM"
for j in $DEP_JARS; do CP="$CP:$j"; done

javac -nowarn --release 8 \
  -classpath "$CP" \
  -d "$OUT/classes" \
  $(find java "$OUT/gen" -name '*.java')

( cd "$OUT/classes" && jar cf ../classes.jar . )

echo "==> 6/8 dex"
# shellcheck disable=SC2086
"$BT/d8" --lib "$PLATFORM" --min-api "$MIN_SDK" --release \
  --output "$OUT/dex" $DEP_JARS "$OUT/classes.jar"

( cd "$OUT" && zip -q -0 -j app-unsigned.apk dex/classes.dex )

echo "==> 7/8 native runtime (node + shared libs)"
[ -f native/lib/arm64-v8a/libnode.so ] || { echo "native/lib/arm64-v8a/libnode.so missing"; exit 1; }
( cd native && zip -q -r "../$OUT/app-unsigned.apk" lib )

echo "==> 8/8 sign"
# aapt2 already stores resources.arsc uncompressed and 4-byte aligned, which is
# the only alignment Android enforces (API 30+). Termux ships a no-op zipalign
# stub, so there is nothing to run here.

if [ ! -f "$KS" ]; then
  echo "    creating release keystore at $KS"
  mkdir -p "$KS_DIR"
  keytool -genkeypair -v -keystore "$KS" -alias freellmapi \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=FreeLLMAPI Android, OU=Personal Build, O=rawatriya, L=NA, S=NA, C=IN" \
    >/dev/null
fi

rm -f "$OUT/$APK_NAME"
"$BT/apksigner" sign \
  --ks "$KS" --ks-key-alias freellmapi \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --min-sdk-version "$MIN_SDK" \
  --out "$OUT/$APK_NAME" "$OUT/app-unsigned.apk"

"$BT/apksigner" verify --print-certs "$OUT/$APK_NAME" | head -5

echo
echo "APK: $(pwd)/$OUT/$APK_NAME"
ls -lh "$OUT/$APK_NAME"
