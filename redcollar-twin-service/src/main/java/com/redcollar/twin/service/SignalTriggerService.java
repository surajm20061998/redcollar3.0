package com.redcollar.twin.service;

import java.util.HashMap;
import java.util.Map;

import org.jbpm.services.api.ProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;

import com.redcollar.model.ProcessMapping;
import com.redcollar.repositories.ProcessMappingRepository;

@Service
public class SignalTriggerService {
    private static final Logger logger = LoggerFactory.getLogger(SignalTriggerService.class);

    @Autowired
    private ProcessMappingRepository processMappingRepository;

    @Autowired
    private ProcessService processService;

    private static final Map<String, String> SIGNAL_MAP = new HashMap<>();
    static {
        SIGNAL_MAP.put("sampling done", "samplingSignal");
        SIGNAL_MAP.put("laying done", "layingSignal");
        SIGNAL_MAP.put("marking done", "markingSignal");
        SIGNAL_MAP.put("cutting done", "cuttingSignal");
        SIGNAL_MAP.put("stitching done", "stitchingSignal");
        SIGNAL_MAP.put("checking done", "checkingSignal");
        SIGNAL_MAP.put("checking need to be done by twin", "checkingSignal");
        SIGNAL_MAP.put("pressing done", "pressingSignal");
        SIGNAL_MAP.put("packaging done", "packagingSignal");
        SIGNAL_MAP.put("shipping done", "shippingSignal");
    }

    public void triggerSignalForTask(String message, Long manufProcessId) {
        try {
            MDC.put("message", message);
            if (manufProcessId != null) {
                MDC.put("manufProcessId", String.valueOf(manufProcessId));
            }
            String signalName = SIGNAL_MAP.get(message);
            if (signalName == null) {
                logger.warn("No signal mapping found for message '{}'", message);
                return;
            }

            ProcessMapping mapping = processMappingRepository.findByManufProcessId(manufProcessId)
                .orElseThrow(() -> new RuntimeException("ProcessMapping not found for processId " + manufProcessId));

            Long twinProcessId = mapping.getTwinProcessId();
            if (twinProcessId != null) {
                MDC.put("twinProcessId", String.valueOf(twinProcessId));
            }
            logger.info("Triggering '{}' for Twin Process ID={}", signalName, twinProcessId);
            processService.signalProcessInstance(twinProcessId, signalName, null);
        } finally {
            MDC.clear();
        }
    }

}
