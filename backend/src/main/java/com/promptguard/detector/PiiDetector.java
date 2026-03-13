package com.promptguard.detector;

import com.promptguard.model.DetectionResult;
import com.promptguard.model.RiskLevel;
import com.promptguard.model.RiskType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PII Detector
 * Spec: Detect email, phone, credit card, Aadhaar patterns
 * RiskType = PII
 * RiskLevel = HIGH
 */
@Component
public class PiiDetector {

    // ── EMAIL ─────────────────────────────────────────────────
    // Matches: user@domain.com, rahul.sharma@company.co.in
    private static final Pattern EMAIL_REGEX =
        Pattern.compile(
            "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}",
            Pattern.CASE_INSENSITIVE
        );

    // ── PHONE (India) ─────────────────────────────────────────
    // Matches: +91 9876543210, 09876543210, 9876543210
    private static final Pattern PHONE_REGEX =
        Pattern.compile(
            "(\\+91[\\s\\-]?)?[6-9][0-9]{9}\\b"
        );

    // ── PHONE (International) ─────────────────────────────────
    // Matches: +1-800-555-0199, +44 20 7946 0958
    private static final Pattern PHONE_INTL_REGEX =
        Pattern.compile(
            "\\+[1-9][0-9]{1,3}[\\s\\-]?[0-9]{3,5}[\\s\\-]?[0-9]{3,5}[\\s\\-]?[0-9]{0,5}"
        );

    // ── CREDIT CARD ───────────────────────────────────────────
    // Matches: 4532 1234 5678 9010 or 4532-1234-5678-9010 or 4532123456789010
    private static final Pattern CREDIT_CARD_REGEX =
        Pattern.compile(
            "\\b(?:\\d{4}[\\s\\-]?){3}\\d{4}\\b"
        );

    // ── AADHAAR (India) ───────────────────────────────────────
    // 12-digit number starting with 2-9, optionally space-separated
    // e.g. 2345 6789 0123 or 234567890123
    private static final Pattern AADHAAR_REGEX =
        Pattern.compile(
            "\\b[2-9][0-9]{3}[\\s]?[0-9]{4}[\\s]?[0-9]{4}\\b"
        );

    // ── PAN CARD (India) ──────────────────────────────────────
    // Format: ABCDE1234F (5 letters, 4 digits, 1 letter)
    private static final Pattern PAN_REGEX =
        Pattern.compile(
            "\\b[A-Z]{5}[0-9]{4}[A-Z]{1}\\b"
        );

    // ─────────────────────────────────────────────────────────
    // Main detect method
    // ─────────────────────────────────────────────────────────
    public List<DetectionResult> detect(String prompt) {
        List<DetectionResult> results = new ArrayList<>();

        // 1. Email
        findMatches(EMAIL_REGEX,      prompt, "EMAIL",      0.99, results);

        // 2. Phone India
        findMatches(PHONE_REGEX,      prompt, "PHONE",      0.85, results);

        // 3. Phone International
        findMatches(PHONE_INTL_REGEX, prompt, "PHONE_INTL", 0.80, results);

        // 4. Aadhaar
        findMatches(AADHAAR_REGEX,    prompt, "AADHAAR",    0.90, results);

        // 5. PAN Card
        findMatches(PAN_REGEX,        prompt, "PAN_CARD",   0.85, results);

        // 6. Credit Card — with Luhn algorithm to reduce false positives
        Matcher ccMatcher = CREDIT_CARD_REGEX.matcher(prompt);
        while (ccMatcher.find()) {
            String raw = ccMatcher.group().replaceAll("[\\s\\-]", "");
            if (raw.length() == 16 && luhnCheck(raw)) {
                results.add(new DetectionResult(
                    RiskType.PII,
                    RiskLevel.HIGH,
                    0.97,
                    ccMatcher.group(),
                    "CREDIT_CARD"
                ));
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────
    // Helper: find all matches for a pattern
    // ─────────────────────────────────────────────────────────
    private void findMatches(Pattern pattern, String prompt,
                             String patternName, double confidence,
                             List<DetectionResult> results) {
        Matcher matcher = pattern.matcher(prompt);
        while (matcher.find()) {
            results.add(new DetectionResult(
                RiskType.PII,        // RiskType = PII  (from spec)
                RiskLevel.HIGH,      // RiskLevel = HIGH (from spec)
                confidence,
                matcher.group(),     // the actual matched text
                patternName
            ));
        }
    }

    // ─────────────────────────────────────────────────────────
    // Luhn Algorithm — validates credit card numbers
    // Prevents false positives like random 16-digit numbers
    // ─────────────────────────────────────────────────────────
    private boolean luhnCheck(String number) {
        int sum = 0;
        boolean alternate = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Character.getNumericValue(number.charAt(i));
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }
}
