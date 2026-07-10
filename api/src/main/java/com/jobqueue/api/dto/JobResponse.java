package com.jobqueue.api.dto;

import com.jobqueue.common.enums.JobStatus;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class JobResponse {
    private UUID id;
    private String jobType;
    private JobStatus status;
    private int retryCount;
    private int maxRetries;
    private Object payload;
    private Object result;
    private String failureReason;
    private Instant createdAt;
    private Instant updatedAt;
}
