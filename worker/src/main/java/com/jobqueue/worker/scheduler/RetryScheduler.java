package com.jobqueue.worker.scheduler;

import com.jobqueue.common.constants.KafkaTopics;
import com.jobqueue.common.dto.JobEvent;
import com.jobqueue.worker.model.Job;
import com.jobqueue.worker.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class RetryScheduler {

    private static final Logger log = LoggerFactory.getLogger(RetryScheduler.class);

    private final JobRepository jobRepository;
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;

    public RetryScheduler(JobRepository jobRepository, KafkaTemplate<String, JobEvent> kafkaTemplate) {
        this.jobRepository = jobRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 1_000)
    @Transactional
    public void dispatchDueRetries() {
        List<Job> due = jobRepository.findDueRetries();
        if (due.isEmpty())
            return;

        for (Job job : due) {
            job.setNextRetryAt(null);
            jobRepository.save(job);
            kafkaTemplate.send(KafkaTopics.JOB_QUEUE, job.getId().toString(),
                    new JobEvent(job.getId().toString()));
            log.info("Redispatched job {} (attempt {}/{})", job.getId(), job.getRetryCount(), job.getMaxRetries());
        }
    }
}
