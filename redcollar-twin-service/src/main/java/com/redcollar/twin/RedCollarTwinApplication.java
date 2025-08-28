package com.redcollar.twin;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.kie.api.runtime.process.WorkItemHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// import com.redcollar.twin.service.handlers.OrderMgmtInitializationTwinHandler;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.redcollar.repositories") 
@EntityScan(basePackages = "com.redcollar.model") 
public class RedCollarTwinApplication {

    public static void main(String[] args) {
        System.setProperty("kie.server.startup.strategy", "LocalContainersStartupStrategy");
        SpringApplication.run(RedCollarTwinApplication.class, args);
    }
}