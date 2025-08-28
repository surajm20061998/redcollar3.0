package com.redcollar.gateway.plugin.ml.clip;

import ai.djl.Device;
import ai.djl.ModelException;
import ai.djl.inference.Predictor;
import ai.djl.modality.cv.Image;
import ai.djl.ndarray.NDList;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.translate.NoopTranslator;
import ai.djl.translate.TranslateException;
import ai.djl.util.Pair;

import java.io.Closeable;
import java.io.IOException;

/**
 * CLIP wrapper using DJL TorchScript model (CPU).
 * Note: This uses OpenAI CLIP B/32 TorchScript for scaffolding. We can swap to OpenCLIP later.
 */
public class ClipModel implements Closeable {

    private ZooModel<NDList, NDList> clip;
    private Predictor<Image, float[]> imageFeatureExtractor;
    private Predictor<String, float[]> textFeatureExtractor;
    private Predictor<Pair<Image, String>, float[]> imgTextComparator;

    public ClipModel() throws ModelException, IOException {
        Criteria<NDList, NDList> criteria = Criteria.builder()
                .setTypes(NDList.class, NDList.class)
                .optModelUrls("https://resources.djl.ai/demo/pytorch/clip.zip")
                .optTranslator(new NoopTranslator())
                .optEngine("PyTorch")
                .optDevice(Device.cpu()) // torchscript model only supports CPU
                .build();
        clip = criteria.loadModel();
        imageFeatureExtractor = clip.newPredictor(new ImageTranslator());
        textFeatureExtractor = clip.newPredictor(new TextTranslator());
        imgTextComparator = clip.newPredictor(new ImageTextTranslator());
    }

    public float[] extractTextFeatures(String text) throws TranslateException {
        return textFeatureExtractor.predict(text);
    }

    public float[] extractImageFeatures(Image image) throws TranslateException {
        return imageFeatureExtractor.predict(image);
    }

    public float[] compareTextAndImage(Image image, String text) throws TranslateException {
        return imgTextComparator.predict(new Pair<>(image, text));
    }

    @Override
    public void close() throws IOException {
        if (imageFeatureExtractor != null) imageFeatureExtractor.close();
        if (textFeatureExtractor != null) textFeatureExtractor.close();
        if (imgTextComparator != null) imgTextComparator.close();
        if (clip != null) clip.close();
    }
}
