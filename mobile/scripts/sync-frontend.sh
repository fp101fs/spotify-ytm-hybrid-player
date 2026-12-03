#!/usr/bin/env bash
# Copies the static front-end from the repo root into mobile/www/nodejs/public, which the
# on-device Node server serves on 127.0.0.1:8787 (same origin as /api/yt).
# Run before `npx cap sync android`. Audio in songs/ is not copied (the repo ships none;
# local-file storage on the phone is step 4).
set -euo pipefail
MOBILE="$(cd "$(dirname "$0")/.." && pwd)"
ROOT="$(cd "$MOBILE/.." && pwd)"
DEST="$MOBILE/www/nodejs/public"

rm -rf "$DEST"
mkdir -p "$DEST"

# Root-level front-end files (HTML, CSS, JS modules, catalog and allowlist JSON, icon).
for f in "$ROOT"/*.html "$ROOT"/*.css "$ROOT"/*.js "$ROOT"/*.json "$ROOT"/favicon.ico; do
    [ -f "$f" ] || continue
    case "$(basename "$f")" in
        package.json|package-lock.json|vercel.json) continue ;;
    esac
    cp "$f" "$DEST/"
done

for d in vendor Images; do
    [ -d "$ROOT/$d" ] && cp -R "$ROOT/$d" "$DEST/$d"
done

echo "synced front-end into $DEST"
