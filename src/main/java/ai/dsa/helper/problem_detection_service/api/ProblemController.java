// src/main/java/ai/dsa/helper/problem_detection_service/api/ProblemController.java
package ai.dsa.helper.problem_detection_service.api;

import ai.dsa.helper.problem_detection_service.api.dto.ProblemDetectionResult;
import ai.dsa.helper.problem_detection_service.api.dto.ProblemSubmissionDto;
import ai.dsa.helper.problem_detection_service.service.ProblemDetectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/problems")
@RequiredArgsConstructor
@Slf4j
public class ProblemController {

    private final ProblemDetectionService problemDetectionService;

    @PostMapping("/detect")
    public ResponseEntity<ProblemDetectionResult> detectProblem(@Valid @RequestBody ProblemSubmissionDto request) {
        log.info("Problem detection request received for user: {}", request.getUserId());

        try {
            ProblemDetectionResult result = problemDetectionService.detect(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error detecting problem: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(path = "/events", consumes = "application/json", produces = "application/json")
    public ResponseEntity<Map<String, Object>> ingestEvent(@RequestBody Map<String, Object> envelope) {
        // envelope contains: eventType, data (object), timestamp (number)
        log.info("Event received: {}", envelope.get("eventType"));
        // TODO: forward to Kafka or persist as needed
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @GetMapping("/{problemId}")
    public ResponseEntity<ProblemDetectionResult> getProblem(@PathVariable String problemId) {
        log.info("Getting problem: {}", problemId);

        try {
            ProblemDetectionResult result = problemDetectionService.getProblem(problemId);
            if (result == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error getting problem: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "problem-detection-service"));
    }
}
