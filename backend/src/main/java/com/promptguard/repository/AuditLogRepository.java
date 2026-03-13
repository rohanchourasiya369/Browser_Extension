package com.promptguard.repository;

import com.promptguard.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Pure Spring JdbcTemplate repository.
 * NO JPA. NO Hibernate. NO ORM. Just plain SQL.
 */
@Repository
public class AuditLogRepository {

    private final JdbcTemplate jdbc;

    public AuditLogRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // INSERT
    public void save(AuditLog log) {
        String sql = "INSERT INTO audit_logs (" +
                "user_id, tool, original_prompt, redacted_prompt, " +
                "highest_risk_type, risk_level, risk_score, " +
                "action, action_reason, processing_time_ms, created_at" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        jdbc.update(sql,
            log.getUserId(),
            log.getTool(),
            log.getOriginalPrompt(),
            log.getRedactedPrompt(),
            log.getHighestRiskType() != null ? log.getHighestRiskType().name() : null,
            log.getRiskLevel()       != null ? log.getRiskLevel().name()       : null,
            log.getRiskScore(),
            log.getAction()          != null ? log.getAction().name()          : null,
            log.getActionReason(),
            log.getProcessingTimeMs()
        );
    }

    // COUNT ALL
    public long countTotal() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM audit_logs", Long.class);
        return count != null ? count : 0L;
    }

    // COUNT BY ACTION
    public long countByAction(String action) {
        Long count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM audit_logs WHERE action = ?", Long.class, action);
        return count != null ? count : 0L;
    }

    // GROUP BY TOOL
    public List<Map<String, Object>> countByTool() {
        return jdbc.queryForList(
            "SELECT tool, COUNT(*) AS count FROM audit_logs GROUP BY tool ORDER BY count DESC");
    }

    // GROUP BY RISK TYPE
    public List<Map<String, Object>> countByRiskType() {
        return jdbc.queryForList(
            "SELECT highest_risk_type AS risk_type, COUNT(*) AS count " +
            "FROM audit_logs GROUP BY highest_risk_type ORDER BY count DESC");
    }

    // TOP USERS
    public List<Map<String, Object>> topUsers() {
        return jdbc.queryForList(
            "SELECT user_id, COUNT(*) AS prompt_count FROM audit_logs " +
            "GROUP BY user_id ORDER BY prompt_count DESC LIMIT 10");
    }

    // RECENT LOGS
    public List<AuditLog> findRecent(int limit) {
        return jdbc.query(
            "SELECT * FROM audit_logs ORDER BY created_at DESC LIMIT ?",
            new AuditLogRowMapper(), limit);
    }

    // ROW MAPPER
    private static class AuditLogRowMapper implements RowMapper<AuditLog> {
        @Override
        public AuditLog mapRow(ResultSet rs, int rowNum) throws SQLException {
            AuditLog log = new AuditLog();
            String id = rs.getString("id");
            if (id != null) log.setId(UUID.fromString(id));
            log.setUserId(rs.getString("user_id"));
            log.setTool(rs.getString("tool"));
            log.setOriginalPrompt(rs.getString("original_prompt"));
            log.setRedactedPrompt(rs.getString("redacted_prompt"));
            String rt = rs.getString("highest_risk_type");
            if (rt != null) log.setHighestRiskType(RiskType.valueOf(rt));
            String rl = rs.getString("risk_level");
            if (rl != null) log.setRiskLevel(RiskLevel.valueOf(rl));
            log.setRiskScore(rs.getInt("risk_score"));
            String ac = rs.getString("action");
            if (ac != null) log.setAction(Action.valueOf(ac));
            log.setActionReason(rs.getString("action_reason"));
            log.setProcessingTimeMs(rs.getLong("processing_time_ms"));
            Timestamp ts = rs.getTimestamp("created_at");
            if (ts != null) log.setCreatedAt(ts.toLocalDateTime());
            return log;
        }
    }
}
