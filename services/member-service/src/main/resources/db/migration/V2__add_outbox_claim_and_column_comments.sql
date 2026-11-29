ALTER TABLE outbox_event
    ADD COLUMN processing_started_at DATETIME(6) NULL AFTER last_error,
    ADD COLUMN lease_until DATETIME(6) NULL AFTER processing_started_at,
    ADD COLUMN claim_token VARCHAR(36) NULL AFTER lease_until,
    ADD KEY idx_outbox_processing (status, lease_until, id);

ALTER TABLE members
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT '회원 테이블의 내부 식별자',
    MODIFY COLUMN email VARCHAR(255) NOT NULL COMMENT '가입 및 중복 판정에 사용하는 고유 이메일 주소',
    MODIFY COLUMN name VARCHAR(100) NOT NULL COMMENT '화면 표시와 알림에 사용하는 회원 이름',
    MODIFY COLUMN created_at DATETIME(6) NOT NULL COMMENT '회원 가입이 완료된 시각';

ALTER TABLE outbox_event
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Outbox 테이블 내부 식별자',
    MODIFY COLUMN event_id VARCHAR(36) NOT NULL COMMENT '서비스 경계를 넘는 전역 이벤트 UUID',
    MODIFY COLUMN topic VARCHAR(255) NOT NULL COMMENT '이벤트를 발행할 Kafka 토픽',
    MODIFY COLUMN event_key VARCHAR(255) NOT NULL COMMENT 'Kafka 파티셔닝에 사용하는 애그리거트 키',
    MODIFY COLUMN event_type VARCHAR(255) NOT NULL COMMENT '도메인 이벤트 타입 이름',
    MODIFY COLUMN payload LONGTEXT NOT NULL COMMENT '이벤트 envelope JSON payload',
    MODIFY COLUMN status VARCHAR(20) NOT NULL COMMENT 'PENDING PROCESSING PUBLISHED FAILED 발행 상태',
    MODIFY COLUMN attempts INT NOT NULL DEFAULT 0 COMMENT 'Kafka 발행 실패 후 재시도 횟수',
    MODIFY COLUMN available_at DATETIME(6) NOT NULL COMMENT '다음 발행 대상이 될 수 있는 시각',
    MODIFY COLUMN created_at DATETIME(6) NOT NULL COMMENT '도메인 트랜잭션에서 생성된 시각',
    MODIFY COLUMN published_at DATETIME(6) NULL COMMENT 'Kafka 발행 성공을 DB에 확정한 시각',
    MODIFY COLUMN last_error VARCHAR(1000) NULL COMMENT '가장 최근 발행 실패 원인',
    MODIFY COLUMN processing_started_at DATETIME(6) NULL COMMENT '워커가 PROCESSING으로 선점한 시각',
    MODIFY COLUMN lease_until DATETIME(6) NULL COMMENT '장애 시 다른 워커가 재선점할 수 있는 시각',
    MODIFY COLUMN claim_token VARCHAR(36) NULL COMMENT '늦은 워커의 갱신을 차단하는 선점 토큰';
