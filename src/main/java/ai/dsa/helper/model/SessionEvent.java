package ai.dsa.helper.model;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coding_session_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionEvent {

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
    @JdbcTypeCode(SqlTypes.JSON)
    @JsonRawValue
    private String eventData;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (sessionId == null && userId != null && problemId != null) {
            sessionId = userId + "_" + problemId + "_" + System.currentTimeMillis();
        }
    }
}
