package ai.dsa.helper.controller;

import ai.dsa.helper.model.SessionEvent;
import ai.dsa.helper.service.SessionTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "chrome-extension://*")
@Slf4j
@RequiredArgsConstructor
public class SessionController {

    private final SessionTrackingService sessionTrackingService;

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> receiveSessionEvent(@RequestBody Map<String, Object> eventPayload) {

        String eventType = (String) eventPayload.get("eventType");
        Map<String, Object> data = (Map<String, Object>) eventPayload.get("data");

        log.info("📩 Received Event: {} from user: {}", eventType, data.get("userId"));

        try {
            Long eventId = sessionTrackingService.processSessionEvent(eventPayload);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Event processed successfully");
            response.put("eventId", eventId);
            response.put("timestamp", LocalDateTime.now());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Error processing event: {}", e.getMessage(), e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Failed to process event");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/events/{userId}")
    public ResponseEntity<List<SessionEvent>> getUserEvents(@PathVariable String userId) {
        List<SessionEvent> events = sessionTrackingService.getUserEvents(userId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/session/{userId}/{problemId}")
    public ResponseEntity<Map<String, Object>> getActiveSession(
            @PathVariable String userId,
            @PathVariable String problemId) {

        Map<String, Object> session = sessionTrackingService.getActiveSession(userId, problemId);
        return ResponseEntity.ok(session != null ? session : new HashMap<>());
    }
}
