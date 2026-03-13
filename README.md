# 🛡️ PromptGuard — AI Firewall PoC

Protects your company from data leaks when employees use ChatGPT, Gemini, Copilot, etc.

---

## 📁 Project Structure

```
promptguard/
├── backend/                  ← Spring Boot API (Java 17)
│   ├── pom.xml
│   └── src/main/java/com/promptguard/
│       ├── controller/       ← REST endpoints
│       ├── service/          ← Business logic
│       ├── detector/         ← Secret, PII, Code, Keyword detectors
│       ├── model/            ← Data classes
│       └── repository/       ← Database access
│
├── browser-extension/        ← Chrome/Edge Extension
│   ├── manifest.json         ← Extension config
│   ├── content.js            ← Intercepts prompts on AI sites
│   ├── background.js         ← Tracks stats
│   └── popup/
│       ├── popup.html        ← Extension popup UI
│       └── popup.js
│
└── frontend-dashboard/
    └── index.html            ← Dashboard (just open in browser!)
```

---

## 🚀 How to Run (Step by Step)

### Step 1: Start the Backend

**Requirements:** Java 17+, Maven 3.8+

```bash
cd backend
mvn spring-boot:run
```

✅ Backend runs on: http://localhost:8080
✅ Uses H2 in-memory database (no PostgreSQL needed for PoC!)
✅ H2 Console: http://localhost:8080/h2-console

**Test it works:**
```bash
curl -X POST http://localhost:8080/api/v1/prompts \
  -H "Content-Type: application/json" \
  -d '{"userId":"test","tool":"ChatGPT","prompt":"password=admin123","timestamp":"2026-03-11T12:00:00"}'
```

Expected response:
```json
{
  "action": "BLOCK",
  "reason": "🚫 Secret detected: PASSWORD",
  "riskScore": 100,
  "riskLevel": "CRITICAL",
  "processingTimeMs": 12
}
```

---

### Step 2: Open the Dashboard

Just double-click `frontend-dashboard/index.html` in your browser.

Or open: `file:///path/to/promptguard/frontend-dashboard/index.html`

The dashboard has 3 tabs:
- **Overview** — Stats and charts
- **Test** — Try prompts live
- **Logs** — See all audit logs

---

### Step 3: Install the Browser Extension

1. Open Chrome/Edge
2. Go to: `chrome://extensions/`
3. Turn ON **Developer Mode** (top right toggle)
4. Click **"Load unpacked"**
5. Select the `browser-extension/` folder
6. Pin the 🛡️ PromptGuard icon to your toolbar

**Now go to ChatGPT and try typing:**
```
Connect to database with password=admin123
```
You'll see a red popup blocking it! 🎉

---

## 🔍 What Gets Detected

| Type | Examples | Action |
|------|----------|--------|
| 🔐 **SECRET** | `password=abc`, AWS keys, tokens | **BLOCK** |
| 👤 **PII** | emails, phones, Aadhaar, credit cards | **REDACT** |
| 💻 **SOURCE_CODE** | Java classes, SQL queries, Python code | **ALERT** |
| 🚩 **KEYWORD** | "confidential", "top secret" | **ALERT** |
| ✅ **SAFE** | Normal questions | **ALLOW** |

---

## 📡 API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/prompts` | Check a prompt |
| GET | `/api/v1/health` | Health check |
| GET | `/api/analytics/risk-summary` | Overall stats |
| GET | `/api/analytics/tool-usage` | Breakdown by AI tool |
| GET | `/api/analytics/risk-breakdown` | Breakdown by risk type |
| GET | `/api/analytics/recent-logs` | Last 20 audit logs |

---

## 🗄️ Switch to PostgreSQL (Production)

1. Install PostgreSQL
2. Create database: `CREATE DATABASE promptguard;`
3. In `application.properties`, comment H2 lines and uncomment PostgreSQL lines
4. Set your username/password

---

## 🧪 Sample Test Prompts

**BLOCK (Secret):**
```
My AWS key is AKIAIOSFODNN7EXAMPLE, fix my S3 code
```

**REDACT (PII):**
```
Send the report to john.doe@company.com and call +91 9876543210
```

**ALERT (Code):**
```
public class UserService {
  @Autowired
  private UserRepository userRepo;
  public User findById(Long id) { return userRepo.findById(id).get(); }
}
```

**ALLOW (Safe):**
```
What is the best way to learn Spring Boot?
```

---

## 🏗️ Architecture

```
Browser Extension (content.js)
         ↓  POST /api/v1/prompts
   Spring Boot API (port 8080)
         ↓
   Validation Engine
   ├── SecretDetector    (regex patterns)
   ├── PiiDetector       (regex + Luhn)  
   ├── SourceCodeDetector (pattern count)
   └── KeywordDetector   (keyword list)
         ↓
   RiskScoreCalculator (0-100 score)
         ↓
   PolicyEngine → ALLOW / REDACT / BLOCK / ALERT
         ↓
   RedactionService (if REDACT)
         ↓
   Response to browser extension
         ↓ (async)
   AuditService → H2/PostgreSQL database
```

---

Built for enterprise AI security. PromptGuard PoC v1.0
