CREATE TABLE dead_letter_event (
    id BIGINT NOT NULL AUTO_INCREMENT,
    dlt_topic VARCHAR(255) NOT NULL,
    original_topic VARCHAR(255) NOT NULL,
    partition_id INT NOT NULL,
    offset_value BIGINT NOT NULL,
    event_key VARCHAR(255) NULL,
    payload LONGTEXT NULL,
    exception_class VARCHAR(500) NULL,
    exception_message VARCHAR(1000) NULL,
    received_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_dead_letter_record (dlt_topic, partition_id, offset_value),
    KEY idx_dead_letter_received (received_at)
) ENGINE=InnoDB;
