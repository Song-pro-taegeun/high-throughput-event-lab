package com.eventscale.product.config;

import com.eventscale.common.event.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    KafkaAdmin.NewTopics productTopics() {
        return new KafkaAdmin.NewTopics(
                topic(EventTopics.PRODUCT_CREATED),
                topic(EventTopics.INVENTORY_RESERVED),
                topic(EventTopics.INVENTORY_REJECTED),
                topic(EventTopics.ORDER_PLACED + EventTopics.DLT_SUFFIX)
        );
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(6).replicas(3)
                .config("min.insync.replicas", "2").build();
    }
}
