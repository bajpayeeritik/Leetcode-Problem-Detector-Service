package ai.dsa.helper.problem_detection_service.model;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coding_session_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodingSessionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "problem_id")
    private String problemId;

    @Column(name = "platform")
    private String platform;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "event_data", columnDefinition = "JSON")
    @Type(type = "json")
    @JsonRawValue
    private String eventData;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public CodingSessionEvent(String eventType, String userId, String problemId, String platform, String eventData) {
        this.eventType = eventType;
        this.userId = userId;
        this.problemId = problemId;
        this.platform = platform;
        this.eventData = eventData;
        this.sessionId = generateSessionId(userId, problemId);
    }

    private String generateSessionId(String userId, String problemId) {
        return userId + "_" + problemId + "_" + System.currentTimeMillis();
    }
}