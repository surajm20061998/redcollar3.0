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
public class MarkingQualityPlugin implements Plugin {

    private static final Logger logger = LoggerFactory.getLogger(MarkingQualityPlugin.class);

    private final ClipZeroShotScorer scorer;

    public MarkingQualityPlugin(ClipZeroShotScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public boolean supports(TaskContext context) {
        return "MARKING_QUALITY".equalsIgnoreCase(context.getTaskType());
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        try {
            logger.info("[MarkingQuality] Start analysis orderId={}, taskType={}, imageUrl={}", context.getOrderId(), context.getTaskType(), context.getImageUrl());
            Image image = scorer.loadImage(context.getImageUrl());

            Map<String, List<String>> positives = new LinkedHashMap<>();
            positives.put("clarity", Arrays.asList(
                    "clear markings",
                    "visible marks"
            ));
            positives.put("accuracy", Arrays.asList(
                    "marks aligned correctly",
                    "correct placement"
            ));
            positives.put("completeness", Arrays.asList(
                    "all markings present",
                    "all notches marked"
            ));

            Map<String, List<String>> negatives = new LinkedHashMap<>();
            negatives.put("clarity", Arrays.asList(
                    "faded markings",
                    "unclear marks"
            ));
            negatives.put("accuracy", Arrays.asList(
                    "misplaced marks",
                    "marks off position"
            ));
            negatives.put("completeness", Arrays.asList(
                    "missing markings",
                    "missing notches"
            ));

            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put("clarity", 0.4);
            weights.put("accuracy", 0.3);
            weights.put("completeness", 0.3);

            ClipZeroShotScorer.ScoreResult r = scorer.score(image, positives, negatives, weights);
            double stageScore = r.stageScore;
            String status = stageScore >= 70.0 ? "PASS" : "FAIL";
            double confidence = Math.min(0.99, Math.max(0.5, stageScore / 100.0));
            String remarks = scorer.toCompactJson("MARKING", stageScore, r.subscores);
            logger.info("[MarkingQuality] Result status={}, score={}, confidence={}, subscores={}", status, stageScore, confidence, r.subscores);

            return new PluginResult(
                    context.getOrderId(),
                    "MarkingQualityPlugin",
                    status,
                    confidence,
                    r.processedAt,
                    remarks
            );
        } catch (Exception e) {
            logger.error("[MarkingQuality] Error analyzing orderId={}, imageUrl={}", context.getOrderId(), context.getImageUrl(), e);
            return new PluginResult(
                    context.getOrderId(),
                    "MarkingQualityPlugin",
                    "FAIL",
                    0.5,
                    Instant.now(),
                    "error: " + e.getMessage()
            );
        }
    }
}
