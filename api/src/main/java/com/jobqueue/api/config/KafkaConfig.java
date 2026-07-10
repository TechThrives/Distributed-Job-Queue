package com.jobqueue.api.config;

import com.jobqueue.common.constants.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Value("${jobqueue.kafka.partitions:1}")
    private int partitions;

    @Value("${jobqueue.kafka.replication-factor:1}")
    private short replicationFactor;

    @Bean
    public NewTopic jobQueueTopic() {
        return new NewTopic(KafkaTopics.JOB_QUEUE, partitions, replicationFactor);
    }

}
