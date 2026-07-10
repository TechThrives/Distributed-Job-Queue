package com.jobqueue.worker.repository;

import com.jobqueue.common.enums.JobStatus;
import com.jobqueue.worker.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {

    List<Job> findByStatusAndLockedAtBefore(JobStatus status, Instant threshold);

    @Query(value = """
                SELECT * FROM job
                WHERE id = :jobId AND status = 'QUEUED'
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Job> claimJob(@Param("jobId") UUID jobId);

    @Query(value = """
                SELECT * FROM job
                WHERE status = 'QUEUED' AND next_retry_at IS NOT NULL AND next_retry_at <= now()
                ORDER BY next_retry_at
                LIMIT 50
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Job> findDueRetries();
}