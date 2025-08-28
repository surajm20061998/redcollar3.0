package com.redcollar.gateway.controller;

import com.redcollar.gateway.model.DemoResult;
import com.redcollar.gateway.service.DemoImageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/demo")
public class DemoController {
    private final DemoImageService demoImageService;

    public DemoController(DemoImageService demoImageService) {
        this.demoImageService = demoImageService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DemoResult> analyzeImage(@RequestPart("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(demoImageService.analyze(file));
    }
}