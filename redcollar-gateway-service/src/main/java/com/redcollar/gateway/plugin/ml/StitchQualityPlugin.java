package com.redcollar.gateway.plugin.ml;

import com.redcollar.gateway.plugin.Plugin;
import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.plugin.context.PluginResult;
import org.springframework.stereotype.Component;
import ai.djl.modality.cv.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

@Component
public class StitchQualityPlugin implements Plugin {
    private static final Logger logger = LoggerFactory.getLogger(StitchQualityPlugin.class);
    private final ClipZeroShotScorer scorer;

    public StitchQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "STITCH_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            // Load image
            logger.info("[StitchQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            // Define prompts for stitching quality
            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("alignment", Arrays.asList(
                    "stitching is well-aligned",
                    "seam is straight and consistent"
            ));
            positives.put("tidiness", Arrays.asList(
                    "no loose threads",
                    "no thread fraying"
            ));
            positives.put("integrity", Arrays.asList(
                    "no skipped stitches",
                    "no broken thread"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("alignment", Arrays.asList(
                    "uneven seam",
                    "crooked stitching"
            ));
            negatives.put("tidiness", Arrays.asList(
                    "loose threads",
                    "thread fraying"
            ));
            negatives.put("integrity", Arrays.asList(
                    "skipped stitches",
                    "broken thread"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("alignment", 0.4);
            weights.put("tidiness", 0.3);
            weights.put("integrity", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore; // 0-100
            String status = stageScore >= 70.0 ? "PASS" : "FAIL"; // simple threshold, adjustable
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("STITCHING", stageScore, r.subscores);
            logger.info("[StitchQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "StitchQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[StitchQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "StitchQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}