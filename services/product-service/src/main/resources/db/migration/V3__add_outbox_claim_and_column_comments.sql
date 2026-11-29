ALTER TABLE outbox_event
    ADD COLUMN processing_started_at DATETIME(6) NULL AFTER last_error,
    ADD COLUMN lease_until DATETIME(6) NULL AFTER processing_started_at,
    ADD COLUMN claim_token VARCHAR(36) NULL AFTER lease_until,
    ADD KEY idx_outbox_processing (status, lease_until, id);

ALTER TABLE products
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT '상품 테이블의 내부 식별자',
    MODIFY COLUMN name VARCHAR(200) NOT NULL COMMENT '조회와 주문 스냅샷에 노출되는 상품 이름',
    MODIFY COLUMN price DECIMAL(19, 2) NOT NULL COMMENT '현재 상품 판매 단가',
    MODIFY COLUMN stock BIGINT NOT NULL COMMENT '현재 주문 가능한 재고 수량',
    MODIFY COLUMN version BIGINT NOT NULL DEFAULT 0 COMMENT '유실 갱신 감지를 위한 JPA 낙관적 락 버전',
    MODIFY COLUMN created_at DATETIME(6) NOT NULL COMMENT '상품이 최초 등록된 시각',
    MODIFY COLUMN updated_at DATETIME(6) NOT NULL COMMENT '상품 상태가 마지막으로 변경된 시각';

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

ALTER TABLE processed_event
    MODIFY COLUMN event_id VARCHAR(36) NOT NULL COMMENT '생산 서비스가 부여한 전역 이벤트 UUID',
    MODIFY COLUMN consumer_name VARCHAR(100) NOT NULL COMMENT '이벤트를 독립적으로 처리하는 논리 컨슈머 이름',
    MODIFY COLUMN processed_at DATETIME(6) NOT NULL COMMENT '컨슈머가 이벤트 처리를 최초로 시작한 시각';

ALTER TABLE dead_letter_event
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'DLT 보관 레코드 내부 식별자',
    MODIFY COLUMN dlt_topic VARCHAR(255) NOT NULL COMMENT '메시지가 최종 적재된 Dead Letter Topic',
    MODIFY COLUMN original_topic VARCHAR(255) NOT NULL COMMENT '처리에 실패한 원본 Kafka 토픽',
    MODIFY COLUMN partition_id INT NOT NULL COMMENT 'DLT 레코드의 Kafka 파티션 번호',
    MODIFY COLUMN offset_value BIGINT NOT NULL COMMENT 'DLT 파티션 내 Kafka offset',
    MODIFY COLUMN event_key VARCHAR(255) NULL COMMENT '실패한 원본 이벤트의 Kafka 메시지 키',
    MODIFY COLUMN payload LONGTEXT NULL COMMENT '실패한 원본 이벤트의 JSON payload',
    MODIFY COLUMN exception_class VARCHAR(500) NULL COMMENT '실패 예외의 fully-qualified class name',
    MODIFY COLUMN exception_message VARCHAR(1000) NULL COMMENT '운영 확인용 예외 메시지',
    MODIFY COLUMN received_at DATETIME(6) NOT NULL COMMENT 'DLT 저장 컨슈머가 DB에 수신한 시각';
