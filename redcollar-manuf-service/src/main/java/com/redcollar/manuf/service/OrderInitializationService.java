package com.redcollar.manuf.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.jbpm.services.api.ProcessService;
import org.jbpm.services.api.RuntimeDataService;
import org.jbpm.services.api.model.UserTaskInstanceDesc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.messaging.RabbitMQProducer;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.model.User;
import com.redcollar.repositories.OrderRepository;
import com.redcollar.repositories.UserRepository;

@Service
public class OrderInitializationService {
    private static final Logger logger = LoggerFactory.getLogger(OrderInitializationService.class);
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    @Autowired
    private RuntimeDataService runtimeDataService;

    @Autowired
    private ProcessService processService;

    private final String deploymentId = "redcollar-manuf-kjar-1.0.0-SNAPSHOT";

    private final String processId = "RedCollar.Manuf";

    public void validateAndNotifyTwin(ProjectVerification projectVerification) throws Exception {
        Map<String, String> prevMdc = org.slf4j.MDC.getCopyOfContextMap();
        try {
            org.slf4j.MDC.put("stage", OrderStage.ORDER_MANAGEMENT_INITIALIZATION.name());
            logger.info("Start OrderInitialization quantity={} color={} status={} customerEmail={}", projectVerification.getQuantity(), projectVerification.getColor(), projectVerification.getOrderStatus(), (projectVerification.getCustomer() != null ? projectVerification.getCustomer().getEmail() : null));
            User customer = projectVerification.getCustomer();
            
            // Find or create user
            User user = userRepository.findByEmail(customer.getEmail())
                    .orElseGet(() -> userRepository.save(new User(customer.getName(), customer.getEmail(), customer.getAddress())));

            // Create new Order
            Order order = new Order();
            order.setOrderNumber(UUID.randomUUID().toString().substring(0, 10));
            order.setQuantity(projectVerification.getQuantity());
            order.setColor(projectVerification.getColor());
            order.setSizeInternational(projectVerification.getSizeInternational());
            order.setSizeUS(projectVerification.getSizeUS());
            order.setSizeEuro(projectVerification.getSizeEuro());
            order.setSizeChest(projectVerification.getSizeChest());
            order.setSizeCoatLength(projectVerification.getSizeCoatLength());
            order.setSizeSleeve(projectVerification.getSizeSleeve());
            order.setSizeArm(projectVerification.getSizeArm());
            order.setSizeShoulders(projectVerification.getSizeShoulders());
            order.setSizeWaist(projectVerification.getSizeWaist());
            order.setSizeHips(projectVerification.getSizeHips());
            order.setSizeInseamLength(projectVerification.getSizeInseamLength());
            order.setSizeOutseamLength(projectVerification.getSizeOutseamLength());
            order.setOrderStatusMessage("Order received");
            order.setOrderStatus(projectVerification.getOrderStatus());
            order.setCurrentStage(OrderStage.ORDER_MANAGEMENT_INITIALIZATION);
            // logger.info("Resolved orderStatus: " + order.getOrderStatus());
            order.setCustomer(user);
            orderRepository.save(order);
            org.slf4j.MDC.put("orderId", String.valueOf(order.getId()));

            if (projectVerification.getQuantity() <= 0 || "cancelled".equalsIgnoreCase(projectVerification.getOrderStatus())) {
                logger.warn("Invalid order data, skipping process start. Order ID: {}", projectVerification.getOrderId());
            }

            // JBPM process params
            Map<String, Object> params = new HashMap<>();
            params.put("orderId", order.getId());
            params.put("quantity", order.getQuantity());
            params.put("color", order.getColor());
            params.put("sizeInternational", order.getSizeInternational());
            params.put("sizeUS", order.getSizeUS());
            params.put("sizeEuro", order.getSizeEuro());
            params.put("sizeChest", order.getSizeChest());
            params.put("sizeCoatLength", order.getSizeCoatLength());
            params.put("sizeSleeve", order.getSizeSleeve());
            params.put("sizeArm", order.getSizeArm());
            params.put("sizeShoulders", order.getSizeShoulders());
            params.put("sizeWaist", order.getSizeWaist());
            params.put("sizeHips", order.getSizeHips());
            params.put("sizeInseamLength", order.getSizeInseamLength());
            params.put("sizeOutseamLength", order.getSizeOutseamLength());
            params.put("orderStatus", order.getOrderStatus().toString());
            params.put("customerName", user.getName());
            params.put("customerEmail", user.getEmail());
            params.put("customerAddress", user.getAddress());
            
            Long processInstanceId = processService.startProcess(deploymentId, processId, params);
            org.slf4j.MDC.put("manufProcessId", String.valueOf(processInstanceId));
            Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Order Mgmt Initialization");
            UserTaskInstanceDesc task = runtimeDataService.getTaskById(taskId);
            
            logger.info("Assigned to {}", task.getActualOwner());
            logger.info("Task createdBy {}", task.getCreatedBy());

            order.setProcessId(processInstanceId);
            orderRepository.save(order);
            params.put("processId", processInstanceId);
            processUtility.completeTask(taskId, "CustomerOne", params);
            logger.info("Started JBPM process instance: {}", processInstanceId);
        } finally {
            if (prevMdc != null) { org.slf4j.MDC.setContextMap(prevMdc); } else { org.slf4j.MDC.clear(); }
        }
    }
}
