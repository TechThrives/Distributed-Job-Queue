package com.jobqueue.worker.config;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class WorkerInstance {

    private final String workerId = "worker-" + UUID.randomUUID().toString().substring(0, 8);

    public String getWorkerId() {
        return workerId;
    }
}
