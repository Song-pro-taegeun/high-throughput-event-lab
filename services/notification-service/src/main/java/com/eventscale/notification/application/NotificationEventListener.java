package com.eventscale.notification.application;

import com.eventscale.common.event.DomainEventEnvelope;
import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.MemberRegisteredEvent;
import com.eventscale.common.event.OrderConfirmedEvent;
import com.eventscale.common.event.OrderRejectedEvent;
import com.eventscale.notification.entity.Notification;
import com.eventscale.notification.idempotency.ProcessedEventStore;
import com.eventscale.notification.repository.NotificationRepository;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {
    private final ObjectMapper objectMapper;
    private final ProcessedEventStore processedEventStore;
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = EventTopics.MEMBER_REGISTERED, groupId = "notification-service")
    @Transactional
    public void memberRegistered(String message) throws Exception {
        DomainEventEnvelope<MemberRegisteredEvent> envelope = read(message, MemberRegisteredEvent.class);
        if (processedEventStore.markIfFirst(envelope.eventId(), "notification-service.member-registered")) {
            MemberRegisteredEvent event = envelope.payload();
            save(envelope, event.memberId(), "회원 가입을 환영합니다, " + event.name() + "님.");
        }
    }

    @KafkaListener(topics = EventTopics.ORDER_CONFIRMED, groupId = "notification-service")
    @Transactional
    public void orderConfirmed(String message) throws Exception {
        DomainEventEnvelope<OrderConfirmedEvent> envelope = read(message, OrderConfirmedEvent.class);
        if (processedEventStore.markIfFirst(envelope.eventId(), "notification-service.order-confirmed")) {
            OrderConfirmedEvent event = envelope.payload();
            save(envelope, event.memberId(), "주문 " + event.orderId() + "번이 확정되었습니다.");
        }
    }

    @KafkaListener(topics = EventTopics.ORDER_REJECTED, groupId = "notification-service")
    @Transactional
    public void orderRejected(String message) throws Exception {
        DomainEventEnvelope<OrderRejectedEvent> envelope = read(message, OrderRejectedEvent.class);
        if (processedEventStore.markIfFirst(envelope.eventId(), "notification-service.order-rejected")) {
            OrderRejectedEvent event = envelope.payload();
            save(envelope, event.memberId(), "주문 " + event.orderId() + "번이 거절되었습니다: " + event.reason());
        }
    }

    private void save(DomainEventEnvelope<?> envelope, Long memberId, String message) {
        notificationRepository.save(new Notification(
                envelope.eventId().toString(),
                memberId,
                envelope.eventType(),
                message
        ));
    }

    private <T> DomainEventEnvelope<T> read(String message, Class<T> payloadType) throws Exception {
        JavaType type = objectMapper.getTypeFactory()
                .constructParametricType(DomainEventEnvelope.class, payloadType);
        return objectMapper.readValue(message, type);
    }
}
