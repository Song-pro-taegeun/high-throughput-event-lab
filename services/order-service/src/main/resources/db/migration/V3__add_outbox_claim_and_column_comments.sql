ALTER TABLE outbox_event
    ADD COLUMN processing_started_at DATETIME(6) NULL AFTER last_error,
    ADD COLUMN lease_until DATETIME(6) NULL AFTER processing_started_at,
    ADD COLUMN claim_token VARCHAR(36) NULL AFTER lease_until,
    ADD KEY idx_outbox_processing (status, lease_until, id);

ALTER TABLE orders
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT '주문 테이블의 내부 식별자이자 주문 번호',
    MODIFY COLUMN member_id BIGINT NOT NULL COMMENT '주문을 생성한 회원 ID',
    MODIFY COLUMN status VARCHAR(30) NOT NULL COMMENT 'PENDING CONFIRMED REJECTED 주문 처리 상태',
    MODIFY COLUMN rejection_reason VARCHAR(500) NULL COMMENT '재고 부족 등 주문 거절 원인',
    MODIFY COLUMN total_amount DECIMAL(19, 2) NOT NULL COMMENT '주문 라인 단가와 수량을 합산한 총액',
    MODIFY COLUMN created_at DATETIME(6) NOT NULL COMMENT '주문이 생성된 시각';

ALTER TABLE order_lines
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT '주문 상품 행의 내부 식별자',
    MODIFY COLUMN order_id BIGINT NOT NULL COMMENT '상품 행을 소유하는 주문 ID',
    MODIFY COLUMN product_id BIGINT NOT NULL COMMENT '상품 서비스에서 관리하는 상품 ID',
    MODIFY COLUMN product_name VARCHAR(200) NOT NULL COMMENT '주문 생성 시점의 상품 이름 스냅샷',
    MODIFY COLUMN unit_price DECIMAL(19, 2) NOT NULL COMMENT '주문 생성 시점의 상품 단가 스냅샷',
    MODIFY COLUMN quantity INT NOT NULL COMMENT '주문한 상품 수량';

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
