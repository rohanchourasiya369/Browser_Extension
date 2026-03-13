package com.promptguard.model;

public class HeartbeatRequest {
    private String userId;
    private String extensionVersion;
    private String status;
    private String eventType;
    private String timestamp;

    public String getUserId()           { return userId; }
    public String getExtensionVersion() { return extensionVersion; }
    public String getStatus()           { return status; }
    public String getEventType()        { return eventType; }
    public String getTimestamp()        { return timestamp; }

    public void setUserId(String v)           { this.userId = v; }
    public void setExtensionVersion(String v) { this.extensionVersion = v; }
    public void setStatus(String v)           { this.status = v; }
    public void setEventType(String v)        { this.eventType = v; }
    public void setTimestamp(String v)        { this.timestamp = v; }
}