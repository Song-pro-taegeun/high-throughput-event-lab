package com.eventscale.cart.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_event")
public class OutboxEvent {
    /** Outbox 테이블 내부 식별자입니다. Kafka 이벤트 ID와는 별개입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 서비스 경계를 넘어 이벤트를 유일하게 식별하는 UUID 문자열입니다. */
    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    /** 이벤트를 발행할 Kafka 토픽 이름입니다. */
    @Column(nullable = false)
    private String topic;

    /** 동일 애그리거트의 이벤트 순서를 같은 파티션에 보장하기 위한 Kafka 메시지 키입니다. */
    @Column(name = "event_key", nullable = false)
    private String eventKey;

    /** 역직렬화와 운영 추적에 사용하는 도메인 이벤트 타입 이름입니다. */
    @Column(name = "event_type", nullable = false)
    private String eventType;

    /** 메타데이터와 도메인 이벤트 본문을 포함한 JSON envelope입니다. */
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String payload;

    /** PENDING, PROCESSING, PUBLISHED, FAILED 중 현재 발행 상태입니다. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    /** Kafka 발행 실패 후 재시도한 횟수입니다. */
    @Column(nullable = false)
    private int attempts;

    /** PENDING 이벤트가 다음 발행 대상으로 선택될 수 있는 시각입니다. */
    @Column(name = "available_at", nullable = false)
    private LocalDateTime availableAt;

    /** 도메인 트랜잭션에서 Outbox 레코드가 생성된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** Kafka 발행 성공이 DB에 확정된 시각입니다. */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /** 가장 최근 발행 실패 원인입니다. 운영 확인을 위해 최대 1,000자로 보관합니다. */
    @Column(name = "last_error", length = 1_000)
    private String lastError;

    /** 워커가 이벤트를 PROCESSING으로 선점한 시각입니다. */
    @Column(name = "processing_started_at")
    private LocalDateTime processingStartedAt;

    /** 워커 장애 시 다른 스케줄러가 이벤트를 다시 선점할 수 있게 되는 시각입니다. */
    @Column(name = "lease_until")
    private LocalDateTime leaseUntil;

    /** 늦게 완료된 이전 워커의 결과 반영을 차단하는 선점 토큰입니다. */
    @Column(name = "claim_token", length = 36)
    private String claimToken;

    protected OutboxEvent() {
    }

    private OutboxEvent(
            String eventId,
            String topic,
            String eventKey,
            String eventType,
            String payload,
            LocalDateTime createdAt
    ) {
        this.eventId = eventId;
        this.topic = topic;
        this.eventKey = eventKey;
        this.eventType = eventType;
        this.payload = payload;
        this.status = Status.PENDING;
        this.attempts = 0;
        this.availableAt = createdAt;
        this.createdAt = createdAt;
    }

    public static OutboxEvent pending(
            String eventId,
            String topic,
            String eventKey,
            String eventType,
            String payload,
            LocalDateTime createdAt
    ) {
        return new OutboxEvent(eventId, topic, eventKey, eventType, payload, createdAt);
    }

    public void claim(String claimToken, LocalDateTime claimedAt, Duration leaseDuration) {
        this.status = Status.PROCESSING;
        this.processingStartedAt = claimedAt;
        this.leaseUntil = claimedAt.plus(leaseDuration);
        this.claimToken = claimToken;
    }

    public Long getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getEventKey() {
        return eventKey;
    }

    public String getPayload() {
        return payload;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getClaimToken() {
        return claimToken;
    }

    public enum Status {
        PENDING,
        PROCESSING,
        PUBLISHED,
        FAILED
    }
}
