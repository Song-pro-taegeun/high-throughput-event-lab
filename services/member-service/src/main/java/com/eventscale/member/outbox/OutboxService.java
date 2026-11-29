package com.eventscale.member.outbox;

import com.eventscale.common.event.DomainEventEnvelope;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void append(String topic, String aggregateId, String eventType, Object eventPayload) {
        DomainEventEnvelope<Object> envelope = DomainEventEnvelope.of(eventType, aggregateId, eventPayload);
        try {
            outboxEventRepository.save(OutboxEvent.pending(
                    envelope.eventId().toString(),
                    topic,
                    aggregateId,
                    eventType,
                    objectMapper.writeValueAsString(envelope),
                    LocalDateTime.ofInstant(envelope.occurredAt(), ZoneId.systemDefault())
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("이벤트를 JSON으로 직렬화할 수 없습니다: " + eventType, exception);
        }
    }
}
