// Plugin Framework
// This code defines a plugin interface and its implementation for a gateway service.
package com.redcollar.gateway.plugin;


import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.plugin.context.PluginResult;

public interface Plugin {
    boolean supports(TaskContext context);
    PluginResult analyze(TaskContext context);
}