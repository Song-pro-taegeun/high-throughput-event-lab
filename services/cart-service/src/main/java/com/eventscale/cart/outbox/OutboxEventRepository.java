package com.eventscale.cart.outbox;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    // Hibernate에서 -2는 LockOptions.SKIP_LOCKED를 의미한다.
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    @Query("""
            SELECT event
            FROM OutboxEvent event
            WHERE (event.status = :pending AND event.availableAt <= :now)
               OR (event.status = :processing AND event.leaseUntil <= :now)
            ORDER BY event.id
            """)
    List<OutboxEvent> findClaimable(
            @Param("pending") OutboxEvent.Status pending,
            @Param("processing") OutboxEvent.Status processing,
            @Param("now") LocalDateTime now,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE OutboxEvent event
            SET event.status = :published,
                event.publishedAt = :publishedAt,
                event.lastError = NULL,
                event.processingStartedAt = NULL,
                event.leaseUntil = NULL,
                event.claimToken = NULL
            WHERE event.id = :id
              AND event.status = :processing
              AND event.claimToken = :claimToken
            """)
    int markPublished(
            @Param("id") long id,
            @Param("claimToken") String claimToken,
            @Param("processing") OutboxEvent.Status processing,
            @Param("published") OutboxEvent.Status published,
            @Param("publishedAt") LocalDateTime publishedAt
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE OutboxEvent event
            SET event.status = :nextStatus,
                event.attempts = :attempts,
                event.availableAt = :availableAt,
                event.lastError = :lastError,
                event.processingStartedAt = NULL,
                event.leaseUntil = NULL,
                event.claimToken = NULL
            WHERE event.id = :id
              AND event.status = :processing
              AND event.claimToken = :claimToken
            """)
    int markFailed(
            @Param("id") long id,
            @Param("claimToken") String claimToken,
            @Param("processing") OutboxEvent.Status processing,
            @Param("nextStatus") OutboxEvent.Status nextStatus,
            @Param("attempts") int attempts,
            @Param("availableAt") LocalDateTime availableAt,
            @Param("lastError") String lastError
    );
}
