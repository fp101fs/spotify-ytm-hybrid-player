// Asks YouTube for a video's audio stream from the user's own browser (their IP, no cookies) and returns its URL.
// The URL is tied to this IP, so the page can play it directly; rules.json adds the CORS header Web Audio needs.

const CLIENTS = [
    {
        name: "28",
        context: {
            clientName: "ANDROID_VR",
            clientVersion: "1.65.10",
            deviceMake: "Oculus",
            deviceModel: "Quest 3",
            androidSdkVersion: 32,
            osName: "Android",
            osVersion: "12L",
        },
    },
    {
        name: "5",
        context: {
            clientName: "IOS",
            clientVersion: "20.10.4",
            deviceMake: "Apple",
            deviceModel: "iPhone16,2",
            osName: "iPhone",
            osVersion: "18.3.2.22D82",
        },
    },
];

async function playerResponse(id, client) {
    const res = await fetch("https://www.youtube.com/youtubei/v1/player?prettyPrint=false", {
        method: "POST",
        credentials: "omit",
        headers: {
            "Content-Type": "application/json",
            "X-YouTube-Client-Name": client.name,
            "X-YouTube-Client-Version": client.context.clientVersion,
        },
        body: JSON.stringify({
            context: { client: { ...client.context, hl: "en", gl: "US" } },
            videoId: id,
            contentCheckOk: true,
            racyCheckOk: true,
        }),
    });
    if (!res.ok) throw new Error(`YouTube answered ${res.status}.`);
    return res.json();
}

async function resolve(id) {
    if (!/^[A-Za-z0-9_-]{11}$/.test(String(id))) return { error: "Bad video ID." };
    let lastError = "YouTube didn't offer a playable audio stream.";
    for (const client of CLIENTS) {
        try {
            const data = await playerResponse(id, client);
            const status = data.playabilityStatus || {};
            if (status.status !== "OK") {
                lastError = status.reason || status.status || lastError;
                continue;
            }
            const audio = (data.streamingData?.adaptiveFormats || [])
                .filter((f) => f.url && String(f.mimeType).startsWith("audio/"))
                .sort((a, b) => (b.bitrate || 0) - (a.bitrate || 0));
            if (audio.length) return { url: audio[0].url };
        } catch (err) {
            lastError = err.message || String(err);
        }
    }
    return { error: lastError };
}

chrome.runtime.onMessage.addListener((msg, _sender, sendResponse) => {
    if (msg?.type !== "resolve") return false;
    resolve(msg.id).then(sendResponse);
    return true; // reply is async
});
