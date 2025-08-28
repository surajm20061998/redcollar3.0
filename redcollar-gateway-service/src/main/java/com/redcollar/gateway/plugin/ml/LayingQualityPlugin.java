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
public class LayingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(LayingQualityPlugin.class);
    private final ClipZeroShotScorer scorer;

    public LayingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "LAYING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[LayingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("flatness", Arrays.asList(
                    "fabric laid flat",
                    "no wrinkles"
            ));
            positives.put("alignment", Arrays.asList(
                    "aligned with grain",
                    "edges aligned"
            ));
            positives.put("tension", Arrays.asList(
                    "even tension",
                    "no layer slippage"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("flatness", Arrays.asList(
                    "wrinkles",
                    "creases on fabric"
            ));
            negatives.put("alignment", Arrays.asList(
                    "grain misalignment",
                    "misaligned layers"
            ));
            negatives.put("tension", Arrays.asList(
                    "fabric slippage",
                    "uneven layers"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("flatness", 0.4);
            weights.put("alignment", 0.3);
            weights.put("tension", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("LAYING", stageScore, r.subscores);
            logger.info("[LayingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "LayingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[LayingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "LayingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
