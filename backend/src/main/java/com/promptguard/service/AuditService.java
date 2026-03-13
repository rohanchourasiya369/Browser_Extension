package com.promptguard.service;

import com.promptguard.model.*;
import com.promptguard.repository.AuditLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Async
    public void log(PromptRequest request, RiskScore riskScore,
                    PolicyDecision decision, String redactedPrompt, long processingTimeMs) {
        try {
            AuditLog log = new AuditLog();
            log.setUserId(request.getUserId());
            log.setTool(request.getTool());
            log.setOriginalPrompt(request.getPrompt());
            log.setRedactedPrompt(redactedPrompt);
            log.setRiskScore(riskScore.getTotalScore());
            log.setRiskLevel(riskScore.getRiskLevel());
            log.setAction(decision.getAction());
            log.setActionReason(decision.getReason());
            log.setProcessingTimeMs(processingTimeMs);
            log.setCreatedAt(LocalDateTime.now());

            List<DetectionResult> detections = riskScore.getDetections();
            RiskType highestRisk = detections.stream()
                    .map(DetectionResult::getRiskType)
                    .findFirst()
                    .orElse(RiskType.NONE);
            log.setHighestRiskType(highestRisk);

            repository.save(log);
        } catch (Exception e) {
            System.err.println("Audit log failed: " + e.getMessage());
        }
    }
}
