package com.promptguard.service;

import com.promptguard.model.*;
import org.springframework.stereotype.Service;

@Service
public class PolicyEngine {

    public PolicyDecision decide(RiskScore riskScore) {
        var detections = riskScore.getDetections();

        // Secrets → always block
        boolean hasSecret = detections.stream()
                .anyMatch(d -> d.getRiskType() == RiskType.SECRET);
        if (hasSecret) {
            String match = detections.stream()
                    .filter(d -> d.getRiskType() == RiskType.SECRET)
                    .findFirst()
                    .map(d -> d.getPatternName())
                    .orElse("secret");
            return new PolicyDecision(Action.BLOCK, "🚫 Secret detected: " + match);
        }

        // PII → redact
        boolean hasPii = detections.stream()
                .anyMatch(d -> d.getRiskType() == RiskType.PII);
        if (hasPii) {
            return new PolicyDecision(Action.REDACT, "✏️ PII detected and masked for compliance");
        }

        // Source code → alert
        boolean hasCode = detections.stream()
                .anyMatch(d -> d.getRiskType() == RiskType.SOURCE_CODE);
        if (hasCode) {
            return new PolicyDecision(Action.ALERT, "⚠️ Possible proprietary source code detected");
        }

        // Keywords → alert
        if (riskScore.getTotalScore() >= 40) {
            return new PolicyDecision(Action.ALERT, "⚠️ Sensitive keyword detected in prompt");
        }

        return new PolicyDecision(Action.ALLOW, "✅ No significant risk detected");
    }
}
