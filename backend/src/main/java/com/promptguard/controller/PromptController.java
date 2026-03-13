package com.promptguard.controller;

import com.promptguard.model.*;
import com.promptguard.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class PromptController {

    @Autowired private PromptValidationService validationService;
    @Autowired private RiskScoreCalculator riskScoreCalculator;
    @Autowired private PolicyEngine policyEngine;
    @Autowired private RedactionService redactionService;
    @Autowired private AuditService auditService;

    @PostMapping("/prompts")
    public ResponseEntity<PromptResponse> handlePrompt(
            @RequestBody PromptRequest request) {

        long start = System.currentTimeMillis();

        // 1. Validate
        List<DetectionResult> detections = validationService.validate(request.getPrompt());

        // 2. Score
        RiskScore riskScore = riskScoreCalculator.calculate(detections);

        // 3. Policy decision
        PolicyDecision decision = policyEngine.decide(riskScore);

        // 4. Redact if needed
        String finalPrompt = request.getPrompt();
        if (decision.getAction() == Action.REDACT) {
            finalPrompt = redactionService.redact(request.getPrompt(), detections);
        }

        long processingTime = System.currentTimeMillis() - start;

        // 5. Async audit log
        auditService.log(request, riskScore, decision, finalPrompt, processingTime);

        // 6. Build response
        PromptResponse response = new PromptResponse();
        response.setAction(decision.getAction());
        response.setReason(decision.getReason());
        response.setRedactedPrompt(finalPrompt);
        response.setRiskScore(riskScore.getTotalScore());
        response.setRiskLevel(riskScore.getRiskLevel());
        response.setProcessingTimeMs(processingTime);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\":\"UP\",\"service\":\"PromptGuard\"}");
    }
}
