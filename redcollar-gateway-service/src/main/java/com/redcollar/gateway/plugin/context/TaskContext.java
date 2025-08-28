package com.redcollar.gateway.plugin.context;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class TaskContext {
    private String orderId;
    private String taskType;
    private String imageUrl;
    private Instant timestamp;
}