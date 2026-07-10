package com.jobqueue.worker.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobqueue.common.enums.JobStatus;
import com.jobqueue.worker.config.WorkerInstance;
import com.jobqueue.worker.model.Job;
import com.jobqueue.worker.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    // Retry 1: 1s, Retry 2: 2s, Retry 3: 4s -> BASE_BACKOFF_MS * 2^(retryCount - 1)
    private static final long BASE_BACKOFF_MS = 1000L;

    private final JobRepository jobRepository;
    private final WorkerInstance workerInstance;
    private final ObjectMapper objectMapper;

    public JobService(JobRepository jobRepository, WorkerInstance workerInstance, ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.workerInstance = workerInstance;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Optional<Job> claimJob(UUID jobId) {
        Optional<Job> claimed = jobRepository.claimJob(jobId);
        claimed.ifPresent(job -> {
            job.setStatus(JobStatus.PROCESSING);
            job.setLockedBy(workerInstance.getWorkerId());
            job.setLockedAt(Instant.now());
            jobRepository.save(job);
            log.info("Worker {} claimed job {}", workerInstance.getWorkerId(), job.getId());
        });
        return claimed;
    }

    @Transactional
    public void completeJob(UUID jobId, Object result) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setStatus(JobStatus.COMPLETED);
            job.setResult(toJson(result));
            job.setLockedBy(null);
            job.setLockedAt(null);
            job.setNextRetryAt(null);
            jobRepository.save(job);
            log.info("Job {} completed", jobId);
        });
    }

    @Transactional
    public void failJob(UUID jobId, String failureReason) {
        jobRepository.findById(jobId).ifPresent(job -> {
            int attempt = job.getRetryCount() + 1;
            job.setRetryCount(attempt);
            job.setFailureReason(failureReason);
            job.setLockedBy(null);
            job.setLockedAt(null);

            if (attempt >= job.getMaxRetries()) {
                job.setStatus(JobStatus.DEAD_LETTER);
                job.setNextRetryAt(null);
                jobRepository.save(job);
                log.warn("Job {} moved to DEAD_LETTER after {} attempts: {}", jobId, attempt, failureReason);
                return;
            }

            long delayMs = BASE_BACKOFF_MS * (1L << (attempt - 1)); // 1s, 2s, 4s
            job.setStatus(JobStatus.QUEUED);
            job.setNextRetryAt(Instant.now().plusMillis(delayMs));
            jobRepository.save(job);
            log.info("Job {} scheduled for retry {}/{} in {}ms", jobId, attempt, job.getMaxRetries(), delayMs);
        });
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid job result", e);
        }
    }
}