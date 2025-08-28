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
public class PackagingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(PackagingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public PackagingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "PACKAGING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[PackagingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("fold", Arrays.asList(
                    "neatly folded",
                    "clean folding"
            ));
            positives.put("labeling", Arrays.asList(
                    "correct label attached",
                    "barcode visible"
            ));
            positives.put("integrity", Arrays.asList(
                    "packaging intact",
                    "polybag or box undamaged"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("fold", Arrays.asList(
                    "poor folding",
                    "messy folding"
            ));
            negatives.put("labeling", Arrays.asList(
                    "missing label",
                    "wrong label"
            ));
            negatives.put("integrity", Arrays.asList(
                    "damaged packaging",
                    "torn polybag",
                    "crushed box"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("fold", 0.3);
            weights.put("labeling", 0.4);
            weights.put("integrity", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("PACKAGING", stageScore, r.subscores);
            logger.info("[PackagingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "PackagingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[PackagingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "PackagingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
