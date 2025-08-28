package com.redcollar.twin.service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.jbpm.services.api.ProcessService;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TwinController {
    @Autowired
    private ProcessService processService;

    @GetMapping("/runtwinprocess")
    public ResponseEntity<String> runTwinProcess() throws Exception {

        Long processInstanceId = processService.startProcess("redcollar-twin-kjar-1.0.0-SNAPSHOT",
                "redcollar-twin-kjar.twintest");

        return ResponseEntity.status(HttpStatus.CREATED).body("Task completed!");
    }
}
