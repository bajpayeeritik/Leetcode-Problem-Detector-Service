package ai.dsa.helper.service;

import ai.dsa.helper.model.SessionEvent;
import ai.dsa.helper.repository.SessionEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SessionTrackingService {

    private final SessionEventRepository sessionEventRepository;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.kafka.topics.sessionStarted}")
    private String sessionStartedTopic;

    @Value("${app.kafka.topics.sessionProgress}")
    private String sessionProgressTopic;

    @Value("${app.kafka.topics.sessionSubmitted}")
    private String sessionSubmittedTopic;

    @Value("${app.kafka.topics.sessionEnded}")
    private String sessionEndedTopic;

    public Long processSessionEvent(Map<String, Object> eventPayload) throws JsonProcessingException {
        String eventType = (String) eventPayload.get("eventType");
        Map<String, Object> data = (Map<String, Object>) eventPayload.get("data");

        // Save to MySQL
        SessionEvent event = new SessionEvent();
        event.setEventType(eventType);
        event.setEventData(objectMapper.writeValueAsString(data));
        event.setUserId((String) data.get("userId"));
        event.setProblemId((String) data.get("problemId"));
        event.setPlatform((String) data.get("platform"));

        SessionEvent savedEvent = sessionEventRepository.save(event);

        // Cache in Redis
        cacheSessionData(savedEvent, data);

        // Publish to Kafka
        publishToKafka(eventType, data, savedEvent.getSessionId());

        log.info("✅ Processed {} event for user {} on problem {}",
                eventType, event.getUserId(), event.getProblemId());

        return savedEvent.getId();
    }

    private void cacheSessionData(SessionEvent event, Map<String, Object> data) {
        try {
            String cacheKey = "session:" + event.getUserId() + ":" + event.getProblemId();

            Map<String, Object> sessionCache = new HashMap<>();
            sessionCache.put("eventType", event.getEventType());
            sessionCache.put("sessionId", event.getSessionId());
            sessionCache.put("lastActivity", System.currentTimeMillis());
            sessionCache.put("currentCode", data.get("currentCode"));
            sessionCache.put("language", data.get("currentLanguage"));

            redisTemplate.opsForValue().set(cacheKey, sessionCache, Duration.ofHours(2));
            log.debug("📦 Cached session data for {}", cacheKey);

        } catch (Exception e) {
            log.warn("Failed to cache session data: {}", e.getMessage());
        }
    }

    private void publishToKafka(String eventType, Map<String, Object> data, String sessionId) {
        try {
            String topic = getTopicForEvent(eventType);

            Map<String, Object> message = new HashMap<>();
            message.put("eventType", eventType);
            message.put("sessionId", sessionId);
            message.put("data", data);
            message.put("timestamp", System.currentTimeMillis());

            kafkaTemplate.send(topic, message);
            log.info("📤 Published {} to topic: {}", eventType, topic);

        } catch (Exception e) {
            log.error("Failed to publish to Kafka: {}", e.getMessage());
        }
    }

    private String getTopicForEvent(String eventType) {
        return switch (eventType) {
            case "ProblemSessionStarted" -> sessionStartedTopic;
            case "ProblemProgress" -> sessionProgressTopic;
            case "ProblemSubmitted" -> sessionSubmittedTopic;
            case "ProblemSessionEnded" -> sessionEndedTopic;
            default -> sessionProgressTopic;
        };
    }

    public List<SessionEvent> getUserEvents(String userId) {
        return sessionEventRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Map<String, Object> getActiveSession(String userId, String problemId) {
        String cacheKey = "session:" + userId + ":" + problemId;
        return (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
    }
}
