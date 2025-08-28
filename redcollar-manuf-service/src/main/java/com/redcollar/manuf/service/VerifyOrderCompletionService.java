package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class VerifyOrderCompletionService {

    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    public void completeVerifyOrderTask(ProjectVerification verification, Boolean isValid) throws Exception {
        Long processInstanceId = verification.getProcessId();
        Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Verify Order Details");

        Optional<Order> optionalOrder = orderRepository.findById(verification.getOrderId());
        if (!optionalOrder.isPresent()) {
            throw new RuntimeException("Order not found: " + verification.getOrderId());
        }
        
        Order order = optionalOrder.get();

        String jsonPayload = SentToPortal.buildJson(order, "Verified Order Details");
        logger.info("Sending json payload to the portal: {}", jsonPayload);

        Map<String, Object> params = new HashMap<>();
        params.put("orderId", order.getId());
        params.put("isOrderValid", isValid);
        params.put("orderDetailsVerified", isValid);
        
        if (isValid) {
            params.put("orderStatus", "order verified");
            logger.info("Verification sucessfully been completed in manuf!");
        } else {
            params.put("orderStatus", "order verification failed");
            logger.info("Verification failed in manuf!");
        }
        processUtility.completeTask(taskId, "OrderVerifierOne", params);
    }
}
