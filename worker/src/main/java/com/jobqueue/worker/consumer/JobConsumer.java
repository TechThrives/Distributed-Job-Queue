package com.jobqueue.worker.consumer;

import com.jobqueue.common.constants.KafkaTopics;
import com.jobqueue.common.dto.JobEvent;
import com.jobqueue.worker.model.Job;
import com.jobqueue.worker.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(JobConsumer.class);
    private final JobService jobService;

    public JobConsumer(JobService jobService) {
        this.jobService = jobService;
    }

    @KafkaListener(topics = KafkaTopics.JOB_QUEUE, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(@Payload JobEvent event) {
        UUID jobId = UUID.fromString(event.jobId());
        log.info("Received job event for job {}", jobId);

        Optional<Job> claimed = jobService.claimJob(jobId);
        if (claimed.isEmpty()) {
            log.info("Job {} already claimed or not queued, skipping", jobId);
            return;
        }

        Job job = claimed.get();
        try {
            process(job);
            jobService.completeJob(jobId, Map.of("status", true, "message", "Job completed successfully"));
            log.info("Job {} processed successfully", jobId);
        } catch (Exception e) {
            log.error("Failed to process job {}", jobId, e);
            jobService.failJob(jobId, e.getMessage());
        }
    }

    private void process(Job job) {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Processing interrupted", e);
        }
    }
}