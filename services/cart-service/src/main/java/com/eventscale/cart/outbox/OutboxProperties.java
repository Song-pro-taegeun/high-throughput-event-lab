package com.eventscale.cart.outbox;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.outbox")
public record OutboxProperties(
        int batchSize,
        int maxAttempts,
        Duration sendTimeout,
        Duration leaseDuration,
        Duration retryDelay
) {
    public OutboxProperties {
        batchSize = batchSize > 0 ? batchSize : 100;
        maxAttempts = maxAttempts > 0 ? maxAttempts : 10;
        sendTimeout = sendTimeout != null ? sendTimeout : Duration.ofSeconds(5);
        leaseDuration = leaseDuration != null ? leaseDuration : Duration.ofSeconds(30);
        retryDelay = retryDelay != null ? retryDelay : Duration.ofSeconds(5);
    }
}
