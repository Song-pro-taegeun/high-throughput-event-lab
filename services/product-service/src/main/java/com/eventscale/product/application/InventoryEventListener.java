package com.eventscale.product.application;

import com.eventscale.common.event.DomainEventEnvelope;
import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.InventoryRejectedEvent;
import com.eventscale.common.event.InventoryReservedEvent;
import com.eventscale.common.event.OrderPlacedEvent;
import com.eventscale.common.web.ConflictException;
import com.eventscale.product.entity.Product;
import com.eventscale.product.idempotency.ProcessedEventStore;
import com.eventscale.product.outbox.OutboxService;
import com.eventscale.product.repository.ProductRepository;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class InventoryEventListener {
    private static final String CONSUMER = "product-service.inventory-reservation";

    private final ObjectMapper objectMapper;
    private final ProcessedEventStore processedEventStore;
    private final ProductRepository productRepository;
    private final OutboxService outboxService;

    @KafkaListener(topics = EventTopics.ORDER_PLACED, groupId = "product-service")
    @Transactional
    @CacheEvict(cacheNames = "products", allEntries = true)
    public void reserve(String message) throws Exception {
        DomainEventEnvelope<OrderPlacedEvent> envelope = read(message, OrderPlacedEvent.class);
        if (!processedEventStore.markIfFirst(envelope.eventId(), CONSUMER)) {
            return;
        }

        OrderPlacedEvent event = envelope.payload();
        try {
            Map<Long, Product> products = lockProducts(event.lines());
            event.lines().forEach(line -> products.get(line.productId()).validateStock(line.quantity()));
            event.lines().forEach(line -> products.get(line.productId()).decreaseStock(line.quantity()));

            outboxService.append(
                    EventTopics.INVENTORY_RESERVED,
                    event.orderId().toString(),
                    InventoryReservedEvent.class.getSimpleName(),
                    new InventoryReservedEvent(event.orderId(), event.memberId())
            );
        } catch (ConflictException | IllegalArgumentException exception) {
            outboxService.append(
                    EventTopics.INVENTORY_REJECTED,
                    event.orderId().toString(),
                    InventoryRejectedEvent.class.getSimpleName(),
                    new InventoryRejectedEvent(event.orderId(), event.memberId(), exception.getMessage())
            );
        }
    }

    private Map<Long, Product> lockProducts(List<OrderPlacedEvent.OrderLinePayload> lines) {
        Map<Long, Product> products = new LinkedHashMap<>();
        lines.stream()
                .sorted(Comparator.comparing(OrderPlacedEvent.OrderLinePayload::productId))
                .forEach(line -> products.computeIfAbsent(
                        line.productId(),
                        id -> productRepository.findByIdForUpdate(id)
                                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다: " + id))
                ));
        return products;
    }

    private <T> DomainEventEnvelope<T> read(String message, Class<T> payloadType) throws Exception {
        JavaType type = objectMapper.getTypeFactory()
                .constructParametricType(DomainEventEnvelope.class, payloadType);
        return objectMapper.readValue(message, type);
    }
}
