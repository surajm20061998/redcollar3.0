package com.redcollar.gateway.plugin.analytics;

import com.redcollar.gateway.plugin.Plugin;
import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.plugin.context.PluginResult;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DefectTrendPlugin implements Plugin {
    @Override
    public boolean supports(TaskContext context) {
        return "TREND_ANALYTICS".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        return new PluginResult(
                context.getOrderId(),
                "DefectTrendPlugin",
                "N/A",
                0.0,
                Instant.now(),
                "Not implemented"
        );
    }
}