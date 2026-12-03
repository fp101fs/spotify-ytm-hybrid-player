#!/usr/bin/env bash
# Copies the shared YouTube backend from the repo root into the nodejs-mobile project,
# keeping the same relative layout (api/_lib -> ../../youtube.js, yt-allowlist.json).
# Run before `npx cap sync android`.
set -euo pipefail
MOBILE="$(cd "$(dirname "$0")/.." && pwd)"
ROOT="$(cd "$MOBILE/.." && pwd)"
DEST="$MOBILE/www/nodejs"

rm -rf "$DEST/api" "$DEST/youtube.js" "$DEST/yt-allowlist.json"
mkdir -p "$DEST/api"
cp -R "$ROOT/api/_lib" "$DEST/api/_lib"
cp "$ROOT/youtube.js" "$DEST/youtube.js"
cp "$ROOT/yt-allowlist.json" "$DEST/yt-allowlist.json"

# Dependencies for the on-device runtime (same pin as the repo root).
cat > "$DEST/package.json" <<JSON
{
  "name": "spotify-ytm-nodejs-backend",
  "version": "0.0.1",
  "private": true,
  "main": "index.js",
  "dependencies": { "@distube/ytdl-core": "$(node -p "require('$ROOT/package.json').dependencies['@distube/ytdl-core']")" }
}
JSON
(cd "$DEST" && npm install --omit=dev --no-audit --no-fund >/dev/null)
echo "synced backend into $DEST"
