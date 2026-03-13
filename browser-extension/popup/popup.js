// Load stats on open
chrome.storage.local.get("stats", (data) => {
  if (data.stats) {
    const s = data.stats;
    document.getElementById("statTotal").textContent    = s.total   || 0;
    document.getElementById("statBlocked").textContent  = s.blocked || 0;
    document.getElementById("statRedacted").textContent = s.redacted|| 0;
    document.getElementById("statAllowed").textContent  = s.allowed || 0;
  }
});

// Load settings
chrome.storage.sync.get(["userId", "apiUrl", "enabled"], (data) => {
  if (data.userId) document.getElementById("userIdInput").value = data.userId;
  if (data.apiUrl) document.getElementById("apiUrlInput").value = data.apiUrl;
  if (data.enabled === false) {
    document.getElementById("enabledToggle").checked = false;
  }
});

function saveSettings() {
  const userId  = document.getElementById("userIdInput").value.trim();
  const apiUrl  = document.getElementById("apiUrlInput").value.trim();
  const enabled = document.getElementById("enabledToggle").checked;
  chrome.storage.sync.set({ userId, apiUrl, enabled }, () => {
    const btn = document.querySelector(".save-btn");
    btn.textContent = "Saved ✓";
    setTimeout(() => btn.textContent = "Save Settings", 1500);
  });
}

async function testPrompt() {
  const prompt = document.getElementById("testPrompt").value.trim();
  if (!prompt) return;

  const btn = document.getElementById("testBtn");
  btn.disabled = true;
  btn.textContent = "Checking...";

  const apiBase = document.getElementById("apiUrlInput").value.trim() || "http://localhost:8080";
  const userId  = document.getElementById("userIdInput").value.trim() || "popup-test";

  const resultBox     = document.getElementById("resultBox");
  const resultAction  = document.getElementById("resultAction");
  const resultDetail  = document.getElementById("resultDetail");
  const resultRedacted= document.getElementById("resultRedacted");

  try {
    const res = await fetch(`${apiBase}/api/v1/prompts`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId,
        tool: "PopupTest",
        prompt,
        timestamp: new Date().toISOString().slice(0, 19),
      }),
    });

    if (!res.ok) throw new Error("Server error: " + res.status);

    const data = await res.json();

    const icons = { BLOCK: "🚫", REDACT: "✏️", ALERT: "⚠️", ALLOW: "✅" };
    resultAction.textContent  = `${icons[data.action] || ""} ${data.action}`;
    resultAction.className    = `result-action ${data.action}`;
    resultDetail.textContent  = `${data.reason} · Risk: ${data.riskScore}/100 (${data.riskLevel}) · ${data.processingTimeMs}ms`;

    if (data.action === "REDACT" && data.redactedPrompt !== prompt) {
      resultRedacted.textContent = "Redacted: " + data.redactedPrompt;
      resultRedacted.style.display = "block";
    } else {
      resultRedacted.style.display = "none";
    }

    resultBox.classList.add("show");

  } catch (err) {
    resultAction.textContent = "❌ Connection Error";
    resultAction.className   = "result-action BLOCK";
    resultDetail.textContent = "Could not reach backend at " + apiBase + ". Is it running?";
    resultRedacted.style.display = "none";
    resultBox.classList.add("show");
  }

  btn.disabled = false;
  btn.textContent = "Check Prompt";
}
