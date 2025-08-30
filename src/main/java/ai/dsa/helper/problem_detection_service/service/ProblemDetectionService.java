// src/main/java/ai/dsa/helper/problem_detection_service/service/ProblemDetectionService.java
package ai.dsa.helper.problem_detection_service.service;

import ai.dsa.helper.problem_detection_service.api.dto.ProblemDetectionResult;
import ai.dsa.helper.problem_detection_service.api.dto.ProblemSubmissionDto;
import ai.dsa.helper.problem_detection_service.config.TimeConfigProperties;
import ai.dsa.helper.problem_detection_service.messaging.ProblemDetectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProblemDetectionService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, ProblemDetectedEvent> kafkaTemplate;
    private final TimeConfigProperties timeConfigProperties; // Inject the configuration

    @Value("${app.kafka.topics.problemDetected}")
    private String topicProblemDetected;

    public ProblemDetectionResult detect(ProblemSubmissionDto req) {
        log.info("Detecting problem for user: {}", req.getUserId());

        String platform = safe(req.getPlatform(), "unknown").toLowerCase(Locale.ROOT);
        String difficulty = safe(req.getDifficulty(), "medium").toLowerCase(Locale.ROOT);
        String title = safe(req.getProblemTitle(), "unknown");

        int expectedTime = calculateExpectedTime(platform, difficulty);
        String problemId = buildProblemId(platform, title);

        Map<String, Object> extra = new HashMap<>();
        extra.put("problemUrl", req.getProblemUrl());
        extra.put("testCases", req.getTestCases());

        ProblemDetectionResult result = ProblemDetectionResult.builder()
                .problemId(problemId)
                .platform(platform)
                .difficulty(difficulty)
                .expectedTimeMinutes(expectedTime)
                .problemTitle(title)
                .problemDescription(req.getProblemDescription())
                .extra(extra)
                .build();

        // Cache in Redis
        String cacheKey = buildCacheKey(problemId);
        try {
            redisTemplate.opsForValue().set(cacheKey, result, 24, TimeUnit.HOURS);
            log.debug("Cached problem: {}", cacheKey);
        } catch (Exception e) {
            log.warn("Failed to cache problem: {}", e.getMessage());
        }

        // Publish Kafka event
        publishProblemDetectedEvent(req, problemId, platform, difficulty, expectedTime, title);

        log.info("Problem detected successfully: {}", problemId);
        return result;
    }

    private int calculateExpectedTime(String platform, String difficulty) {
        Map<String, Integer> platformTimes = switch (platform) {
            case "leetcode" -> timeConfigProperties.getLeetcode();
            case "geeksforgeeks" -> timeConfigProperties.getGeeksforgeeks();
            case "codeforces" -> timeConfigProperties.getCodeforces();
            case "spoj" -> timeConfigProperties.getSpoj();
            default -> Map.of("easy", 15, "medium", 25, "hard", 40);
        };

        return platformTimes != null ?
                platformTimes.getOrDefault(difficulty, 25) : 25;
    }

    // Rest of your methods remain exactly the same...
    public ProblemDetectionResult getProblem(String problemId) {
        String cacheKey = buildCacheKey(problemId);
        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            return (ProblemDetectionResult) cached;
        } catch (Exception e) {
            log.warn("Failed to get cached problem: {}", e.getMessage());
            return null;
        }
    }

    private void publishProblemDetectedEvent(ProblemSubmissionDto req, String problemId,
                                             String platform, String difficulty, int expectedTime, String title) {
        try {
            ProblemDetectedEvent event = ProblemDetectedEvent.builder()
                    .userId(req.getUserId())
                    .problemId(problemId)
                    .platform(platform)
                    .difficulty(difficulty)
                    .expectedTime(expectedTime)
                    .timestamp(Instant.now())
                    .problemData(Map.of(
                            "title", title,
                            "description", safe(req.getProblemDescription(), ""),
                            "testCases", req.getTestCases() != null ? req.getTestCases() : Map.of()
                    ))
                    .build();

            kafkaTemplate.send(topicProblemDetected, req.getUserId(), event);
            log.debug("Published problem detected event for: {}", problemId);
        } catch (Exception e) {
            log.error("Failed to publish Kafka event: {}", e.getMessage());
        }
    }

    private String buildCacheKey(String problemId) {
        return "problem:" + problemId;
    }

    private String buildProblemId(String platform, String title) {
        return platform + "_" + title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
    }

    private String safe(String input, String defaultValue) {
        return (input == null || input.trim().isEmpty()) ? defaultValue : input.trim();
    }
}
