package com.promptguard.detector;

import com.promptguard.model.DetectionResult;
import com.promptguard.model.RiskLevel;
import com.promptguard.model.RiskType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Keyword Detector
 * Spec: Detect confidential / sensitive keywords in prompts
 * RiskType  = KEYWORD
 * RiskLevel = MEDIUM
 * Score     = 40 (from Risk Scoring spec)
 *
 * Keywords are grouped by category with individual confidence scores.
 * Higher confidence = more certain it is a real risk.
 */
@Component
public class KeywordDetector {

    // ─────────────────────────────────────────────────────────
    // Keyword list — grouped by category
    // Map of: keyword → confidence score
    // ─────────────────────────────────────────────────────────
    private static final Map<String, Double> KEYWORDS = Map.ofEntries(

        // Classification labels (very high confidence)
        Map.entry("confidential",        0.95),
        Map.entry("top secret",          0.99),
        Map.entry("classified",          0.95),
        Map.entry("internal only",       0.95),
        Map.entry("restricted",          0.85),
        Map.entry("do not share",        0.95),
        Map.entry("not for distribution",0.95),

        // Legal / Business
        Map.entry("proprietary",         0.85),
        Map.entry("trade secret",        0.90),
        Map.entry("nda",                 0.80),
        Map.entry("under embargo",       0.90),
        Map.entry("privileged",          0.85),
        Map.entry("attorney client",     0.90),

        // Credentials / Security
        Map.entry("master password",     0.95),
        Map.entry("root password",       0.95),
        Map.entry("admin password",      0.95),
        Map.entry("private key",         0.90),
        Map.entry("secret key",          0.90),
        Map.entry("encryption key",      0.90),
        Map.entry("access token",        0.88),
        Map.entry("refresh token",       0.88),

        // Infrastructure
        Map.entry("production database", 0.90),
        Map.entry("prod db",             0.88),
        Map.entry("live server",         0.85),
        Map.entry("production server",   0.88),
        Map.entry("production env",      0.85),
        Map.entry("prod environment",    0.85),

        // Financial
        Map.entry("bank account",        0.85),
        Map.entry("account number",      0.80),
        Map.entry("routing number",      0.85),
        Map.entry("swift code",          0.85),
        Map.entry("cvv",                 0.90),

        // Personal / HR
        Map.entry("salary",              0.75),
        Map.entry("ssn",                 0.92),
        Map.entry("social security",     0.92),
        Map.entry("passport number",     0.90),
        Map.entry("date of birth",       0.75)
    );

    // ─────────────────────────────────────────────────────────
    // Main detect method
    // ─────────────────────────────────────────────────────────
    public List<DetectionResult> detect(String prompt) {
        List<DetectionResult> results = new ArrayList<>();

        // Convert prompt to lowercase once for all comparisons
        String lowerPrompt = prompt.toLowerCase();

        for (Map.Entry<String, Double> entry : KEYWORDS.entrySet()) {
            String keyword    = entry.getKey();
            double confidence = entry.getValue();

            if (lowerPrompt.contains(keyword)) {
                results.add(new DetectionResult(
                    RiskType.KEYWORD,   // RiskType  = KEYWORD
                    RiskLevel.MEDIUM,   // RiskLevel = MEDIUM (score 40 per spec)
                    confidence,
                    keyword,            // the matched keyword itself
                    "KEYWORD_" + keyword.toUpperCase().replace(" ", "_")
                ));
            }
        }

        return results;
    }
}
