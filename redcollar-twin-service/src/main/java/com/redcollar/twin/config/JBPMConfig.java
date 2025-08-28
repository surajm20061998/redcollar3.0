package com.redcollar.twin.config;

import org.jbpm.runtime.manager.impl.RuntimeEnvironmentBuilder;
import org.jbpm.runtime.manager.impl.RuntimeManagerFactoryImpl;
import org.jbpm.springboot.services.SpringRegisterableItemsFactory;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.manager.RegisterableItemsFactory;
import org.kie.api.runtime.manager.RuntimeEngine;
import org.kie.api.runtime.manager.RuntimeEnvironment;
import org.kie.api.runtime.manager.RuntimeManager;
import org.kie.api.runtime.process.WorkItemHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class JBPMConfig {
    @Bean
    public KieContainer kieContainer() {
        return KieServices.get().getKieClasspathContainer();
    }

    @Bean
    public RuntimeManager runtimeManager(KieContainer kieContainer) {
        RuntimeEnvironment environment = RuntimeEnvironmentBuilder.Factory.get()
            .newEmptyBuilder()
            .knowledgeBase(kieContainer.getKieBase())
            .get();

        return new RuntimeManagerFactoryImpl().newSingletonRuntimeManager(environment, "defaultKieSession");
    }
    @Bean
    public RegisterableItemsFactory registerableItemsFactory(ApplicationContext context) {
        KieContainer kieContainer = KieServices.get().getKieClasspathContainer();

        return new SpringRegisterableItemsFactory(context, kieContainer, "defaultKieSession") {
            @Override
            public Map<String, WorkItemHandler> getWorkItemHandlers(RuntimeEngine runtime) {
                Map<String, WorkItemHandler> handlers = new HashMap<>();
                handlers.put("OrderMgmtInitializationTwin", context.getBean("OrderMgmtInitializationTwin", WorkItemHandler.class));
                return handlers;
            }
        };
    }
}
