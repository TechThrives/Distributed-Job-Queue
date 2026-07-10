package com.jobqueue.worker.scheduler;

import com.jobqueue.common.constants.KafkaTopics;
import com.jobqueue.common.dto.JobEvent;
import com.jobqueue.common.enums.JobStatus;
import com.jobqueue.worker.model.Job;
import com.jobqueue.worker.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class LockReaper {

    private static final Logger log = LoggerFactory.getLogger(LockReaper.class);

    private final JobRepository jobRepository;
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;

    public LockReaper(JobRepository jobRepository, KafkaTemplate<String, JobEvent> kafkaTemplate) {
        this.jobRepository = jobRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 30_000)
    @Transactional
    public void releaseExpiredLocks() {
        Instant timeoutThreshold = Instant.now().minus(Duration.ofMinutes(5));
        List<Job> stuckJobs = jobRepository.findByStatusAndLockedAtBefore(JobStatus.PROCESSING, timeoutThreshold);
        if (stuckJobs.isEmpty())
            return;

        log.info("Found {} stuck jobs, recovering...", stuckJobs.size());
        for (Job job : stuckJobs) {
            job.setRetryCount(job.getRetryCount() + 1);
            job.setLockedBy(null);
            job.setLockedAt(null);
            job.setNextRetryAt(null);

            if (job.getRetryCount() >= job.getMaxRetries()) {
                job.setStatus(JobStatus.DEAD_LETTER);
                job.setFailureReason("Exceeded max retries after lock timeout (worker likely crashed)");
                jobRepository.save(job);
                log.warn("Job {} moved to DEAD_LETTER after {} attempts", job.getId(), job.getRetryCount());
            } else {
                job.setStatus(JobStatus.QUEUED);
                jobRepository.save(job);
                kafkaTemplate.send(KafkaTopics.JOB_QUEUE, job.getId().toString(),
                        new JobEvent(job.getId().toString()));
                log.info("Recovered job {}: reset to QUEUED (attempt {})", job.getId(), job.getRetryCount());
            }
        }
    }
}