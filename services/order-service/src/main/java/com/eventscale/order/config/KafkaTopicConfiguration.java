package com.eventscale.order.config;

import com.eventscale.common.event.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    KafkaAdmin.NewTopics orderTopics() {
        return new KafkaAdmin.NewTopics(
                topic(EventTopics.ORDER_PLACED),
                topic(EventTopics.ORDER_CONFIRMED),
                topic(EventTopics.ORDER_REJECTED),
                topic(EventTopics.INVENTORY_RESERVED + EventTopics.DLT_SUFFIX),
                topic(EventTopics.INVENTORY_REJECTED + EventTopics.DLT_SUFFIX)
        );
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(6).replicas(3)
                .config("min.insync.replicas", "2").build();
    }
}
