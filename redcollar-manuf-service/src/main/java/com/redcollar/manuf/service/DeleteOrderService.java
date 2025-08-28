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
import com.redcollar.model.Order;
import com.redcollar.model.OrderStage;
import com.redcollar.repositories.OrderRepository;

@Service
public class DeleteOrderService {
    private static final Logger logger = LoggerFactory.getLogger(DeleteOrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    // Bulk delete orders with stage restriction (blocked at SAMPLING or beyond)
    public Map<String, Object> deleteOrders(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw new IllegalArgumentException("orderIds required");
        }

        logger.info("DeleteOrders requested idsCount={}", orderIds.size());
        List<Order> orders = orderRepository.findAllById(orderIds);
        Set<Long> found = new HashSet<>();
        for (Order o : orders) { found.add(o.getId()); }

        List<Long> notFound = new ArrayList<>();
        for (Long id : orderIds) { if (!found.contains(id)) notFound.add(id); }

        List<Long> deleted = new ArrayList<>();
        List<Map<String, Object>> blocked = new ArrayList<>();
        List<Order> toDelete = new ArrayList<>();

        for (Order o : orders) {
            if (isLockedStage(o.getCurrentStage())) {
                Map<String, Object> b = new HashMap<>();
                b.put("id", o.getId());
                b.put("stage", o.getCurrentStage() != null ? o.getCurrentStage().name() : null);
                blocked.add(b);
            } else {
                toDelete.add(o);
                deleted.add(o.getId());
            }
        }

        if (!toDelete.isEmpty()) {
            orderRepository.deleteAll(toDelete);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("deleted", deleted);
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
