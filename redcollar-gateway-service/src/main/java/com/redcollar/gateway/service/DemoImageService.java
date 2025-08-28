package com.redcollar.gateway.service;

import ai.djl.Application;
import ai.djl.ModelException;
import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.ImageFactory;
import ai.djl.modality.cv.transform.CenterCrop;
import ai.djl.modality.cv.transform.Normalize;
import ai.djl.modality.cv.transform.Resize;
import ai.djl.modality.cv.transform.ToTensor;
import ai.djl.modality.cv.translator.ImageClassificationTranslator;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ModelZoo;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;
import ai.djl.translate.TranslateException;
import ai.djl.translate.Translator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DemoImageService {
    private static final Logger logger = LoggerFactory.getLogger(DemoImageService.class);
    private Predictor<Image, Classifications> predictor;

    @PostConstruct
    public void init() throws IOException, ModelException {
        try {
            logger.info("Initializing image classification model...");
            
            Translator<Image, Classifications> translator = ImageClassificationTranslator.builder()
                    .addTransform(new Resize(256))
                    .addTransform(new CenterCrop(224, 224))
                    .addTransform(new ToTensor())
                    .addTransform(new Normalize(
                            new float[]{0.485f, 0.456f, 0.406f},
                            new float[]{0.229f, 0.224f, 0.225f}))
                    .optApplySoftmax(true)
                    .build();

            Criteria<Image, Classifications> criteria = Criteria.builder()
                    .setTypes(Image.class, Classifications.class)
                    .optModelUrls("djl://ai.djl.pytorch/resnet/0.0.1/traced_resnet18")
                    .optTranslator(translator)
                    .optEngine("PyTorch")
                    .optProgress(new ProgressBar())
                    .build();

            ZooModel<Image, Classifications> model = criteria.loadModel();
            predictor = model.newPredictor();
            logger.info("Image classification model initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize image classification model", e);
            throw e;
        }
    }

    public com.redcollar.gateway.model.DemoResult analyze(MultipartFile file) throws IOException, TranslateException {
        try {
            logger.debug("Analyzing image: {}", file.getOriginalFilename());
            Image img = ImageFactory.getInstance().fromInputStream(file.getInputStream());
            Classifications classifications = predictor.predict(img);
            Classifications.Classification best = classifications.best();
            
            logger.debug("Image analysis result - Class: {}, Probability: {}", 
                best.getClassName(), best.getProbability());
                
            return new com.redcollar.gateway.model.DemoResult(
                    best.getClassName(), 
                    best.getProbability()
            );
        } catch (Exception e) {
            logger.error("Error analyzing image", e);
            throw e;
        }
    }
}