package com.eventscale.notification.entity;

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
@Table(name = "notifications")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {
    /** 알림 테이블의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 알림을 생성하게 한 원본 도메인 이벤트 UUID입니다. 이벤트당 한 알림만 저장합니다. */
    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    /** 알림 대상 회원 ID입니다. 대상이 없는 시스템 알림은 비어 있을 수 있습니다. */
    @Column(name = "member_id")
    private Long memberId;

    /** 알림을 유발한 도메인 이벤트 타입 이름입니다. */
    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    /** 사용자에게 전달할 알림 본문입니다. */
    @Column(nullable = false, length = 500)
    private String message;

    /** 알림 레코드가 생성된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Notification(String eventId, Long memberId, String eventType, String message) {
        this.eventId = eventId;
        this.memberId = memberId;
        this.eventType = eventType;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

}
