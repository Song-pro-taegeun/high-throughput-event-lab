package com.eventscale.cart.application;

import com.eventscale.cart.repository.CartRepository;
import com.eventscale.cart.idempotency.ProcessedEventStore;
import com.eventscale.common.event.DomainEventEnvelope;
import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.OrderConfirmedEvent;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CartEventListener {
    private static final String CONSUMER = "cart-service.order-confirmed";

    private final ObjectMapper objectMapper;
    private final ProcessedEventStore processedEventStore;
    private final CartRepository cartRepository;

    @KafkaListener(topics = EventTopics.ORDER_CONFIRMED, groupId = "cart-service")
    @Transactional
    @CacheEvict(cacheNames = "carts", allEntries = true)
    public void clearAfterOrder(String message) throws Exception {
        JavaType type = objectMapper.getTypeFactory()
                .constructParametricType(DomainEventEnvelope.class, OrderConfirmedEvent.class);
        DomainEventEnvelope<OrderConfirmedEvent> envelope = objectMapper.readValue(message, type);
        if (!processedEventStore.markIfFirst(envelope.eventId(), CONSUMER)) {
            return;
        }
        cartRepository.findByMemberId(envelope.payload().memberId()).ifPresent(cart -> cart.clear());
    }
}
