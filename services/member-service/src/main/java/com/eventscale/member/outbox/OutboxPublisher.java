package com.eventscale.member.outbox;

import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {
    private final OutboxProcessor outboxProcessor;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxProperties properties;
    private final MeterRegistry meterRegistry;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval:500}")
    public void publishPendingEvents() {
        outboxProcessor.claimAvailableEvents().forEach(this::publish);
    }

    private void publish(OutboxProcessor.ClaimedEvent event) {
        try {
            Duration timeout = properties.sendTimeout();
            kafkaTemplate.send(event.topic(), event.eventKey(), event.payload())
                    .get(timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (outboxProcessor.markPublished(event)) {
                meterRegistry.counter("outbox.published", "service", "member-service", "topic", event.topic()).increment();
            } else {
                log.info("Member outbox completion ignored because lease ownership changed. id={}", event.id());
            }
        } catch (Exception exception) {
            OutboxProcessor.FailureResult result = outboxProcessor.markFailed(event, abbreviate(rootMessage(exception)));
            if (result.updated()) {
                meterRegistry.counter("outbox.failed", "service", "member-service", "topic", event.topic()).increment();
                log.warn("Member outbox publish failed. id={}, topic={}, attempts={}, status={}",
                        event.id(), event.topic(), result.attempts(), result.status(), exception);
            } else {
                log.info("Member outbox failure ignored because lease ownership changed. id={}", event.id());
            }
        }
    }

    private String rootMessage(Exception exception) {
        Throwable cause = exception.getCause() != null ? exception.getCause() : exception;
        return cause.getMessage();
    }

    private String abbreviate(String value) {
        if (value == null) {
            return "unknown";
        }
        return value.length() <= 1_000 ? value : value.substring(0, 1_000);
    }
}
