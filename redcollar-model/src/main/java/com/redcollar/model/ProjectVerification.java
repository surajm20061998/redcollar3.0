package com.redcollar.model;

import java.io.Serializable;
import java.util.*;

public class ProjectVerification implements Serializable {
    private Long orderId; // orderID
    private Long processId;
    private User customer;
    private String orderNumber;
    private String orderStatus;
    private int quantity;
    private String color;
    // Sizing Info
    private String sizeInternational;
    private Float sizeUS;
    private Float sizeEuro;
    private Float sizeChest;
    private Float sizeCoatLength;
    private Float sizeSleeve;
    private Float sizeArm;
    private Float sizeShoulders;
    private Float sizeWaist;
    private Float sizeHips;
    private Float sizeInseamLength;
    private Float sizeOutseamLength;

    // Process-specific fields
    private String fabricType;
    private String sampleSize;
    private String layingMethod;
    private String patternType;
    private String markingMethod;
    private String cuttingMethod;
    private String pieceCount;
    private String stitchType;
    private String threadType;
    private String qualityStandard;
    private String pressingTemperature;
    private String pressingDuration;
    private String packagingType;

    // Getters and Setters
    public Long getProcessId() { return processId; }
    public void setProcessId(Long processId) { this.processId = processId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSizeInternational() { return sizeInternational; }
    public void setSizeInternational(String sizeInternational) { this.sizeInternational = sizeInternational; }

    public Float getSizeUS() { return sizeUS; }
    public void setSizeUS(Float sizeUS) { this.sizeUS = sizeUS; }

    public Float getSizeEuro() { return sizeEuro; }
    public void setSizeEuro(Float sizeEuro) { this.sizeEuro = sizeEuro; }

    public Float getSizeChest() { return sizeChest; }
    public void setSizeChest(Float sizeChest) { this.sizeChest = sizeChest; }

    public Float getSizeCoatLength() { return sizeCoatLength; }
    public void setSizeCoatLength(Float sizeCoatLength) { this.sizeCoatLength = sizeCoatLength; }

    public Float getSizeSleeve() { return sizeSleeve; }
    public void setSizeSleeve(Float sizeSleeve) { this.sizeSleeve = sizeSleeve; }

    public Float getSizeArm() { return sizeArm; }
    public void setSizeArm(Float sizeArm) { this.sizeArm = sizeArm; }

    public Float getSizeShoulders() { return sizeShoulders; }
    public void setSizeShoulders(Float sizeShoulders) { this.sizeShoulders = sizeShoulders; }

    public Float getSizeWaist() { return sizeWaist; }
    public void setSizeWaist(Float sizeWaist) { this.sizeWaist = sizeWaist; }

    public Float getSizeHips() { return sizeHips; }
    public void setSizeHips(Float sizeHips) { this.sizeHips = sizeHips; }

    public Float getSizeInseamLength() { return sizeInseamLength; }
    public void setSizeInseamLength(Float sizeInseamLength) { this.sizeInseamLength = sizeInseamLength; }

    public Float getSizeOutseamLength() { return sizeOutseamLength; }
    public void setSizeOutseamLength(Float sizeOutseamLength) { this.sizeOutseamLength = sizeOutseamLength; }

    public String getFabricType() { return fabricType; }
    public void setFabricType(String fabricType) { this.fabricType = fabricType; }

    public String getSampleSize() { return sampleSize; }
    public void setSampleSize(String sampleSize) { this.sampleSize = sampleSize; }

    public String getLayingMethod() { return layingMethod; }
    public void setLayingMethod(String layingMethod) { this.layingMethod = layingMethod; }

    public String getPatternType() { return patternType; }
    public void setPatternType(String patternType) { this.patternType = patternType; }

    public String getMarkingMethod() { return markingMethod; }
    public void setMarkingMethod(String markingMethod) { this.markingMethod = markingMethod; }

    public String getCuttingMethod() { return cuttingMethod; }
    public void setCuttingMethod(String cuttingMethod) { this.cuttingMethod = cuttingMethod; }

    public String getPieceCount() { return pieceCount; }
    public void setPieceCount(String pieceCount) { this.pieceCount = pieceCount; }

    public String getStitchType() { return stitchType; }
    public void setStitchType(String stitchType) { this.stitchType = stitchType; }

    public String getThreadType() { return threadType; }
    public void setThreadType(String threadType) { this.threadType = threadType; }

    public String getQualityStandard() { return qualityStandard; }
    public void setQualityStandard(String qualityStandard) { this.qualityStandard = qualityStandard; }

    public String getPressingTemperature() { return pressingTemperature; }
    public void setPressingTemperature(String pressingTemperature) { this.pressingTemperature = pressingTemperature; }

    public String getPressingDuration() { return pressingDuration; }
    public void setPressingDuration(String pressingDuration) { this.pressingDuration = pressingDuration; }

    public String getPackagingType() { return packagingType; }
    public void setPackagingType(String packagingType) { this.packagingType = packagingType; }

    @Override
    public String toString() {
        return "ProjectVerification{" +
            "orderId=" + orderId +
            ", customer=" + customer + '\'' +
            ", color=" + color + '\'' +
            ", sizeInternational='" + sizeInternational + '\'' +
            ", sizeChest=" + sizeChest +
            ", sizeWaist=" + sizeWaist +
            ", orderStatus='" + orderStatus + '\'' +
            '}';
    }
}
