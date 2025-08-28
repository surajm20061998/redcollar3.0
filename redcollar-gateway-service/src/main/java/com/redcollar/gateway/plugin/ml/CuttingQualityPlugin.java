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
public class CuttingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(CuttingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public CuttingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "CUTTING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[CuttingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("edge_quality", Arrays.asList(
                    "clean cut edges",
                    "smooth cut lines"
            ));
            positives.put("accuracy", Arrays.asList(
                    "accurate cut lines",
                    "precise cutting"
            ));
            positives.put("notches", Arrays.asList(
                    "notches intact",
                    "notches cut correctly"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("edge_quality", Arrays.asList(
                    "jagged edges",
                    "frayed edges"
            ));
            negatives.put("accuracy", Arrays.asList(
                    "overcut",
                    "undercut"
            ));
            negatives.put("notches", Arrays.asList(
                    "missing notch",
                    "incorrect notch"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("edge_quality", 0.4);
            weights.put("accuracy", 0.4);
            weights.put("notches", 0.2);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("CUTTING", stageScore, r.subscores);
            logger.info("[CuttingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "CuttingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[CuttingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "CuttingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
