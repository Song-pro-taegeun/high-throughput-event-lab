package com.eventscale.cart.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, ProcessedEvent.Id> {
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO processed_event (event_id, consumer_name, processed_at)
            VALUES (:eventId, :consumerName, CURRENT_TIMESTAMP(6))
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventId") String eventId,
            @Param("consumerName") String consumerName
    );
}
