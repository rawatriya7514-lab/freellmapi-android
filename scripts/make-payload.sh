#!/data/data/com.termux/files/usr/bin/bash
# Assemble assets/payload.zip: the built server, the built dashboard and the
# server's production node_modules, pruned to what Node actually needs.
#
# Expects a built FreeLLMAPI checkout (client/dist and server/dist).
set -euo pipefail
cd "$(dirname "$0")/.."

SRC="${FREELLMAPI_SRC:-$HOME/freellmapi}"
PAYLOAD="$PWD/payload"

[ -f "$SRC/server/dist/index.js" ] || { echo "missing $SRC/server/dist — build the server first"; exit 1; }
[ -f "$SRC/client/dist/index.html" ] || { echo "missing $SRC/client/dist — build the client first"; exit 1; }

rm -rf "$PAYLOAD"
mkdir -p "$PAYLOAD/server" "$PAYLOAD/client" assets

cp -r "$SRC/server/dist" "$PAYLOAD/server/"
cp "$SRC/server/package.json" "$PAYLOAD/server/"
cp -r "$SRC/client/dist" "$PAYLOAD/client/"

# Production tree only: the server runs on Android with node:sqlite, so the
# native better-sqlite3 optional dep is deliberately left out.
(
  cd "$SRC"
  npm ls -w server --omit=dev --all --parseable 2>/dev/null \
    | grep node_modules \
    | sed "s#^$SRC/##" \
    | grep -v '^node_modules/@freellmapi/' \
    | grep -v '^node_modules/better-sqlite3$' \
    > "$PAYLOAD/.npm-files"
  tar -cf - -T "$PAYLOAD/.npm-files" | tar -xf - -C "$PAYLOAD"
)
rm -f "$PAYLOAD/.npm-files"

# Docs, type declarations, source maps and test fixtures are dead weight on a
# phone — but ONLY inside node_modules. server/dist/docs is real runtime code
# (the /docs route imports dist/docs/openapi.js), so never touch the build.
NM="$PAYLOAD/node_modules"
find "$NM" -type f \( -name "*.md" -o -name "*.d.ts" -o -name "*.map" \
  -o -name "*.markdown" -o -name "LICENSE*" -o -name "*.txt" \) -delete 2>/dev/null || true
find "$NM" -type d \( -name test -o -name tests -o -name __tests__ \
  -o -name docs -o -name example -o -name examples \) -prune -exec rm -rf {} + 2>/dev/null || true

find "$PAYLOAD/server/dist" -type f \( -name "*.d.ts" -o -name "*.map" \) -delete 2>/dev/null || true

( cd "$PAYLOAD" && zip -qr "$OLDPWD/assets/payload.zip" . )

echo "files: $(find "$PAYLOAD" -type f | wc -l)"
ls -lh assets/payload.zip
