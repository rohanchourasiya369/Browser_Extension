// ============================================
// PromptGuard Background Service Worker v2
// ============================================

// ── MV3 Service Worker Alive Rakhne ke liye ─
const keepAlive = () => setInterval(chrome.runtime.getPlatformInfo, 20000);
chrome.runtime.onStartup.addListener(keepAlive);
keepAlive();

let stats = { total: 0, blocked: 0, redacted: 0, alerted: 0, allowed: 0 };

// ── Helper: userId lo ────────────────────────
async function getUserId() {
  return new Promise((resolve) => {
    chrome.storage.sync.get("userId", (data) => {
      resolve(data.userId || "anonymous-user");
    });
  });
}

// ── Stats listener ───────────────────────────
chrome.runtime.onMessage.addListener((message, sender, sendResponse) => {
  if (message.type === "UPDATE_STATS") {
    stats.total++;
    const action = message.action?.toLowerCase();
    if (action === "block")       stats.blocked++;
    else if (action === "redact") stats.redacted++;
    else if (action === "alert")  stats.alerted++;
    else                          stats.allowed++;

    if (stats.blocked > 0) {
      chrome.action.setBadgeText({ text: stats.blocked.toString() });
      chrome.action.setBadgeBackgroundColor({ color: "#dc2626" });
    }
    chrome.storage.local.set({ stats });
  }

  if (message.type === "GET_STATS") {
    sendResponse(stats);
  }
});

// Load saved stats on startup
chrome.storage.local.get("stats", (data) => {
  if (data.stats) stats = data.stats;
});

// ── Heartbeat — har 30 sec server ko ping ────
async function sendHeartbeat() {
  const userId = await getUserId();
  try {
    await fetch("http://localhost:8080/api/v1/heartbeat", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId,
        extensionVersion: chrome.runtime.getManifest().version,
        status:           "ACTIVE",
        timestamp:        new Date().toISOString().slice(0, 19)
      })
    });
    console.log("💓 Heartbeat sent:", userId);
  } catch (e) {
    console.warn("Heartbeat failed:", e.message);
  }
}

// Startup pe bhejo
sendHeartbeat();

// Har 30 sec mein bhejo
setInterval(sendHeartbeat, 30000);