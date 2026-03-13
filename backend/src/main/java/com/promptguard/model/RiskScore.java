package com.promptguard.model;

import java.util.List;

public class RiskScore {
    private int totalScore;
    private RiskLevel riskLevel;
    private List<DetectionResult> detections;

    public RiskScore() {}

    public RiskScore(int totalScore, RiskLevel riskLevel, List<DetectionResult> detections) {
        this.totalScore = totalScore;
        this.riskLevel = riskLevel;
        this.detections = detections;
    }

    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public List<DetectionResult> getDetections() { return detections; }
    public void setDetections(List<DetectionResult> detections) { this.detections = detections; }
}
