// Tells the page the helper is installed, and relays its stream requests to the background worker.
document.documentElement.dataset.spottubeExt = "1";

window.addEventListener("message", (event) => {
    const msg = event.data;
    if (event.source !== window || !msg || msg.type !== "spottube-ext:resolve") return;
    chrome.runtime.sendMessage({ type: "resolve", id: msg.id }, (reply) => {
        const result = reply || { error: chrome.runtime.lastError?.message || "No reply from the extension." };
        window.postMessage({ type: "spottube-ext:resolved", reqId: msg.reqId, ...result }, location.origin);
    });
});
