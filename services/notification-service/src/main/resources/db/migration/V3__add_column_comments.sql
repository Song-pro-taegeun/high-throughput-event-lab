ALTER TABLE notifications
    MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT COMMENT '알림 테이블의 내부 식별자',
    MODIFY COLUMN event_id VARCHAR(36) NOT NULL COMMENT '알림을 생성하게 한 원본 도메인 이벤트 UUID',
    MODIFY COLUMN member_id BIGINT NULL COMMENT '알림 대상 회원 ID',
    MODIFY COLUMN event_type VARCHAR(100) NOT NULL COMMENT '알림을 유발한 도메인 이벤트 타입',
    MODIFY COLUMN message VARCHAR(500) NOT NULL COMMENT '사용자에게 전달할 알림 본문',
    MODIFY COLUMN created_at DATETIME(6) NOT NULL COMMENT '알림 레코드가 생성된 시각';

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
