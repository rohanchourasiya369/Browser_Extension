package com.promptguard.detector;

import com.promptguard.model.DetectionResult;
import com.promptguard.model.RiskLevel;
import com.promptguard.model.RiskType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SecretDetector {

    private static final Map<String, Pattern> PATTERNS = new LinkedHashMap<>();

    static {
        PATTERNS.put("AWS_ACCESS_KEY",
                Pattern.compile("AKIA[0-9A-Z]{16}"));
        PATTERNS.put("AWS_SECRET_KEY",
                Pattern.compile("(?i)aws.{0,20}secret.{0,10}['\"]?[A-Za-z0-9/+=]{40}"));
        PATTERNS.put("PASSWORD",
                Pattern.compile("(?i)password\\s*[=:]\\s*\\S+"));
        PATTERNS.put("DB_CONNECTION",
                Pattern.compile("(?i)jdbc:[a-z]+://[^\\s]+"));
        PATTERNS.put("BEARER_TOKEN",
                Pattern.compile("Bearer\\s+[A-Za-z0-9._\\-]{20,}"));
        PATTERNS.put("PRIVATE_KEY",
                Pattern.compile("-----BEGIN (RSA |EC )?PRIVATE KEY-----"));
        PATTERNS.put("API_KEY",
                Pattern.compile("(?i)(api[_-]?key|apikey)\\s*[=:]\\s*['\"]?[A-Za-z0-9\\-_]{16,}"));
        PATTERNS.put("SECRET_KEY",
                Pattern.compile("(?i)(secret[_-]?key|secretkey)\\s*[=:]\\s*['\"]?\\S+"));
        PATTERNS.put("GITHUB_TOKEN",
                Pattern.compile("gh[pousr]_[A-Za-z0-9]{36,}"));
    }

    public List<DetectionResult> detect(String prompt) {
        List<DetectionResult> results = new ArrayList<>();
        for (Map.Entry<String, Pattern> entry : PATTERNS.entrySet()) {
            Matcher matcher = entry.getValue().matcher(prompt);
            while (matcher.find()) {
                results.add(new DetectionResult(
                        RiskType.SECRET,
                        RiskLevel.CRITICAL,
                        0.95,
                        matcher.group(),
                        entry.getKey()
                ));
            }
        }
        return results;
    }
}
