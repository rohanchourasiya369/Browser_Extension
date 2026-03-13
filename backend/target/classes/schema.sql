-- PromptGuard Database Schema
-- Run this manually OR it auto-runs on startup via spring.sql.init.mode=always

-- Audit Logs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          VARCHAR(255),
    tool             VARCHAR(100),
    original_prompt  TEXT,
    redacted_prompt  TEXT,
    highest_risk_type VARCHAR(50),
    risk_level       VARCHAR(50),
    risk_score       INTEGER,
    action           VARCHAR(50),
    action_reason    TEXT,
    processing_time_ms BIGINT,
    created_at       TIMESTAMP DEFAULT NOW()
);

-- Indexes for fast analytics queries
CREATE INDEX IF NOT EXISTS idx_audit_action     ON audit_logs(action);
CREATE INDEX IF NOT EXISTS idx_audit_risk_type  ON audit_logs(highest_risk_type);
CREATE INDEX IF NOT EXISTS idx_audit_tool       ON audit_logs(tool);
CREATE INDEX IF NOT EXISTS idx_audit_user       ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_created_at ON audit_logs(created_at DESC);
