// ============================================
// PromptGuard Content Script v2
// Runs on: ChatGPT, Gemini, Copilot, Claude
// Job: Intercept prompt BEFORE it is sent
// ============================================

const API_URL = "http://localhost:8080/api/v1/prompts";
let interceptEnabled = true;

// ── Which AI tool is open ────────────────────────────────────
function detectTool() {
  const host = window.location.hostname;
  if (host.includes("openai") || host.includes("chatgpt")) return "ChatGPT";
  if (host.includes("gemini"))  return "Gemini";
  if (host.includes("copilot")) return "Copilot";
  if (host.includes("claude"))  return "Claude";
  return "Unknown";
}

// ── Get saved userId ────────────────────────────────────────
async function getUserId() {
  return new Promise((resolve) => {
    chrome.storage.sync.get("userId", (data) => {
      resolve(data.userId || "anonymous-user");
    });
  });
}

// ── Toast notification ───────────────────────────────────────
function showToast(message, type) {
  // Remove old toast if exists
  const old = document.getElementById("pg-toast");
  if (old) old.remove();

  const styles = {
    block:  { bg: "#dc2626", border: "#ef4444", icon: "🚫" },
    redact: { bg: "#7c3aed", border: "#a78bfa", icon: "✏️" },
    alert:  { bg: "#d97706", border: "#fbbf24", icon: "⚠️" },
    allow:  { bg: "#16a34a", border: "#4ade80", icon: "✅" },
  };

  const s = styles[type] || styles.allow;

  // Inject animation style once
  if (!document.getElementById("pg-style")) {
    const styleEl = document.createElement("style");
    styleEl.id = "pg-style";
    styleEl.textContent = `
      @keyframes pgSlideIn {
        from { transform: translateX(120%); opacity: 0; }
        to   { transform: translateX(0);   opacity: 1; }
      }
    `;
    document.head.appendChild(styleEl);
  }

  const toast = document.createElement("div");
  toast.id = "pg-toast";
  toast.style.cssText = `
    position: fixed;
    top: 20px;
    right: 20px;
    z-index: 2147483647;
    background: ${s.bg};
    border: 2px solid ${s.border};
    color: white;
    padding: 14px 20px;
    border-radius: 12px;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
    font-size: 14px;
    font-weight: 600;
    max-width: 380px;
    box-shadow: 0 8px 30px rgba(0,0,0,0.5);
    animation: pgSlideIn 0.3s ease;
    line-height: 1.5;
    cursor: default;
  `;

  toast.innerHTML = `
    <div style="display:flex;align-items:flex-start;gap:10px;">
      <span style="font-size:22px;line-height:1;">${s.icon}</span>
      <div style="flex:1;">
        <div style="font-size:11px;font-weight:800;text-transform:uppercase;
                    letter-spacing:1.5px;margin-bottom:5px;opacity:0.85;">
          PromptGuard
        </div>
        <div style="font-size:13px;">${message}</div>
      </div>
      <span id="pg-close"
            style="cursor:pointer;font-size:20px;opacity:0.7;margin-left:6px;
                   line-height:1;padding:2px 4px;">×</span>
    </div>
  `;

  document.body.appendChild(toast);

  // Close button
  document.getElementById("pg-close").addEventListener("click", () => toast.remove());

  // Auto remove after 6 seconds
  setTimeout(() => { if (toast.parentNode) toast.remove(); }, 6000);
}

// ── Send prompt to backend for checking ─────────────────────
async function checkPrompt(promptText, submitFn) {
  const userId = await getUserId();
  const tool   = detectTool();

  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId,
        tool,
        prompt:    promptText,
        timestamp: new Date().toISOString().slice(0, 19),
      }),
    });

    // Backend down — fail open (don't block user's work)
    if (!response.ok) {
      console.warn("PromptGuard: Backend unreachable");
      submitFn(promptText);
      return;
    }

    const result = await response.json();

    if (result.action === "BLOCK") {
      showToast("Prompt BLOCKED! " + result.reason, "block");
      // Do NOT call submitFn — stops the prompt here

    } else if (result.action === "REDACT") {
      showToast("Sensitive data removed. " + result.reason, "redact");
      submitFn(result.redactedPrompt || promptText);

    } else if (result.action === "ALERT") {
      showToast("Warning: " + result.reason, "alert");
      submitFn(promptText);

    } else {
      // ALLOW — send silently
      submitFn(promptText);
    }

    // Update popup badge count
    chrome.runtime.sendMessage({
      type:      "UPDATE_STATS",
      action:    result.action,
      riskLevel: result.riskLevel,
    });

  } catch (err) {
    console.error("PromptGuard error:", err);
    submitFn(promptText); // Fail open
  }
}

