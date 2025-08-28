package com.redcollar.gateway.controller;

import com.redcollar.gateway.plugin.PluginManager;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.redcollar.gateway.plugin.context.TaskContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/quality-test")
public class QualityTestController {

    private final PluginManager pluginManager;
    private final Path fileStorageLocation;
    
    // List of all available quality check types
    private static final List<String> QUALITY_CHECK_TYPES = Arrays.asList(
        "MARKING_QUALITY",
        "SAMPLING_QUALITY",
        "CUTTING_QUALITY",
        "STITCH_QUALITY",
        "PRESSING_QUALITY",
        "PACKAGING_QUALITY",
        "SHIPPING_QUALITY",
        "LAYING_QUALITY"
    );

    public QualityTestController(PluginManager pluginManager, 
                               @Value("${file.upload-dir:./uploads}") String uploadDir) throws IOException {
        this.pluginManager = pluginManager;
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.fileStorageLocation);
    }

    /**
     * Test a specific quality check with an uploaded image file
     */
    @PostMapping(value = "/test/{qualityType}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> testQualityCheckWithUpload(
            @PathVariable String qualityType,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "orderId", required = false) String orderId) {
            
        if (!QUALITY_CHECK_TYPES.contains(qualityType)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid quality type");
            errorResponse.put("availableTypes", QUALITY_CHECK_TYPES);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            // Save the file
            String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String newFileName = UUID.randomUUID().toString() + "_" + fileName;
            Path targetLocation = this.fileStorageLocation.resolve(newFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Create file download URI
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/quality-test/download/")
                    .path(newFileName)
                    .toUriString();
            
            // Process the image
            return processQualityCheck(qualityType, fileDownloadUri, 
                orderId != null ? orderId : "TEST-UPLOAD-" + System.currentTimeMillis());
                
        } catch (IOException ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Could not upload file: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Test a specific quality check with an image URL
     */
    @PostMapping("/test/{qualityType}")
    public ResponseEntity<Map<String, Object>> testQualityCheckWithUrl(
            @PathVariable String qualityType,
            @RequestBody Map<String, String> request) {
            
        if (!QUALITY_CHECK_TYPES.contains(qualityType)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid quality type");
            errorResponse.put("availableTypes", QUALITY_CHECK_TYPES);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        String imageUrl = request.getOrDefault("imageUrl", 
            "https://example.com/sample.jpg");
        String orderId = request.getOrDefault("orderId", "TEST-URL-" + System.currentTimeMillis());

        return processQualityCheck(qualityType, imageUrl, orderId);
    }

    /**
     * Test all quality checks with an uploaded image file
     */
    @PostMapping(value = "/test-all/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> testAllQualityChecksWithUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "orderId", required = false) String orderId) {
            
        try {
            // Save the file
            String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String newFileName = UUID.randomUUID().toString() + "_" + fileName;
            Path targetLocation = this.fileStorageLocation.resolve(newFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Create file download URI
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/quality-test/download/")
                    .path(newFileName)
                    .toUriString();
            
            // Process all quality checks
            return processAllQualityChecks(fileDownloadUri, 
                orderId != null ? orderId : "TEST-ALL-UPLOAD-" + System.currentTimeMillis());
                
        } catch (IOException ex) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Could not upload file: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Test all quality checks with an image URL
     */
    @PostMapping("/test-all")
    public ResponseEntity<Map<String, Object>> testAllQualityChecksWithUrl(
            @RequestBody Map<String, String> request) {
            
        String imageUrl = request.getOrDefault("imageUrl", 
            "https://example.com/sample.jpg");
        String orderId = request.getOrDefault("orderId", "TEST-ALL-URL-" + System.currentTimeMillis());

        return processAllQualityChecks(imageUrl, orderId);
    }

    /**
     * Download an uploaded file
     */
    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get list of all available quality check types
     */
    @GetMapping("/types")
    public ResponseEntity<List<String>> getQualityCheckTypes() {
        return ResponseEntity.ok(QUALITY_CHECK_TYPES);
    }

    // Helper method to process a single quality check
    private ResponseEntity<Map<String, Object>> processQualityCheck(
            String qualityType, String imageUrl, String orderId) {
        
        // Create a test context with all required parameters
        TaskContext context = new TaskContext(
            orderId,
            qualityType,
            imageUrl,
            Instant.now()
        );

        // Execute the plugin
        List<PluginResult> results = pluginManager.executePlugins(context);

        // Format the response
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("qualityType", qualityType);
        response.put("imageUrl", imageUrl);
        response.put("timestamp", Instant.now().toString());
        response.put("results", results);
        
        return ResponseEntity.ok(response);
    }

    // Helper method to process all quality checks
    private ResponseEntity<Map<String, Object>> processAllQualityChecks(
            String imageUrl, String baseOrderId) {
            
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", baseOrderId);
        response.put("imageUrl", imageUrl);
        response.put("timestamp", Instant.now().toString());
        
        Map<String, Object> results = new HashMap<>();
        
        // Test each quality check type
        for (String qualityType : QUALITY_CHECK_TYPES) {
            // Create context with all required parameters
            TaskContext context = new TaskContext(
                baseOrderId + "-" + qualityType,
                qualityType,
                imageUrl,
                Instant.now()
            );
            
            List<PluginResult> pluginResults = pluginManager.executePlugins(context);
            results.put(qualityType, pluginResults);
        }
        
        response.put("results", results);
        return ResponseEntity.ok(response);
    }
}
