package com.redcollar.gateway.plugin.ml;

import com.redcollar.gateway.plugin.Plugin;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.plugin.context.TaskContext;
import org.springframework.stereotype.Component;
import ai.djl.modality.cv.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

@Component
public class ShippingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(ShippingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public ShippingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "SHIPPING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[ShippingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("seal", Arrays.asList(
                    "sealed box",
                    "sealed carton"
            ));
            positives.put("labeling", Arrays.asList(
                    "correct shipping label",
                    "address label matches"
            ));
            positives.put("condition", Arrays.asList(
                    "no visible damage",
                    "intact packaging"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("seal", Arrays.asList(
                    "open seal",
                    "broken tape"
            ));
            negatives.put("labeling", Arrays.asList(
                    "wrong label",
                    "label missing"
            ));
            negatives.put("condition", Arrays.asList(
                    "damaged box",
                    "dented or torn carton"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("seal", 0.3);
            weights.put("labeling", 0.4);
            weights.put("condition", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("SHIPPING", stageScore, r.subscores);
            logger.info("[ShippingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "ShippingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[ShippingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "ShippingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
