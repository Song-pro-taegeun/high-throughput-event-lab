package com.eventscale.cart.outbox;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {
    private final OutboxEventRepository outboxEventRepository;
    private final OutboxProperties properties;

    @Transactional
    public List<ClaimedEvent> claimAvailableEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<OutboxEvent> events = outboxEventRepository.findClaimable(
                OutboxEvent.Status.PENDING,
                OutboxEvent.Status.PROCESSING,
                now,
                PageRequest.of(0, properties.batchSize())
        );
        return IntStream.range(0, events.size())
                .mapToObj(index -> transitionToProcessing(events.get(index), now, index))
                .toList();
    }

    @Transactional
    public boolean markPublished(ClaimedEvent event) {
        return outboxEventRepository.markPublished(
                event.id(), event.claimToken(), OutboxEvent.Status.PROCESSING,
                OutboxEvent.Status.PUBLISHED, LocalDateTime.now()
        ) == 1;
    }

    @Transactional
    public FailureResult markFailed(ClaimedEvent event, String lastError) {
        int attempts = event.attempts() + 1;
        OutboxEvent.Status nextStatus = attempts >= properties.maxAttempts()
                ? OutboxEvent.Status.FAILED
                : OutboxEvent.Status.PENDING;
        int updatedRows = outboxEventRepository.markFailed(
                event.id(), event.claimToken(), OutboxEvent.Status.PROCESSING,
                nextStatus, attempts, LocalDateTime.now().plus(properties.retryDelay()), lastError
        );
        return new FailureResult(updatedRows == 1, nextStatus, attempts);
    }

    private ClaimedEvent transitionToProcessing(OutboxEvent event, LocalDateTime now, int batchIndex) {
        String claimToken = UUID.randomUUID().toString();
        event.startProcessing(
                claimToken,
                now,
                properties.leaseDuration().plus(properties.sendTimeout().multipliedBy(batchIndex))
        );
        return new ClaimedEvent(
                event.getId(), event.getTopic(), event.getEventKey(), event.getPayload(),
                event.getAttempts(), claimToken
        );
    }

    public record ClaimedEvent(
            long id,
            String topic,
            String eventKey,
            String payload,
            int attempts,
            String claimToken
    ) {
    }

    public record FailureResult(boolean updated, OutboxEvent.Status status, int attempts) {
    }
}
