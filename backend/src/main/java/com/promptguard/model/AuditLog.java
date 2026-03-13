package com.promptguard.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Plain Java class - NO JPA, NO Hibernate annotations.
 * Stored and retrieved via Spring JdbcTemplate.
 */
public class AuditLog {

    private UUID id;
    private String userId;
    private String tool;
    private String originalPrompt;
    private String redactedPrompt;
    private RiskType highestRiskType;
    private RiskLevel riskLevel;
    private int riskScore;
    private Action action;
    private String actionReason;
    private long processingTimeMs;
    private LocalDateTime createdAt;

    public AuditLog() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTool() { return tool; }
    public void setTool(String tool) { this.tool = tool; }
    public String getOriginalPrompt() { return originalPrompt; }
    public void setOriginalPrompt(String p) { this.originalPrompt = p; }
    public String getRedactedPrompt() { return redactedPrompt; }
    public void setRedactedPrompt(String p) { this.redactedPrompt = p; }
    public RiskType getHighestRiskType() { return highestRiskType; }
    public void setHighestRiskType(RiskType t) { this.highestRiskType = t; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel l) { this.riskLevel = l; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int s) { this.riskScore = s; }
    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }
    public String getActionReason() { return actionReason; }
    public void setActionReason(String r) { this.actionReason = r; }
    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(long ms) { this.processingTimeMs = ms; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }
}
