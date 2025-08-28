package com.redcollar.gateway.model;

import lombok.Data;
import java.time.Instant;

@Data
public class TaskRequest {
    private String orderId;
    private String taskType;
    private String imageUrl;
    private Instant timestamp;
}