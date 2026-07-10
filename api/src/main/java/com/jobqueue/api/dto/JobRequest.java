package com.jobqueue.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

import java.util.Map;

@Data
public class JobRequest {
    @NotBlank(message = "jobType is required")
    private String jobType;

    @NotNull(message = "payload is required")
    private Map<String, Object> payload;
}
