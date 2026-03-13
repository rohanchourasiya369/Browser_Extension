package com.promptguard.detector;

import com.promptguard.model.DetectionResult;
import com.promptguard.model.RiskLevel;
import com.promptguard.model.RiskType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class SourceCodeDetector {

    private static final List<Pattern> CODE_PATTERNS = new ArrayList<>();

    static {
        // Java
        CODE_PATTERNS.add(Pattern.compile("public\\s+(class|interface|enum)\\s+\\w+"));
        CODE_PATTERNS.add(Pattern.compile("import\\s+java\\.[a-zA-Z.]+;"));
        CODE_PATTERNS.add(Pattern.compile("@(Override|Service|Repository|Controller|Component|Autowired)"));
        CODE_PATTERNS.add(Pattern.compile("private|protected|public\\s+\\w+\\s+\\w+\\s*\\("));

        // SQL
        CODE_PATTERNS.add(Pattern.compile("(?i)SELECT\\s+.+\\s+FROM\\s+\\w+"));
        CODE_PATTERNS.add(Pattern.compile("(?i)(CREATE|DROP|ALTER)\\s+TABLE\\s+\\w+"));
        CODE_PATTERNS.add(Pattern.compile("(?i)INSERT\\s+INTO\\s+\\w+"));

        // JavaScript / TypeScript
        CODE_PATTERNS.add(Pattern.compile("(const|let|var)\\s+\\w+\\s*=\\s*.+;"));
        CODE_PATTERNS.add(Pattern.compile("function\\s+\\w+\\s*\\(.*\\)\\s*\\{"));
        CODE_PATTERNS.add(Pattern.compile("=>\\s*\\{|async\\s+function"));

        // Python
        CODE_PATTERNS.add(Pattern.compile("def\\s+\\w+\\s*\\(.*\\):"));
        CODE_PATTERNS.add(Pattern.compile("if\\s+__name__\\s*==\\s*['\"]__main__['\"]"));
        CODE_PATTERNS.add(Pattern.compile("import\\s+[a-zA-Z_]+\\s*(as\\s+\\w+)?$"));

        // Docker / Infrastructure
        CODE_PATTERNS.add(Pattern.compile("(?m)^FROM\\s+\\w+"));
        CODE_PATTERNS.add(Pattern.compile("(?m)^RUN\\s+.+"));
    }

    public List<DetectionResult> detect(String prompt) {
        long matchCount = CODE_PATTERNS.stream()
                .filter(p -> p.matcher(prompt).find())
                .count();

        List<DetectionResult> results = new ArrayList<>();

        if (matchCount >= 2) {
            double confidence = Math.min(0.5 + (matchCount * 0.08), 0.99);
            RiskLevel level = matchCount >= 4 ? RiskLevel.HIGH : RiskLevel.MEDIUM;
            results.add(new DetectionResult(
                    RiskType.SOURCE_CODE, level, confidence,
                    "Code detected (" + matchCount + " indicators)", "SOURCE_CODE"));
        }
        return results;
    }
}
