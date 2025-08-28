package com.redcollar.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "order_images")
public class OrderImages {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference
    private Order order;
    
    @Column(name = "sampling_image")
    private String samplingImage;
    
    @Column(name = "laying_image")
    private String layingImage;
    
    @Column(name = "marking_image")
    private String markingImage;
    
    @Column(name = "cutting_image")
    private String cuttingImage;
    
    @Column(name = "stitching_image")
    private String stitchingImage;
    
    @Column(name = "pressing_image")
    private String pressingImage;
    
    @Column(name = "packaging_image")
    private String packagingImage;
    
    @Column(name = "shipping_image")
    private String shippingImage;
    
    // Helper method to set the appropriate image field based on stage
    public void setImageForStage(String stage, String imageUrl) {
        if (stage == null || imageUrl == null) {
            return;
        }
        
        switch (stage.toUpperCase()) {
            case "SAMPLING":
                this.samplingImage = imageUrl;
                break;
            case "LAYING":
                this.layingImage = imageUrl;
                break;
            case "MARKING":
                this.markingImage = imageUrl;
                break;
            case "CUTTING":
                this.cuttingImage = imageUrl;
                break;
            case "STITCHING":
                this.stitchingImage = imageUrl;
                break;
            case "PRESSING":
                this.pressingImage = imageUrl;
                break;
            case "PACKAGING":
                this.packagingImage = imageUrl;
                break;
            case "SHIPPING":
                this.shippingImage = imageUrl;
                break;
            default:
                throw new IllegalArgumentException("Invalid manufacturing stage: " + stage);
        }
    }
    
    // Helper method to get image URL for a specific stage
    public String getImageForStage(String stage) {
        if (stage == null) {
            return null;
        }
        
        switch (stage.toUpperCase()) {
            case "SAMPLING":
                return this.samplingImage;
            case "LAYING":
                return this.layingImage;
            case "MARKING":
                return this.markingImage;
            case "CUTTING":
                return this.cuttingImage;
            case "STITCHING":
                return this.stitchingImage;
            case "PRESSING":
                return this.pressingImage;
            case "PACKAGING":
                return this.packagingImage;
            case "SHIPPING":
                return this.shippingImage;
            default:
                throw new IllegalArgumentException("Invalid manufacturing stage: " + stage);
        }
    }
}
