package com.promptguard.service;

import com.promptguard.model.DetectionResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RedactionService {

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("EMAIL", "[REDACTED-EMAIL]"),
            Map.entry("PHONE_IN", "[REDACTED-PHONE]"),
            Map.entry("PHONE_INTL", "[REDACTED-PHONE]"),
            Map.entry("CREDIT_CARD", "[REDACTED-CC]"),
            Map.entry("AADHAAR", "[REDACTED-ID]"),
            Map.entry("PAN_CARD", "[REDACTED-PAN]"),
            Map.entry("PASSWORD", "[REDACTED-SECRET]"),
            Map.entry("AWS_ACCESS_KEY", "[REDACTED-AWS-KEY]"),
            Map.entry("AWS_SECRET_KEY", "[REDACTED-AWS-SECRET]"),
            Map.entry("BEARER_TOKEN", "[REDACTED-TOKEN]"),
            Map.entry("PRIVATE_KEY", "[REDACTED-PRIVATE-KEY]"),
            Map.entry("API_KEY", "[REDACTED-API-KEY]"),
            Map.entry("SECRET_KEY", "[REDACTED-SECRET-KEY]"),
            Map.entry("GITHUB_TOKEN", "[REDACTED-GITHUB-TOKEN]"),
            Map.entry("DB_CONNECTION", "[REDACTED-DB-URL]")
    );

    public String redact(String originalPrompt, List<DetectionResult> detections) {
        String redacted = originalPrompt;
        for (DetectionResult d : detections) {
            if (d.getMatch() != null && !d.getMatch().isBlank()) {
                String label = LABELS.getOrDefault(d.getPatternName(), "[REDACTED]");
                redacted = redacted.replace(d.getMatch(), label);
            }
        }
        return redacted;
    }
}
