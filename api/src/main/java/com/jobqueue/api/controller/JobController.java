package com.jobqueue.api.controller;

import com.jobqueue.api.dto.JobRequest;
import com.jobqueue.api.dto.JobResponse;
import com.jobqueue.api.dto.PagedResponse;
import com.jobqueue.api.dto.Response;
import com.jobqueue.api.exception.NotFoundException;
import com.jobqueue.api.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<Response<JobResponse>> createJob(@Valid @RequestBody JobRequest request) {
        JobResponse job = jobService.createJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.success(job));
    }

    @GetMapping
    public ResponseEntity<Response<PagedResponse<JobResponse>>> listJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<JobResponse> jobs = jobService.listJobs(page, size);
        return ResponseEntity.ok(Response.success(jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response<JobResponse>> getJob(@PathVariable UUID id) {
        JobResponse job = jobService.getJob(id)
                .orElseThrow(() -> new NotFoundException("Job not found with id: " + id));
        return ResponseEntity.ok(Response.success(job));
    }
}
