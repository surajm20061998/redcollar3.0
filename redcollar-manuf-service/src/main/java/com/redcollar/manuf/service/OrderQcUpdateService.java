package com.redcollar.manuf.service;

import com.redcollar.model.OrderQc;
import com.redcollar.repositories.OrderQcRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import com.redcollar.model.Order;
import com.redcollar.repositories.OrderRepository;

@Service
public class OrderQcUpdateService {

    private static final Logger logger = LoggerFactory.getLogger(OrderQcUpdateService.class);

    @Autowired
    private OrderQcRepository orderQcRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public void applyQcUpdate(Long orderId,
                              String stage,
                              Integer qcScore,
                              String qcStatus,
                              Double qcConfidence,
                              String qcRemarks) {
        if (orderId == null || stage == null) {
            return;
        }
        try {
            Optional<OrderQc> opt = orderQcRepository.findByOrder_Id(orderId);
            OrderQc orderQc;
            if (!opt.isPresent()) {
                Optional<Order> orderOpt = orderRepository.findById(orderId);
                if (!orderOpt.isPresent()) {
                    logger.warn("Order not found for orderId={}, skipping QC update", orderId);
                    return;
                }
                orderQc = new OrderQc();
                orderQc.setOrder(orderOpt.get());
                logger.info("Created new order_qc row for orderId={}", orderId);
            } else {
                orderQc = opt.get();
            }
            String stg = stage.toUpperCase();
            OrderQc.QcStatus statusEnum = parseStatus(qcStatus);

            switch (stg) {
                case "SAMPLING":
                    if (qcScore != null) orderQc.setSamplingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setSamplingQcStatus(statusEnum);
                    break;
                case "LAYING":
                    if (qcScore != null) orderQc.setLayingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setLayingQcStatus(statusEnum);
                    break;
                case "MARKING":
                    if (qcScore != null) orderQc.setMarkingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setMarkingQcStatus(statusEnum);
                    break;
                case "CUTTING":
                    if (qcScore != null) orderQc.setCuttingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setCuttingQcStatus(statusEnum);
                    break;
                case "STITCHING":
                    if (qcScore != null) orderQc.setStitchingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setStitchingQcStatus(statusEnum);
                    break;
                // No per-activity QC updates for CHECKING; handled via applyAggregate()
                case "PRESSING":
                    if (qcScore != null) orderQc.setPressingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setPressingQcStatus(statusEnum);
                    break;
                case "PACKAGING":
                    if (qcScore != null) orderQc.setPackagingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setPackagingQcStatus(statusEnum);
                    break;
                case "SHIPPING":
                    if (qcScore != null) orderQc.setShippingQcScore(qcScore);
                    if (statusEnum != null) orderQc.setShippingQcStatus(statusEnum);
                    break;
                default:
                    logger.info("Stage '{}' has no mapped QC columns in OrderQc; skipping update.", stg);
                    return;
            }

            if (qcRemarks != null && !qcRemarks.trim().isEmpty()) {
                String prev = orderQc.getQcNotes();
                orderQc.setQcNotes(prev == null || prev.trim().isEmpty() ? qcRemarks : prev + "\n" + qcRemarks);
            }

            orderQcRepository.save(orderQc);
            logger.info("QC updated for orderId={}, stage={}, score={}, status={}", orderId, stg, qcScore, statusEnum);
        } catch (Exception e) {
            logger.error("Failed to apply QC update for orderId={}, stage={}", orderId, stage, e);
        }
    }

    @Transactional
    public void applyAggregate(Long orderId, Integer aggregateQcScore, String finalQcStatus) {
        if (orderId == null) return;
        try {
            Optional<OrderQc> opt = orderQcRepository.findByOrder_Id(orderId);
            OrderQc orderQc;
            if (!opt.isPresent()) {
                Optional<Order> orderOpt = orderRepository.findById(orderId);
                if (!orderOpt.isPresent()) {
                    logger.warn("Order not found for orderId={}, skipping aggregate QC update", orderId);
                    return;
                }
                orderQc = new OrderQc();
                orderQc.setOrder(orderOpt.get());
                logger.info("Created new order_qc row for orderId={} (aggregate update)", orderId);
            } else {
                orderQc = opt.get();
            }

            if (aggregateQcScore != null) orderQc.setAggregateQcScore(aggregateQcScore);
            OrderQc.QcStatus statusEnum = parseStatus(finalQcStatus);
            if (statusEnum != null) orderQc.setFinalQcStatus(statusEnum);

            orderQcRepository.save(orderQc);
            logger.info("Aggregate QC updated for orderId={}, aggregateScore={}, finalStatus={}", orderId, aggregateQcScore, statusEnum);
        } catch (Exception e) {
            logger.error("Failed to apply aggregate QC update for orderId={}", orderId, e);
        }
    }

    private OrderQc.QcStatus parseStatus(String s) {
        if (s == null) return null;
        try {
            return OrderQc.QcStatus.valueOf(s.toUpperCase());
        } catch (Exception e) {
            logger.warn("Invalid qcStatus '{}' provided; accepted values: PASS/FAIL", s);
            return null;
        }
    }
}
