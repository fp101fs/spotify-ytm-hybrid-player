"use strict";
/**
 * Step 1 spike entry point for nodejs-mobile (run by capacitor-nodejs on Android).
 *
 * Starts the same YouTube handler the Vercel function and dev server use, on 127.0.0.1,
 * then runs the same checks as tests/live/yt-smoke.live.js against itself and logs a
 * "[spike] RESULT ..." line so the outcome is readable in logcat (tag: CapacitorNodeJS).
 *
 * Only Node 18-compatible syntax: nodejs-mobile's runtime is Node 18.20.x.
 */
const http = require("node:http");
const path = require("node:path");

const PORT = Number(process.env.SPIKE_PORT) || 8787;
const { createYtHandler } = require("./api/_lib/yt-server.js");
const { createYtdlAdapter } = require("./api/_lib/ytdl-adapter.js");
const { createStaticHandler } = require("./static-server.js");
const allowlist = require("./yt-allowlist.json");

const report = { node: process.version, platform: process.platform, checks: {} };
const log = (msg) => console.log(`[spike] ${msg}`);

// Child-process support is probed once: downloads need ffmpeg, which Android does not ship.
function probeChildProcess() {
    return new Promise((resolve) => {
        try {
            const { spawn } = require("node:child_process");
            const p = spawn("ffmpeg", ["-version"], { stdio: "ignore" });
            p.on("error", (err) => resolve({ ok: false, error: err.code || err.message }));
            p.on("exit", (code) => resolve({ ok: code === 0, exitCode: code }));
        } catch (err) {
            resolve({ ok: false, error: err.message });
        }
    });
}

async function runChecks(base) {
    const entry = allowlist.videos.find((v) => /^public domain/i.test(v.license)) || allowlist.videos[0];
    report.video = entry.id;

    // 1. info call
    const t0 = Date.now();
    const infoRes = await fetch(`${base}/info?id=${entry.id}`);
    const info = await infoRes.json();
    report.checks.info = {
        status: infoRes.status,
        ok: infoRes.status === 200 && info.duration > 30 && !!info.formats?.audio && !!info.formats?.video,
        title: info.youtubeTitle,
        durationS: info.duration,
        ms: Date.now() - t0,
    };

    // 2. stream-URL call: audio and video range requests proxied through YouTube
    for (const kind of ["audio", "video"]) {
        const t1 = Date.now();
        const res = await fetch(`${base}/stream?id=${entry.id}&kind=${kind}`, { headers: { Range: "bytes=0-65535" } });
        const bytes = Buffer.from(await res.arrayBuffer());
        report.checks[`stream_${kind}`] = {
            status: res.status,
            contentRange: res.headers.get("content-range"),
            bytes: bytes.length,
            ok: res.status === 206 && bytes.length === 65536,
            ms: Date.now() - t1,
        };
    }

    // Informational only: ffmpeg is needed for downloads (step 3), not for info or playback.
    report.checks.childProcess = await probeChildProcess();
    const gated = ["info", "stream_audio", "stream_video"];
    const pass = gated.every((k) => report.checks[k].ok === true);
    report.pass = pass;
    log(`RESULT ${JSON.stringify(report)}`);
}

const handler = createYtHandler({ adapter: createYtdlAdapter() });
const serveStatic = createStaticHandler(path.join(__dirname, "public"));
const server = http.createServer((req, res) => {
    if (req.url === "/spike/report") {
        res.writeHead(200, { "Content-Type": "application/json" });
        return res.end(JSON.stringify(report, null, 2));
    }
    if (req.url && req.url.startsWith("/api/yt")) {
        // Log every app API call so the WebView's search/info/stream activity shows in logcat.
        log(`api ${req.method} ${req.url.split("&")[0].slice(0, 120)}`);
        return handler(req, res);
    }
    return serveStatic(req, res);
});

server.listen(PORT, "127.0.0.1", () => {
    log(`listening on 127.0.0.1:${PORT} (node ${process.version}, dir ${path.basename(__dirname)})`);
    runChecks(`http://127.0.0.1:${PORT}/api/yt`).catch((err) => {
        report.pass = false;
        report.error = String(err && (err.stack || err.message || err));
        log(`RESULT ${JSON.stringify(report)}`);
    });
});
