package com.promptguard.model;

public class PromptResponse {
    private Action action;
    private String reason;
    private String redactedPrompt;
    private int riskScore;
    private RiskLevel riskLevel;
    private long processingTimeMs;

    public PromptResponse() {}

    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRedactedPrompt() { return redactedPrompt; }
    public void setRedactedPrompt(String redactedPrompt) { this.redactedPrompt = redactedPrompt; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
}
