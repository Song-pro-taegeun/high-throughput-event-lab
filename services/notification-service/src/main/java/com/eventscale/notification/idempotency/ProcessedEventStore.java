package com.eventscale.notification.idempotency;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProcessedEventStore {
    private final ProcessedEventRepository processedEventRepository;

    public boolean markIfFirst(UUID eventId, String consumerName) {
        return processedEventRepository.insertIfAbsent(eventId.toString(), consumerName) == 1;
    }
}