// ── Get prompt text from any element ────────────────────────
function getPromptText(el) {
  if (!el) return "";
  return el.value || el.innerText || el.textContent || "";
}

// ── Is this element a prompt input box? ─────────────────────
function isPromptBox(el) {
  if (!el) return false;
  if (el.tagName === "TEXTAREA")                          return true;
  if (el.getAttribute("contenteditable") === "true")     return true;
  if (el.getAttribute("role") === "textbox")             return true;
  if (el.id && el.id.includes("prompt"))                 return true;
  if (el.closest && el.closest("[data-testid='text-input']")) return true;
  return false;
}

// ── ENTER key intercept ──────────────────────────────────────
document.addEventListener("keydown", async (e) => {
  if (!interceptEnabled)          return;
  if (e.key !== "Enter")          return;
  if (e.shiftKey || e.ctrlKey)    return; // Shift+Enter = newline, ignore

  const active = document.activeElement;
  if (!isPromptBox(active))       return;

  const promptText = getPromptText(active).trim();
  if (promptText.length < 3)      return;

  // Stop the original Enter from submitting
  e.preventDefault();
  e.stopImmediatePropagation();

  await checkPrompt(promptText, (finalPrompt) => {
    // Put final (possibly redacted) text back
    if (active.tagName === "TEXTAREA") {
      active.value = finalPrompt;
    } else {
      // For contenteditable divs (ChatGPT new UI)
      active.innerText = finalPrompt;
      // Move cursor to end
      const range = document.createRange();
      const sel   = window.getSelection();
      range.selectNodeContents(active);
      range.collapse(false);
      sel.removeAllRanges();
      sel.addRange(range);
    }

    // Fire a real Enter event so ChatGPT/Gemini submits
    interceptEnabled = false;
    active.dispatchEvent(new KeyboardEvent("keydown", {
      key: "Enter", code: "Enter", keyCode: 13,
      bubbles: true, cancelable: true,
    }));
    // Small delay before re-enabling to avoid double-fire
    setTimeout(() => { interceptEnabled = true; }, 300);
  });

}, true); // true = capture phase (runs before ChatGPT's own listeners)


// ── SEND BUTTON click intercept ──────────────────────────────
document.addEventListener("click", async (e) => {
  if (!interceptEnabled) return;

  // Match send buttons across ChatGPT, Gemini, Copilot
  const btn = e.target.closest(
    "button[data-testid='send-button']," +
    "button[aria-label*='send' i]," +
    "button[aria-label*='Send' i]," +
    "button[aria-label*='Submit' i]"
  );
  if (!btn) return;

  // Find the textarea / input
  const area =
    document.querySelector("#prompt-textarea") ||
    document.querySelector("textarea[placeholder]") ||
    document.querySelector("[contenteditable='true'][role='textbox']") ||
    document.querySelector("textarea");

  if (!area) return;

  const promptText = getPromptText(area).trim();
  if (promptText.length < 3) return;

  e.preventDefault();
  e.stopImmediatePropagation();

  await checkPrompt(promptText, (finalPrompt) => {
    // Update text then click
    if (area.tagName === "TEXTAREA") {
      area.value = finalPrompt;
    } else {
      area.innerText = finalPrompt;
    }
    interceptEnabled = false;
    btn.click();
    setTimeout(() => { interceptEnabled = true; }, 300);
  });

}, true);

console.log("🛡️ PromptGuard v2 active on", detectTool());
