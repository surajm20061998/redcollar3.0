package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.tools.ant.Project;
import org.jbpm.services.api.ProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProcessResponse;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class CheckingCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(CheckingCompletionService.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private ProcessService processService;
    
    public void completeCheckingOrderTask(ProjectVerification verification, boolean inspectionPassed) throws Exception {
        Map<String, String> prevMdc = MDC.getCopyOfContextMap();
        try {
            if (verification.getOrderId() != null) MDC.put("orderId", String.valueOf(verification.getOrderId()));
            if (verification.getProcessId() != null) MDC.put("manufProcessId", String.valueOf(verification.getProcessId()));
            MDC.put("stage", OrderStage.CHECKING.name());
            logger.info("Start completeCheckingOrderTask orderId={}, processInstanceId={}, inspectionPassed={}", verification.getOrderId(), verification.getProcessId(), inspectionPassed);
            Long processInstanceId = verification.getProcessId();
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Checking");

            Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
            if (!optionalOrder.isPresent()) {
                logger.warn("Order not found for orderId={} in completeCheckingOrderTask", verification.getOrderId());
                throw new RuntimeException("Order not found: " + verification.getOrderId());
            }

            Map<String, Object> params = new HashMap<>();
            params.put("orderId", verification.getOrderId());
            params.put("orderStatus", "checking completed");
            params.put("qualityCheckPassed", inspectionPassed);

            if(inspectionPassed) {
                logger.info("The order passed the check.");
            } else {
                logger.info("The order failed the check.");
            }

            logger.info("Checking result for orderId={}, processInstanceId={}, result={}", verification.getOrderId(), processInstanceId, (inspectionPassed ? "PASS" : "FAIL"));

            Order order = optionalOrder.get();
            
            String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
            logger.debug("Prepared portal payload for orderId={}, bytes={}", order.getId(), (jsonPayload != null ? jsonPayload.length() : 0));
            logger.info("Sending json payload to the portal: {}", jsonPayload);

            order.setOrderStatusMessage("Checked: " + (inspectionPassed ? "Passed" : "Failed - Returned to Stitching"));
            order.setOrderStatus("Checked: " + (inspectionPassed ? "Passed" : "Failed - Returned to Stitching"));
            orderRepository.save(order);

            processService.setProcessVariable(processInstanceId, "qualityChecked", true);
            processUtility.completeTask(taskId, "QualityInspectorOne", params);
            logger.info("Completed completeCheckingOrderTask orderId={}, processInstanceId={}, qualityChecked=true", verification.getOrderId(), processInstanceId);
            logger.info("Checking completed on the manuf side!");
        } finally {
            if (prevMdc != null) { MDC.setContextMap(prevMdc); } else { MDC.clear(); }
        }
    }
}
