package com.redcollar.twin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * DTO for Quality Check responses sent from Gateway service back to Twin service
 */
public class QcResponse {
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("twinProcessId")
    private Long twinProcessId;
    
    @JsonProperty("stage")
    private String stage;
    
    @JsonProperty("qcStatus")
    private String qcStatus; // PASS/FAIL
    
    @JsonProperty("qcScore")
    private Integer qcScore;
    
    @JsonProperty("qcConfidence")
    private Double qcConfidence;
    
    @JsonProperty("qcRemarks")
    private String qcRemarks;
    
    @JsonProperty("pluginName")
    private String pluginName;
    
    @JsonProperty("timestamp")
    private String timestamp;
    
    @JsonProperty("processedAt")
    private String processedAt;

    public QcResponse() {
        this.timestamp = Instant.now().toString();
    }

    public QcResponse(Long orderId, Long twinProcessId, String stage, String qcStatus, 
                     Integer qcScore, Double qcConfidence, String qcRemarks, String pluginName) {
        this();
        this.orderId = orderId;
        this.twinProcessId = twinProcessId;
        this.stage = stage;
        this.qcStatus = qcStatus;
        this.qcScore = qcScore;
        this.qcConfidence = qcConfidence;
        this.qcRemarks = qcRemarks;
        this.pluginName = pluginName;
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

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getQcStatus() {
        return qcStatus;
    }

    public void setQcStatus(String qcStatus) {
        this.qcStatus = qcStatus;
    }

    public Integer getQcScore() {
        return qcScore;
    }

    public void setQcScore(Integer qcScore) {
        this.qcScore = qcScore;
    }

    public Double getQcConfidence() {
        return qcConfidence;
    }

    public void setQcConfidence(Double qcConfidence) {
        this.qcConfidence = qcConfidence;
    }

    public String getQcRemarks() {
        return qcRemarks;
    }

    public void setQcRemarks(String qcRemarks) {
        this.qcRemarks = qcRemarks;
    }

    public String getPluginName() {
        return pluginName;
    }

    public void setPluginName(String pluginName) {
        this.pluginName = pluginName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(String processedAt) {
        this.processedAt = processedAt;
    }

    @Override
    public String toString() {
        return "QcResponse{" +
                "orderId=" + orderId +
                ", twinProcessId=" + twinProcessId +
                ", stage='" + stage + '\'' +
                ", qcStatus='" + qcStatus + '\'' +
                ", qcScore=" + qcScore +
                ", qcConfidence=" + qcConfidence +
                ", qcRemarks='" + qcRemarks + '\'' +
                ", pluginName='" + pluginName + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", processedAt='" + processedAt + '\'' +
                '}';
    }
}
