package com.eventscale.notification.dlt;

import com.eventscale.common.event.EventTopics;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DeadLetterEventListener {
    private final DeadLetterEventRepository deadLetterEventRepository;

    @KafkaListener(
            topics = {
                    EventTopics.MEMBER_REGISTERED + EventTopics.DLT_SUFFIX,
                    EventTopics.ORDER_CONFIRMED + EventTopics.DLT_SUFFIX,
                    EventTopics.ORDER_REJECTED + EventTopics.DLT_SUFFIX
            },
            groupId = "notification-service-dlt-store",
            containerFactory = "dltKafkaListenerContainerFactory"
    )
    @Transactional
    public void save(ConsumerRecord<String, String> record) {
        deadLetterEventRepository.insertIfAbsent(
                record.topic(), originalTopic(record.topic()), record.partition(), record.offset(),
                record.key(), record.value(), header(record, "exception-fqcn", 500),
                header(record, "exception-message", 1_000)
        );
    }

    private String originalTopic(String dltTopic) {
        return dltTopic.endsWith(EventTopics.DLT_SUFFIX)
                ? dltTopic.substring(0, dltTopic.length() - EventTopics.DLT_SUFFIX.length())
                : dltTopic;
    }

    private String header(ConsumerRecord<?, ?> record, String suffix, int maxLength) {
        String value = null;
        for (Header header : record.headers()) {
            if (header.key().endsWith(suffix) && header.value() != null) {
                value = new String(header.value(), StandardCharsets.UTF_8);
            }
        }
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
