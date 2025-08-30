// src/main/java/ai/dsa/helper/problem_detection_service/messaging/ProblemDetectedEvent.java
package ai.dsa.helper.problem_detection_service.messaging;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class ProblemDetectedEvent {
    private String userId;           // "user123"
    private String problemId;        // "leetcode_two_sum"
    private String platform;         // "leetcode"
    private String difficulty;       // "easy"
    private Integer expectedTime;    // 10 (minutes)
    private Instant timestamp;       // When problem was detected
    private Map<String, Object> problemData; // Full problem details
}
