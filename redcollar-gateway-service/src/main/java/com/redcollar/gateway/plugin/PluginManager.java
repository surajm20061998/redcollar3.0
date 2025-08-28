package com.redcollar.gateway.plugin;

import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.plugin.context.PluginResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
import java.time.Instant;

@Component
public class PluginManager {
    private final List<Plugin> plugins;

    public PluginManager(List<Plugin> plugins) {
        this.plugins = plugins;
    }

    public List<PluginResult> executePlugins(TaskContext context) {
        return plugins.stream()
                .filter(p -> p.supports(context))
                .map(p -> {
                    try {
                        return p.analyze(context);
                    } catch (Exception ex) {
                        return new PluginResult(
                                context.getOrderId(),
                                p.getClass().getSimpleName(),
                                "ERROR",
                                0.0,
                                Instant.now(),
                                "Plugin error: " + ex.getMessage()
                        );
                    }
                })
                .collect(Collectors.toList());
    }

    public PluginResult getLatestResult(String orderId) {
        // TODO: implement lookup from DB or cache
        return null;
    }

    /**
     * Process a task with available plugins and return the first successful result
     * @param context Task context containing order details and image info
     * @return First successful plugin result, or null if no plugins succeed
     */
    public PluginResult processTask(TaskContext context) {
        List<PluginResult> results = executePlugins(context);
        
        // Return the first non-error result, or the first result if all are errors
        return results.stream()
                .filter(result -> !"ERROR".equals(result.getStatus()))
                .findFirst()
                .orElse(results.isEmpty() ? null : results.get(0));
    }
}