package com.promptguard.model;

public class DetectionResult {
    private RiskType riskType;
    private RiskLevel riskLevel;
    private double confidence;
    private String match;
    private String patternName;

    public DetectionResult() {}

    public DetectionResult(RiskType riskType, RiskLevel riskLevel,
                           double confidence, String match, String patternName) {
        this.riskType = riskType;
        this.riskLevel = riskLevel;
        this.confidence = confidence;
        this.match = match;
        this.patternName = patternName;
    }

    public RiskType getRiskType() { return riskType; }
    public void setRiskType(RiskType riskType) { this.riskType = riskType; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getMatch() { return match; }
    public void setMatch(String match) { this.match = match; }

    public String getPatternName() { return patternName; }
    public void setPatternName(String patternName) { this.patternName = patternName; }
}
