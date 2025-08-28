package com.redcollar.manuf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.redcollar.repositories") // ✅ Ensure repositories are scanned
@EntityScan(basePackages = "com.redcollar.model") // ✅ Forces Spring Boot to scan for JPA entities
public class ManufApplication {
    public static void main(String[] args) {
        SpringApplication.run(ManufApplication.class, args);
    }

}