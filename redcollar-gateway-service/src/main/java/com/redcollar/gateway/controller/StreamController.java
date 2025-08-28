package com.redcollar.gateway.controller;

import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.service.IntegrationService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/stream")
public class StreamController {
    private final IntegrationService integrationService;

    public StreamController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @GetMapping(value = "/stitch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PluginResult> streamResults() {
        return integrationService.streamResults();
    }
}