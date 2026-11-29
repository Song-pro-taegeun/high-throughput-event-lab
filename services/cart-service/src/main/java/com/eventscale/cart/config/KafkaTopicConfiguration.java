package com.eventscale.cart.config;

import com.eventscale.common.event.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    KafkaAdmin.NewTopics cartTopics() {
        return new KafkaAdmin.NewTopics(
                topic(EventTopics.CART_ITEM_ADDED),
                topic(EventTopics.ORDER_CONFIRMED + EventTopics.DLT_SUFFIX)
        );
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(6).replicas(3)
                .config("min.insync.replicas", "2").build();
    }
}
