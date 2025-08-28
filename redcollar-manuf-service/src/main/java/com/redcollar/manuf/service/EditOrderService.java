package com.redcollar.manuf.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.redcollar.manuf.ManufApplication;
import com.redcollar.manuf.utils.ProcessUtility;
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.model.ProjectVerification;
import com.redcollar.repositories.OrderRepository;

@Service
public class EditOrderService {
    private static final Logger logger = LoggerFactory.getLogger(EditOrderService.class);    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessUtility processUtility;

    public void validateAndNotifyTwin(ProjectVerification projectVerification) throws Exception {
        logger.info("Start validateAndNotifyTwin orderId={} processId={}", projectVerification.getOrderId(), projectVerification.getProcessId());
        Long processInstanceId = projectVerification.getProcessId();
        Long taskId = processUtility.getTaskIdByProcessIdAndTitle(processInstanceId, "Edit Order Details");
    
        Optional<Order> optionalOrder = orderRepository.findById(projectVerification.getOrderId());
        if (!optionalOrder.isPresent()) {
            logger.warn("Order not found for ID: {}", projectVerification.getOrderId());
            // return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    
        Order order = optionalOrder.get();
    
        // Fill missing values with placeholders for demo purposes
        if (order.getOrderNumber() == null) order.setOrderNumber("DEMO-ORDER");
        if (order.getQuantity() <= 0) order.setQuantity(1);
        if (order.getSizeInternational() == null) order.setSizeInternational("M");
        if (order.getSizeChest() == null) order.setSizeChest(36.0f);
        if (order.getSizeCoatLength() == null) order.setSizeCoatLength(40.0f);
        if (order.getSizeSleeve() == null) order.setSizeSleeve(24.0f);
        if (order.getSizeShoulders() == null) order.setSizeShoulders(18.0f);
        if (order.getSizeWaist() == null) order.setSizeWaist(32.0f);
        if (order.getSizeHips() == null) order.setSizeHips(38.0f);
        if (order.getSizeInseamLength() == null) order.setSizeInseamLength(30.0f);
        if (order.getSizeOutseamLength() == null) order.setSizeOutseamLength(40.0f);
    
        order.setOrderStatus("Edited");
        order.setOrderStatusMessage("Edited with placeholder values for demo");
        orderRepository.save(order);
        
        Map<String, Object> params = new HashMap<>();
        params.put("orderId", order.getId());
        processUtility.completeTask(taskId, "CustomerOne", params);
        logger.info("Successfully edited orderId={} for verification", order.getId());
    }

    @Deprecated
    public Map<String, Object> deleteOrders(List<Long> orderIds) {
        throw new UnsupportedOperationException("Use DeleteOrderService.deleteOrders instead");
    }

    // Bulk edit orders with stage restriction (blocked at SAMPLING or beyond)
    public Map<String, Object> editOrders(List<ProjectVerification> updates) {
        if (updates == null || updates.isEmpty()) {
            throw new IllegalArgumentException("updates required");
        }

        List<Long> updated = new ArrayList<>();
        List<Map<String, Object>> blocked = new ArrayList<>();
        List<Long> notFound = new ArrayList<>();

        for (ProjectVerification pv : updates) {
            if (pv.getOrderId() == null) { continue; }

            Optional<Order> opt = orderRepository.findById(pv.getOrderId());
            if (!opt.isPresent()) {
                notFound.add(pv.getOrderId());
                continue;
            }

            Order o = opt.get();
            if (isLockedStage(o.getCurrentStage())) {
                Map<String, Object> b = new HashMap<>();
                b.put("id", o.getId());
                b.put("stage", o.getCurrentStage() != null ? o.getCurrentStage().name() : null);
                blocked.add(b);
                continue;
            }

            // Apply updates
            if (pv.getQuantity() > 0) o.setQuantity(pv.getQuantity());
            if (pv.getColor() != null) o.setColor(pv.getColor());
            if (pv.getSizeInternational() != null) o.setSizeInternational(pv.getSizeInternational());
            if (pv.getSizeUS() != null) o.setSizeUS(pv.getSizeUS());
            if (pv.getSizeEuro() != null) o.setSizeEuro(pv.getSizeEuro());
            if (pv.getSizeChest() != null) o.setSizeChest(pv.getSizeChest());
            if (pv.getSizeCoatLength() != null) o.setSizeCoatLength(pv.getSizeCoatLength());
            if (pv.getSizeSleeve() != null) o.setSizeSleeve(pv.getSizeSleeve());
            if (pv.getSizeArm() != null) o.setSizeArm(pv.getSizeArm());
            if (pv.getSizeShoulders() != null) o.setSizeShoulders(pv.getSizeShoulders());
            if (pv.getSizeWaist() != null) o.setSizeWaist(pv.getSizeWaist());
            if (pv.getSizeHips() != null) o.setSizeHips(pv.getSizeHips());
            if (pv.getSizeInseamLength() != null) o.setSizeInseamLength(pv.getSizeInseamLength());
            if (pv.getSizeOutseamLength() != null) o.setSizeOutseamLength(pv.getSizeOutseamLength());
            if (pv.getOrderStatus() != null) o.setOrderStatus(pv.getOrderStatus());

            orderRepository.save(o);
            updated.add(o.getId());
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("updated", updated);
        resp.put("blocked", blocked);
        resp.put("notFound", notFound);
        return resp;
    }

    private boolean isLockedStage(OrderStage stage) {
        if (stage == null) return false;
        switch (stage) {
            case SAMPLING:
            case LAYING:
            case MARKING:
            case CUTTING:
            case STITCHING:
            case CHECKING:
            case PRESSING:
            case PACKAGING:
            case SHIPPING:
                return true;
            default:
                return false;
        }
    }
}
