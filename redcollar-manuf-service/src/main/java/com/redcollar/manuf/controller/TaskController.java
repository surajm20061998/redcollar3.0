package com.redcollar.manuf.controller;

import org.jbpm.services.api.ProcessService;
import org.jbpm.services.api.RuntimeDataService;
import org.jbpm.services.api.UserTaskService;
import org.jbpm.services.api.model.UserTaskInstanceDesc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.messaging.RabbitMQProducer;
import com.redcollar.manuf.service.CheckingNotifyTwinService;
import com.redcollar.manuf.service.DeleteOrderService;
import com.redcollar.manuf.service.EditOrderService;
import com.redcollar.manuf.service.NotifyTwinService;
import com.redcollar.manuf.service.OrderInitializationService;
import com.redcollar.manuf.service.OrderValidationService;
import com.redcollar.manuf.service.StitchingNotifyTwinService;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.repositories.*;
import com.redcollar.model.*;
import org.springframework.http.HttpStatus;

import java.util.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private static final Logger logger = LoggerFactory.getLogger(ManufApplication.class);

    @Autowired
    private ProcessUtility processUtility;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderValidationService orderValidationService;
    @Autowired
    private OrderInitializationService orderInitializationService;
    @Autowired
    private EditOrderService editOrderService;
    @Autowired
    private NotifyTwinService orderGeneralService;
    @Autowired
    private CheckingNotifyTwinService checkingNotifyTwinService;
    @Autowired
    private StitchingNotifyTwinService stitchingNotifyTwinService;
    @Autowired
    private DeleteOrderService deleteOrderService;

    @GetMapping("/health")
    public String hello() {
        return "Heart is beating!";
    }

    @PostMapping("/init-order/complete")
    public ResponseEntity<String> initOrderAndStartProcess(@RequestBody ProjectVerification projectVerification) {
        try {
            orderInitializationService.validateAndNotifyTwin(projectVerification);
            return ResponseEntity.ok("Order initialized and process started.");

        } catch (Exception e) {
            logger.error("Error initializing order and starting process", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to initialize order");
        }
    }

    @PostMapping("/verify-order/complete")
    public ResponseEntity<?> completeVerifyOrderTask(@RequestBody ProjectVerification projectVerification) throws Exception {
        try {
            orderValidationService.validateAndNotifyTwin(projectVerification);
            return ResponseEntity.ok("Verification processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during verification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Verification failed");
        }
    }

    @PostMapping("/edit-order/complete")
    public ResponseEntity<List<ProcessResponse>> completeEditOrderTask(@RequestBody ProjectVerification projectVerification) throws Exception {
        try {
            editOrderService.validateAndNotifyTwin(projectVerification);
            return ResponseEntity.ok(processUtility.getPendingTasksByProcessId(projectVerification.getProcessId()));
        } catch (Exception e) {
            logger.error("Error completing Edit Order Details task", e);
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/sampling/complete")
    public ResponseEntity<String> completeSamplingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "sampling", imagePath);
            return ResponseEntity.ok("Sampling processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during sampling", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Sampling failed");
        }
    }

    @PostMapping("/laying/complete")
    public ResponseEntity<String> completeLayingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "laying", imagePath);
            return ResponseEntity.ok("Laying processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during laying", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Laying failed");
        }
    }

    @PostMapping("/marking/complete")
    public ResponseEntity<String> completeMarkingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "marking", imagePath);
            return ResponseEntity.ok("Marking processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during marking", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Marking failed");
        }
    }

    @PostMapping("/cutting/complete")
    public ResponseEntity<String> completeCuttingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "cutting", imagePath);
            return ResponseEntity.ok("Cutting processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during cutting", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Cutting failed");
        }
    }
    
    @PostMapping("/stitching/complete")
    public ResponseEntity<String> completeStitchingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            stitchingNotifyTwinService.notifyTwin(projectVerification, "stitching", imagePath);
            return ResponseEntity.ok("Stitching processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during stitching", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Stitching failed");
        }
    }

    @PostMapping("/checking/complete")
    public ResponseEntity<String> completeCheckingTask(
    @RequestBody ProjectVerification projectVerification) throws Exception {
        try {
            checkingNotifyTwinService.notifyTwin(projectVerification, "checking");
            return ResponseEntity.ok("Checking processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during checking", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Checking request failed");
        }
    }

    @PostMapping("/pressing/complete")
    public ResponseEntity<String> completePressingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "pressing", imagePath);
            return ResponseEntity.ok("Pressing processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during pressing", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Pressing failed");
        }
    }

    @PostMapping("/packaging/complete")
    public ResponseEntity<String> completePackagingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "packaging", imagePath);
            return ResponseEntity.ok("Packaging processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during packaging", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Packaging failed");
        }
    }

    @PostMapping("/shipping/complete")
    public ResponseEntity<String> completeShippingTask(
    @RequestBody ProjectVerification projectVerification, @RequestParam(value = "imagePath", required = false) String imagePath) throws Exception {
        try {
            orderGeneralService.notifyTwin(projectVerification, "shipping", imagePath);
            return ResponseEntity.ok("Shipping processed. Awaiting twin confirmation.");
        } catch (Exception e) {
            logger.error("Unexpected error during shipping", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Shipping failed");
        }
    }

    // Bulk order operations (delegate to service layer)
    @PostMapping("/orders/delete")
    public ResponseEntity<?> deleteOrders(@RequestBody List<Long> orderIds) {
        try {
            Map<String, Object> result = deleteOrderService.deleteOrders(orderIds);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during delete orders", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Delete failed");
        }
    }

    @PostMapping("/orders/edit")
    public ResponseEntity<?> editOrders(@RequestBody List<ProjectVerification> updates) {
        try {
            Map<String, Object> result = editOrderService.editOrders(updates);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during edit orders", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Edit failed");
        }
    }
}
