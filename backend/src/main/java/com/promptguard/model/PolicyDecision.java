package com.promptguard.model;

public class PolicyDecision {
    private Action action;
    private String reason;

    public PolicyDecision() {}

    public PolicyDecision(Action action, String reason) {
        this.action = action;
        this.reason = reason;
    }

    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
