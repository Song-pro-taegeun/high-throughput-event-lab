package com.eventscale.common.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DomainEventEnvelope<T>(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String aggregateId,
        T payload,
        Map<String, String> metadata
) {
    public static <T> DomainEventEnvelope<T> of(String eventType, String aggregateId, T payload) {
        return new DomainEventEnvelope<>(
                UUID.randomUUID(),
                eventType,
                1,
                Instant.now(),
                aggregateId,
                payload,
                Map.of()
        );
    }
}
