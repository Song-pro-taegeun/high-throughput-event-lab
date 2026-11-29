package com.eventscale.cart.dlt;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeadLetterEventRepository extends JpaRepository<DeadLetterEvent, Long> {
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO dead_letter_event
                (dlt_topic, original_topic, partition_id, offset_value, event_key, payload,
                 exception_class, exception_message, received_at)
            VALUES (:dltTopic, :originalTopic, :partitionId, :offsetValue, :eventKey, :payload,
                    :exceptionClass, :exceptionMessage, CURRENT_TIMESTAMP(6))
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("dltTopic") String dltTopic,
            @Param("originalTopic") String originalTopic,
            @Param("partitionId") int partitionId,
            @Param("offsetValue") long offsetValue,
            @Param("eventKey") String eventKey,
            @Param("payload") String payload,
            @Param("exceptionClass") String exceptionClass,
            @Param("exceptionMessage") String exceptionMessage
    );
}
