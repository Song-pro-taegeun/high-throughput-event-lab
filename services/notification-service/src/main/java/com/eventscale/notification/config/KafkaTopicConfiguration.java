package com.eventscale.notification.config;

import com.eventscale.common.event.EventTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    KafkaAdmin.NewTopics notificationDltTopics() {
        return new KafkaAdmin.NewTopics(
                topic(EventTopics.MEMBER_REGISTERED + EventTopics.DLT_SUFFIX),
                topic(EventTopics.ORDER_CONFIRMED + EventTopics.DLT_SUFFIX),
                topic(EventTopics.ORDER_REJECTED + EventTopics.DLT_SUFFIX)
        );
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(6).replicas(3)
                .config("min.insync.replicas", "2").build();
    }
}
