#!/data/data/com.termux/files/usr/bin/bash
# Build the Android Node runtime that ships in lib/arm64-v8a.
#
# Android 10+ refuses to exec binaries from writable app data, but it does
# allow exec from the app's native library directory. So the runtime is
# repackaged as lib*.so files (the only names the installer extracts) and every
# SONAME/NEEDED entry is rewritten to match — hence patchelf.
set -euo pipefail
cd "$(dirname "$0")/.."

PREFIX="${PREFIX:-/data/data/com.termux/files/usr}"
OUT=native/lib/arm64-v8a
command -v patchelf >/dev/null || { echo "pkg install patchelf"; exit 1; }
[ -f "$PREFIX/bin/node" ] || { echo "install Termux nodejs-lts first"; exit 1; }

rm -rf native
mkdir -p "$OUT"

cp -L "$PREFIX/bin/node" "$OUT/libnode.so"

copy() { cp -L "$PREFIX/lib/$1" "$OUT/$2"; }
copy libz.so.1        libz.so
copy libcares.so      libcares.so
copy libsqlite3.so    libsqlite3.so
copy libcrypto.so.3   libcrypto.so
copy libssl.so.3      libssl.so
copy libicui18n.so.79 libicui18n.so
copy libicuuc.so.79   libicuuc.so
copy libicudata.so.79 libicudata.so
copy libc++_shared.so libc++_shared.so

chmod 755 "$OUT/libnode.so"
chmod 644 "$OUT"/*.so

patchelf --replace-needed libz.so.1        libz.so        "$OUT/libsqlite3.so"
patchelf --replace-needed libcrypto.so.3   libcrypto.so   "$OUT/libssl.so"
patchelf --replace-needed libicuuc.so.79   libicuuc.so    "$OUT/libicui18n.so"
patchelf --replace-needed libicudata.so.79 libicudata.so  "$OUT/libicuuc.so"
patchelf --replace-needed libz.so.1        libz.so        "$OUT/libnode.so"
patchelf --replace-needed libcrypto.so.3   libcrypto.so   "$OUT/libnode.so"
patchelf --replace-needed libssl.so.3      libssl.so      "$OUT/libnode.so"
patchelf --replace-needed libicui18n.so.79 libicui18n.so  "$OUT/libnode.so"
patchelf --replace-needed libicuuc.so.79   libicuuc.so    "$OUT/libnode.so"
patchelf --remove-rpath "$OUT/libnode.so"

for f in libz.so libcrypto.so libssl.so libicui18n.so libicuuc.so libicudata.so; do
  patchelf --set-soname "$f" "$OUT/$f"
done
for f in "$OUT"/*.so; do
  patchelf --set-rpath '$ORIGIN' "$f"
done

LD_LIBRARY_PATH="$OUT" "$OUT/libnode.so" -e \
  'console.log("runtime ok:", process.version, process.platform, process.arch)'
du -sh "$OUT"
