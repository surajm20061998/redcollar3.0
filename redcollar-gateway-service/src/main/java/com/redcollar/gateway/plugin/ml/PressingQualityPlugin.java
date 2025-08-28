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
public class PressingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(PressingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public PressingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "PRESSING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[PressingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("smoothness", Arrays.asList(
                    "wrinkles removed",
                    "smooth fabric"
            ));
            positives.put("creases", Arrays.asList(
                    "sharp creases",
                    "proper pleats"
            ));
            positives.put("fabric_care", Arrays.asList(
                    "no shine marks",
                    "no scorch marks"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("smoothness", Arrays.asList(
                    "wrinkles present",
                    "creases not removed"
            ));
            negatives.put("creases", Arrays.asList(
                    "weak creases",
                    "uneven pleats"
            ));
            negatives.put("fabric_care", Arrays.asList(
                    "shine marks",
                    "scorch marks"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("smoothness", 0.4);
            weights.put("creases", 0.3);
            weights.put("fabric_care", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("PRESSING", stageScore, r.subscores);
            logger.info("[PressingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "PressingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[PressingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "PressingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
