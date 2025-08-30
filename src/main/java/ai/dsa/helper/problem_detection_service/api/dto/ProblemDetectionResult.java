// src/main/java/ai/dsa/helper/problem_detection_service/api/dto/ProblemDetectionResult.java
package ai.dsa.helper.problem_detection_service.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ProblemDetectionResult {
    private String problemId;
    private String platform;
    private String difficulty;
    private Integer expectedTimeMinutes;
    private String problemTitle;
    private String problemDescription;
    private Map<String, Object> extra; // test cases, url, etc.
}
