// src/main/java/ai/dsa/helper/problem_detection_service/api/dto/ProblemSubmissionDto.java
package ai.dsa.helper.problem_detection_service.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ProblemSubmissionDto {
    @NotBlank(message = "User ID is required")
    private String userId;

    // Either problemUrl or manual fields should be present
    private String problemUrl;
    private String platform;      // leetcode, geeksforgeeks, codeforces, spoj
    private String difficulty;    // easy, medium, hard

    private String problemTitle;
    private String problemDescription;
    private List<Map<String, Object>> testCases; // [{input:..., output:...}]
}
