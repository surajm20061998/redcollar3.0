package com.redcollar.gateway.plugin.context;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class PluginResult {
    private String orderId;
    private String pluginName;
    private String status;
    private double confidence;
    private Instant processedAt;
    private String remarks;
}