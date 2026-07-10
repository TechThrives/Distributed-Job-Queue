package com.jobqueue.api.kafka;

import com.jobqueue.common.constants.KafkaTopics;
import com.jobqueue.common.dto.JobEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class JobProducer {

    private static final Logger log = LoggerFactory.getLogger(JobProducer.class);
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;

    public JobProducer(KafkaTemplate<String, JobEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendJob(JobEvent event) {
        log.info("Publishing job event: {}", event);
        kafkaTemplate.send(KafkaTopics.JOB_QUEUE, event.jobId(), event);
    }
}
