package com.promptguard.service;

import com.promptguard.model.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RiskScoreCalculator {

    private static final Map<RiskType, Integer> BASE_SCORES = Map.of(
            RiskType.SECRET, 100,
            RiskType.PII, 80,
            RiskType.SOURCE_CODE, 60,
            RiskType.KEYWORD, 40,
            RiskType.NONE, 0
    );

    public RiskScore calculate(List<DetectionResult> detections) {
        if (detections.isEmpty()) {
            return new RiskScore(0, RiskLevel.NONE, detections);
        }

        int maxScore = detections.stream()
                .mapToInt(d -> (int) (BASE_SCORES.getOrDefault(d.getRiskType(), 0) * d.getConfidence()))
                .max().orElse(0);

        int compositeScore = Math.min(
                detections.stream()
                        .mapToInt(d -> BASE_SCORES.getOrDefault(d.getRiskType(), 0))
                        .sum(),
                100
        );

        int finalScore = Math.max(maxScore, compositeScore);
        return new RiskScore(finalScore, toLevel(finalScore), detections);
    }

    private RiskLevel toLevel(int score) {
        if (score >= 80) return RiskLevel.CRITICAL;
        if (score >= 60) return RiskLevel.HIGH;
        if (score >= 30) return RiskLevel.MEDIUM;
        if (score > 0) return RiskLevel.LOW;
        return RiskLevel.NONE;
    }
}
