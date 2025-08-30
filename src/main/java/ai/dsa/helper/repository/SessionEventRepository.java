package ai.dsa.helper.repository;

import ai.dsa.helper.model.SessionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SessionEventRepository extends JpaRepository<SessionEvent, Long> {

    List<SessionEvent> findByUserIdOrderByCreatedAtDesc(String userId);

    List<SessionEvent> findBySessionIdOrderByCreatedAtAsc(String sessionId);

    @Query("SELECT COUNT(se) FROM SessionEvent se WHERE se.userId = :userId AND se.eventType = 'ProblemSubmitted'")
    Long countSubmissionsByUser(@Param("userId") String userId);

    @Query("SELECT se FROM SessionEvent se WHERE se.userId = :userId AND se.createdAt >= :fromDate ORDER BY se.createdAt DESC")
    List<SessionEvent> findUserEventsFromDate(@Param("userId") String userId, @Param("fromDate") LocalDateTime fromDate);
}
