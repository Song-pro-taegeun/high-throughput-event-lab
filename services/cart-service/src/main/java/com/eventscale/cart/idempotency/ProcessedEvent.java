package com.eventscale.cart.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "processed_event")
public class ProcessedEvent {
    /** 이벤트 ID와 컨슈머 이름을 묶은 멱등성 키입니다. */
    @EmbeddedId
    private Id id;

    /** 해당 컨슈머가 이벤트 처리를 최초로 시작한 시각입니다. */
    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    protected ProcessedEvent() {
    }

    @Embeddable
    public static class Id implements Serializable {
        /** 생산 서비스가 부여한 전역 이벤트 UUID입니다. */
        @Column(name = "event_id", nullable = false, length = 36)
        private String eventId;

        /** 한 이벤트를 독립적으로 처리하는 논리 컨슈머의 이름입니다. */
        @Column(name = "consumer_name", nullable = false, length = 100)
        private String consumerName;

        protected Id() {
        }

        public Id(String eventId, String consumerName) {
            this.eventId = eventId;
            this.consumerName = consumerName;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof Id other)) return false;
            return Objects.equals(eventId, other.eventId) && Objects.equals(consumerName, other.consumerName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(eventId, consumerName);
        }
    }
}
