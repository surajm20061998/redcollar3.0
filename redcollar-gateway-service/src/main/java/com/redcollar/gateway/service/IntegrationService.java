package com.redcollar.gateway.service;

import com.redcollar.gateway.messaging.ResponsePublisher;
import com.redcollar.gateway.plugin.PluginManager;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.plugin.context.TaskContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.List;

@Service
public class IntegrationService {
    private final PluginManager pluginManager;
    private final ResponsePublisher responsePublisher;
    private final Sinks.Many<PluginResult> sink = Sinks.many().multicast().onBackpressureBuffer();

    public IntegrationService(PluginManager pluginManager, ResponsePublisher responsePublisher) {
        this.pluginManager = pluginManager;
        this.responsePublisher = responsePublisher;
    }

    public void processTask(TaskContext context) {
        System.out.println("Processing task for orderId: " + context.getOrderId() + ", taskType: " + context.getTaskType());
        
        List<PluginResult> results = pluginManager.executePlugins(context);
        System.out.println("Executed " + results.size() + " plugins for orderId: " + context.getOrderId());
        
        results.forEach(result -> {
            System.out.println("Publishing result: " + result.getOrderId() + " - " + result.getPluginName() + " - " + result.getStatus());
            sink.tryEmitNext(result);
            responsePublisher.publish(result);
        });
    }

    public Flux<PluginResult> streamResults() {
        return sink.asFlux();
    }

    public PluginResult getLastResult(String orderId) {
        // TODO: implement lookup from DB or cache
        return null;
    }
}