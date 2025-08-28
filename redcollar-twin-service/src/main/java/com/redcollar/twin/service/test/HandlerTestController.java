package com.redcollar.twin.service.test;
import java.util.Set;

import org.kie.api.runtime.manager.RegisterableItemsFactory;
import org.kie.api.runtime.manager.RuntimeEngine;
import org.kie.api.runtime.manager.RuntimeManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class HandlerTestController {

    @Autowired
    private RegisterableItemsFactory registerableItemsFactory;

    @Autowired
    private RuntimeManager runtimeManager;

    @GetMapping("/health")
    public String healthCheck() {
        return "Heart is beating!";
    }

    @GetMapping("/handlers")
    public Set<String> testHandlers() {
        RuntimeEngine engine = runtimeManager.getRuntimeEngine(null);
        return registerableItemsFactory.getWorkItemHandlers(engine).keySet();
    }
}
