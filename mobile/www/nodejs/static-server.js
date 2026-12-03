"use strict";
/**
 * Serves the front-end copied into nodejs/public/ by mobile/scripts/sync-frontend.sh.
 * Same origin as /api/yt, so the app's relative ./api/yt/... calls work unchanged.
 * Node 18-compatible syntax only.
 */
const fs = require("node:fs");
const path = require("node:path");

const MIME = {
    ".html": "text/html; charset=utf-8",
    ".js": "text/javascript; charset=utf-8",
    ".css": "text/css; charset=utf-8",
    ".json": "application/json; charset=utf-8",
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".gif": "image/gif",
    ".svg": "image/svg+xml",
    ".ico": "image/x-icon",
    ".webp": "image/webp",
    ".woff2": "font/woff2",
    ".mp3": "audio/mpeg",
    ".m4a": "audio/mp4",
    ".flac": "audio/flac",
    ".wav": "audio/wav",
    ".ogg": "audio/ogg",
};

function createStaticHandler(rootDir) {
    const root = path.resolve(rootDir);
    return function serveStatic(req, res) {
        let pathname;
        try {
            pathname = decodeURIComponent(new URL(req.url || "/", "http://localhost").pathname);
        } catch (_) {
            res.writeHead(400);
            return res.end("bad request");
        }
        if (pathname.endsWith("/")) pathname += "index.html";
        const file = path.resolve(root, "." + pathname);
        // Refuse anything that escapes the public folder.
        if (file !== root && !file.startsWith(root + path.sep)) {
            res.writeHead(403);
            return res.end("forbidden");
        }
        fs.stat(file, (err, st) => {
            if (err || !st.isFile()) {
                res.writeHead(404, { "Content-Type": "text/plain" });
                return res.end("not found");
            }
            res.writeHead(200, {
                "Content-Type": MIME[path.extname(file).toLowerCase()] || "application/octet-stream",
                "Content-Length": st.size,
                "Cache-Control": "no-store",
            });
            fs.createReadStream(file).pipe(res);
        });
    };
}

module.exports = { createStaticHandler, MIME };
