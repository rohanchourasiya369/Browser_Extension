package com.promptguard.service;

import com.promptguard.detector.*;
import com.promptguard.model.DetectionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PromptValidationService {

    @Autowired private SecretDetector secretDetector;
    @Autowired private PiiDetector piiDetector;
    @Autowired private SourceCodeDetector sourceCodeDetector;
    @Autowired private KeywordDetector keywordDetector;

    public List<DetectionResult> validate(String prompt) {
        List<DetectionResult> results = new ArrayList<>();
        results.addAll(secretDetector.detect(prompt));
        results.addAll(piiDetector.detect(prompt));
        results.addAll(sourceCodeDetector.detect(prompt));
        results.addAll(keywordDetector.detect(prompt));
        return results;
    }
}
