package com.promptguard.controller;

import com.promptguard.repository.AuditLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AuditLogRepository repository;

    public AnalyticsController(AuditLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/risk-summary")
    public ResponseEntity<Map<String, Object>> getRiskSummary() {
        long total    = repository.countTotal();
        long blocked  = repository.countByAction("BLOCK");
        long redacted = repository.countByAction("REDACT");
        long alerted  = repository.countByAction("ALERT");
        long allowed  = repository.countByAction("ALLOW");

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalPrompts",    total);
        summary.put("blockedPrompts",  blocked);
        summary.put("redactedPrompts", redacted);
        summary.put("alertedPrompts",  alerted);
        summary.put("allowedPrompts",  allowed);
        summary.put("blockRate", total > 0
            ? Math.round((double) blocked / total * 100) + "%" : "0%");

        return ResponseEntity.ok(summary);
    }

    @GetMapping("/tool-usage")
    public ResponseEntity<List<Map<String, Object>>> getToolUsage() {
        return ResponseEntity.ok(repository.countByTool());
    }

    @GetMapping("/risk-breakdown")
    public ResponseEntity<List<Map<String, Object>>> getRiskBreakdown() {
        return ResponseEntity.ok(repository.countByRiskType());
    }

    @GetMapping("/top-users")
    public ResponseEntity<List<Map<String, Object>>> getTopUsers() {
        return ResponseEntity.ok(repository.topUsers());
    }

    @GetMapping("/recent-logs")
    public ResponseEntity<?> getRecentLogs() {
        return ResponseEntity.ok(repository.findRecent(20));
    }
}
