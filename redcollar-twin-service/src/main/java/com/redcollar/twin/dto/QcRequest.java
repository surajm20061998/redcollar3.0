package com.redcollar.twin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * DTO for Quality Check requests sent from Twin service to Gateway service
 */
public class QcRequest {
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("twinProcessId")
    private Long twinProcessId;
    
    @JsonProperty("manufProcessId") 
    private Long manufProcessId;
    
    @JsonProperty("stage")
    private String stage;
    
    @JsonProperty("imageKey")
    private String imageKey;
    
    @JsonProperty("qualityType")
    private String qualityType;
    
    @JsonProperty("timestamp")
    private String timestamp;
    
    @JsonProperty("fabricType")
    private String fabricType;
    
    @JsonProperty("layingMethod")
    private String layingMethod;

    public QcRequest() {
        this.timestamp = Instant.now().toString();
    }

    public QcRequest(Long orderId, Long twinProcessId, Long manufProcessId, String stage, String imageKey, String qualityType) {
        this();
        this.orderId = orderId;
        this.twinProcessId = twinProcessId;
        this.manufProcessId = manufProcessId;
        this.stage = stage;
        this.imageKey = imageKey;
        this.qualityType = qualityType;
    }

    // Getters and Setters
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getTwinProcessId() {
        return twinProcessId;
    }

    public void setTwinProcessId(Long twinProcessId) {
        this.twinProcessId = twinProcessId;
    }

    public Long getManufProcessId() {
        return manufProcessId;
    }

    public void setManufProcessId(Long manufProcessId) {
        this.manufProcessId = manufProcessId;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getQualityType() {
        return qualityType;
    }

    public void setQualityType(String qualityType) {
        this.qualityType = qualityType;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getFabricType() {
        return fabricType;
    }

    public void setFabricType(String fabricType) {
        this.fabricType = fabricType;
    }

    public String getLayingMethod() {
        return layingMethod;
    }

    public void setLayingMethod(String layingMethod) {
        this.layingMethod = layingMethod;
    }

    @Override
    public String toString() {
        return "QcRequest{" +
                "orderId=" + orderId +
                ", twinProcessId=" + twinProcessId +
                ", manufProcessId=" + manufProcessId +
                ", stage='" + stage + '\'' +
                ", imageKey='" + imageKey + '\'' +
                ", qualityType='" + qualityType + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", fabricType='" + fabricType + '\'' +
                ", layingMethod='" + layingMethod + '\'' +
                '}';
    }
}
