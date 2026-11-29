package com.eventscale.order.application;

import com.eventscale.common.event.DomainEventEnvelope;
import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.InventoryRejectedEvent;
import com.eventscale.common.event.InventoryReservedEvent;
import com.eventscale.common.event.OrderConfirmedEvent;
import com.eventscale.common.event.OrderRejectedEvent;
import com.eventscale.order.entity.PurchaseOrder;
import com.eventscale.order.idempotency.ProcessedEventStore;
import com.eventscale.order.outbox.OutboxService;
import com.eventscale.order.repository.OrderRepository;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OrderEventListener {
    private final ObjectMapper objectMapper;
    private final ProcessedEventStore processedEventStore;
    private final OrderRepository orderRepository;
    private final OutboxService outboxService;

    @KafkaListener(topics = EventTopics.INVENTORY_RESERVED, groupId = "order-service")
    @Transactional
    public void confirm(String message) throws Exception {
        DomainEventEnvelope<InventoryReservedEvent> envelope = read(message, InventoryReservedEvent.class);
        if (!processedEventStore.markIfFirst(envelope.eventId(), "order-service.inventory-reserved")) {
            return;
        }
        InventoryReservedEvent event = envelope.payload();
        PurchaseOrder order = requiredOrder(event.orderId());
        if (order.confirm()) {
            outboxService.append(
                    EventTopics.ORDER_CONFIRMED,
                    order.getId().toString(),
                    OrderConfirmedEvent.class.getSimpleName(),
                    new OrderConfirmedEvent(order.getId(), order.getMemberId(), order.getTotalAmount())
            );
        }
    }

    @KafkaListener(topics = EventTopics.INVENTORY_REJECTED, groupId = "order-service")
    @Transactional
    public void reject(String message) throws Exception {
        DomainEventEnvelope<InventoryRejectedEvent> envelope = read(message, InventoryRejectedEvent.class);
        if (!processedEventStore.markIfFirst(envelope.eventId(), "order-service.inventory-rejected")) {
            return;
        }
        InventoryRejectedEvent event = envelope.payload();
        PurchaseOrder order = requiredOrder(event.orderId());
        if (order.reject(event.reason())) {
            outboxService.append(
                    EventTopics.ORDER_REJECTED,
                    order.getId().toString(),
                    OrderRejectedEvent.class.getSimpleName(),
                    new OrderRejectedEvent(order.getId(), order.getMemberId(), event.reason())
            );
        }
    }

    private PurchaseOrder requiredOrder(Long orderId) {
        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalStateException("주문을 찾을 수 없습니다: " + orderId));
    }

    private <T> DomainEventEnvelope<T> read(String message, Class<T> payloadType) throws Exception {
        JavaType type = objectMapper.getTypeFactory()
                .constructParametricType(DomainEventEnvelope.class, payloadType);
        return objectMapper.readValue(message, type);
    }
}
