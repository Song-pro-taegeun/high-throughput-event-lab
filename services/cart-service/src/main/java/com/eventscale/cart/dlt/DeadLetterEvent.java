package com.eventscale.cart.dlt;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "dead_letter_event")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeadLetterEvent {
    /** DLT 보관 레코드의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 실패한 메시지가 최종 적재된 Dead Letter Topic 이름입니다. */
    @Column(name = "dlt_topic", nullable = false)
    private String dltTopic;

    /** 처리에 실패한 원본 Kafka 토픽 이름입니다. */
    @Column(name = "original_topic", nullable = false)
    private String originalTopic;

    /** DLT 레코드가 저장된 Kafka 파티션 번호입니다. */
    @Column(name = "partition_id", nullable = false)
    private int partitionId;

    /** DLT 파티션 안에서 레코드를 유일하게 식별하는 Kafka offset입니다. */
    @Column(name = "offset_value", nullable = false)
    private long offsetValue;

    /** 실패한 원본 이벤트의 Kafka 메시지 키입니다. */
    @Column(name = "event_key")
    private String eventKey;

    /** 실패한 원본 이벤트의 JSON payload입니다. */
    @Column(columnDefinition = "LONGTEXT")
    private String payload;

    /** 예외의 fully-qualified class name입니다. */
    @Column(name = "exception_class", length = 500)
    private String exceptionClass;

    /** 운영 확인용으로 잘라서 보관한 예외 메시지입니다. */
    @Column(name = "exception_message", length = 1_000)
    private String exceptionMessage;

    /** DLT 저장 컨슈머가 레코드를 DB에 수신한 시각입니다. */
    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;

}
