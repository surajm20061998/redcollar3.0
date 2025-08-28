package com.redcollar.gateway.controller;

import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.service.IntegrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IntegrationController {
    private final IntegrationService integrationService;

    public IntegrationController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @GetMapping("/status/{orderId}")
    public PluginResult getStatus(@PathVariable String orderId) {
        return integrationService.getLastResult(orderId);
    }
}