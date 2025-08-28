package com.redcollar.gateway.plugin.ml;

import com.redcollar.gateway.plugin.Plugin;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.plugin.context.TaskContext;
import ai.djl.modality.cv.Image;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

@Component
public class SamplingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(SamplingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public SamplingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "SAMPLING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[SamplingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("sample_match", Arrays.asList(
                    "correct garment sample",
                    "matches design reference"
            ));
            positives.put("measurements", Arrays.asList(
                    "accurate measurements",
                    "correct size"
            ));
            positives.put("fabric_color", Arrays.asList(
                    "fabric matches spec",
                    "color matches reference"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("sample_match", Arrays.asList(
                    "wrong sample",
                    "does not match design"
            ));
            negatives.put("measurements", Arrays.asList(
                    "incorrect size",
                    "measurement error"
            ));
            negatives.put("fabric_color", Arrays.asList(
                    "wrong fabric",
                    "color mismatch"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("sample_match", 0.4);
            weights.put("measurements", 0.3);
            weights.put("fabric_color", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("SAMPLING", stageScore, r.subscores);
            logger.info("[SamplingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "SamplingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[SamplingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "SamplingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
