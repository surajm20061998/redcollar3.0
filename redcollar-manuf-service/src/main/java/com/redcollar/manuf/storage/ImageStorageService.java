package com.redcollar.manuf.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.Result;
import io.minio.errors.MinioException;
import io.minio.messages.Item;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.apache.commons.io.IOUtils;

@Component
public class ImageStorageService {

    private static final Logger logger = LoggerFactory.getLogger(ImageStorageService.class);
    private MinioClient minioClient;
    private boolean minioAvailable = false;

    @Value("${minio.endpoint:http://localhost:9000}")
    private String endpoint;

    @Value("${minio.accessKey:admin}")
    private String accessKey;

    @Value("${minio.secretKey:admin123}")
    private String secretKey;

    @Value("${storage.local.path:./storage/images}")
    private String localStoragePath;

    private static final String BUCKET = "redcollar-images";
    private static final Set<String> SUPPORTED_FORMATS = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "tiff", "tif", "svg", "ico", "heic", "heif", "raw", "cr2", "nef", "orf", "dng"));

    @PostConstruct
    public void init() {
        initializeMinIO();
        initializeLocalStorage();
    }

    private void initializeMinIO() {
        try {
            logger.info("Initializing Manufacturing ImageStorageService with MinIO endpoint: {}", endpoint);
            minioClient = MinioClient.builder()
                    .endpoint(endpoint)
                    .credentials(accessKey, secretKey)
                    .build();
            
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(BUCKET).build())) {
                logger.info("Creating MinIO bucket: {}", BUCKET);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(BUCKET).build());
            }
            
            minioAvailable = true;
            logger.info("Manufacturing service successfully connected to MinIO bucket: {}", BUCKET);
        } catch (Exception e) {
            logger.warn("Manufacturing service failed to connect to MinIO, will use local file system: {}", e.getMessage());
            minioAvailable = false;
        }
    }

    private void initializeLocalStorage() {
        try {
            Path storagePath = Paths.get(localStoragePath);
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
                logger.info("Manufacturing service created local storage directory: {}", localStoragePath);
            }
        } catch (IOException e) {
            logger.error("Manufacturing service failed to create local storage directory: {}", e.getMessage(), e);
            throw new RuntimeException("Cannot initialize local storage", e);
        }
    }

    public String upload(byte[] data, String originalFilename) throws Exception {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Image data cannot be null or empty");
        }

        String extension = extractExtension(originalFilename);
        validateImageFormat(extension);
        
        String contentType = detectContentType(extension);
        String key = generateKey();
        String objectName = key + "." + extension;

        if (minioAvailable) {
            try {
                uploadToMinIO(data, objectName, contentType);
                logger.debug("Manufacturing service uploaded image to MinIO with key: {}", key);
            } catch (Exception e) {
                logger.warn("Manufacturing service MinIO upload failed, falling back to local storage: {}", e.getMessage());
                uploadToLocalStorage(data, objectName);
            }
        } else {
            uploadToLocalStorage(data, objectName);
        }

        return key;
    }

    public String uploadWithExtension(byte[] data, String extension) throws Exception {
        return upload(data, "image." + extension);
    }

    public byte[] download(String key) throws Exception {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }

        if (minioAvailable) {
            try {
                byte[] data = downloadFromMinIO(key);
                if (data != null) {
                    logger.debug("Manufacturing service downloaded {} bytes from MinIO for key: {}", data.length, key);
                    return data;
                }
            } catch (Exception e) {
                logger.warn("Manufacturing service MinIO download failed, trying local storage: {}", e.getMessage());
            }
        }

        return downloadFromLocalStorage(key);
    }

    private void uploadToMinIO(byte[] data, String objectName, String contentType) throws Exception {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(BUCKET)
                        .object(objectName)
                        .stream(bais, data.length, -1)
                        .contentType(contentType)
                        .build());
    }

    private void uploadToLocalStorage(byte[] data, String objectName) throws IOException {
        Path filePath = Paths.get(localStoragePath, objectName);
        try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
            fos.write(data);
        }
        logger.debug("Manufacturing service uploaded image to local storage: {}", filePath);
    }

    private byte[] downloadFromMinIO(String key) throws Exception {
        String objectName = findObjectInMinIO(key);
        if (objectName == null) {
            return null;
        }
        
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(BUCKET)
                        .object(objectName)
                        .build())) {
            return IOUtils.toByteArray(stream);
        }
    }

    private byte[] downloadFromLocalStorage(String key) throws IOException {
        String objectName = findObjectInLocalStorage(key);
        if (objectName == null) {
            return null;
        }

        Path filePath = Paths.get(localStoragePath, objectName);
        if (Files.exists(filePath)) {
            try (FileInputStream fis = new FileInputStream(filePath.toFile())) {
                byte[] data = IOUtils.toByteArray(fis);
                logger.debug("Manufacturing service downloaded {} bytes from local storage for key: {}", data.length, key);
                return data;
            }
        }
        return null;
    }

    private String findObjectInMinIO(String key) throws Exception {
        Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(BUCKET)
                        .prefix(key)
                        .recursive(false)
                        .build());
        Iterator<Result<Item>> it = results.iterator();
        return it.hasNext() ? it.next().get().objectName() : null;
    }

    private String findObjectInLocalStorage(String key) throws IOException {
        Path storageDir = Paths.get(localStoragePath);
        if (!Files.exists(storageDir)) {
            return null;
        }

        return Files.list(storageDir)
                .filter(path -> path.getFileName().toString().startsWith(key + "."))
                .map(path -> path.getFileName().toString())
                .findFirst()
                .orElse(null);
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("Invalid filename: " + filename);
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    private void validateImageFormat(String extension) {
        if (!SUPPORTED_FORMATS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported image format: " + extension + 
                ". Supported formats: " + SUPPORTED_FORMATS);
        }
    }

    private String detectContentType(String extension) {
        switch (extension.toLowerCase()) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "tiff":
            case "tif":
                return "image/tiff";
            case "svg":
                return "image/svg+xml";
            case "ico":
                return "image/x-icon";
            case "heic":
                return "image/heic";
            case "heif":
                return "image/heif";
            default:
                return "application/octet-stream";
        }
    }

    private String generateKey() {
        byte[] random = new byte[8];
        new SecureRandom().nextBytes(random);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    public boolean isMinioAvailable() {
        return minioAvailable;
    }

    public Set<String> getSupportedFormats() {
        return SUPPORTED_FORMATS;
    }
}
