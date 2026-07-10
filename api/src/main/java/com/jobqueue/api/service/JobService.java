package com.jobqueue.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobqueue.api.dto.JobRequest;
import com.jobqueue.api.dto.JobResponse;
import com.jobqueue.api.dto.PagedResponse;
import com.jobqueue.api.kafka.JobProducer;
import com.jobqueue.api.model.Job;
import com.jobqueue.api.repository.JobRepository;
import com.jobqueue.common.dto.JobEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    private final JobRepository jobRepository;
    private final JobProducer jobProducer;
    private final ObjectMapper objectMapper;

    public JobService(JobRepository jobRepository, JobProducer jobProducer, ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.jobProducer = jobProducer;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public JobResponse createJob(JobRequest request) {
        Job job = new Job();
        job.setJobType(request.getJobType());
        job.setPayload(toJson(request.getPayload()));
        job = jobRepository.save(job);

        jobProducer.sendJob(new JobEvent(job.getId().toString()));
        log.info("Created job {} with status {}", job.getId(), job.getStatus());
        return toResponse(job);
    }

    @Transactional(readOnly = true)
    public PagedResponse<JobResponse> listJobs(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<JobResponse> jobPage = jobRepository.findAll(pageRequest).map(this::toResponse);
        return PagedResponse.of(jobPage);
    }

    @Transactional(readOnly = true)
    public Optional<JobResponse> getJob(UUID id) {
        return jobRepository.findById(id).map(this::toResponse);
    }

    private JobResponse toResponse(Job job) {
        JobResponse res = new JobResponse();
        res.setId(job.getId());
        res.setJobType(job.getJobType());
        res.setStatus(job.getStatus());
        res.setRetryCount(job.getRetryCount());
        res.setMaxRetries(job.getMaxRetries());
        res.setPayload(fromJson(job.getPayload()));
        res.setResult(fromJson(job.getResult()));
        res.setFailureReason(job.getFailureReason());
        res.setCreatedAt(job.getCreatedAt());
        res.setUpdatedAt(job.getUpdatedAt());
        return res;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid job payload", e);
        }
    }

    private Object fromJson(String json) {
        if (json == null || json.isBlank())
            return null;
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException e) {
            return json;
        }
    }
}