package com.redcollar.model;

import javax.persistence.*;
import lombok.Data;

@Entity
@Table(name = "order_qc")
@Data
public class OrderQc {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    // Sampling Stage QC
    @Column(name = "sampling_qc_score")
    private Integer samplingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sampling_qc_status", length = 20)
    private QcStatus samplingQcStatus;
    
    // Laying Stage QC
    @Column(name = "laying_qc_score")
    private Integer layingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "laying_qc_status", length = 20)
    private QcStatus layingQcStatus;
    
    // Marking Stage QC
    @Column(name = "marking_qc_score")
    private Integer markingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "marking_qc_status", length = 20)
    private QcStatus markingQcStatus;
    
    // Cutting Stage QC
    @Column(name = "cutting_qc_score")
    private Integer cuttingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "cutting_qc_status", length = 20)
    private QcStatus cuttingQcStatus;
    
    // Stitching Stage QC
    @Column(name = "stitching_qc_score")
    private Integer stitchingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "stitching_qc_status", length = 20)
    private QcStatus stitchingQcStatus;
    
    // No per-activity QC fields for Checking; handled via aggregate_qc_score and final_qc_status
    
    // Pressing Stage QC
    @Column(name = "pressing_qc_score")
    private Integer pressingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "pressing_qc_status", length = 20)
    private QcStatus pressingQcStatus;
    
    // Packaging Stage QC
    @Column(name = "packaging_qc_score")
    private Integer packagingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "packaging_qc_status", length = 20)
    private QcStatus packagingQcStatus;
    
    // Shipping Stage QC
    @Column(name = "shipping_qc_score")
    private Integer shippingQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "shipping_qc_status", length = 20)
    private QcStatus shippingQcStatus;
    
    // Aggregate QC
    @Column(name = "aggregate_qc_score")
    private Integer aggregateQcScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "final_qc_status", length = 20)
    private QcStatus finalQcStatus;
    
    @Column(name = "qc_notes", columnDefinition = "TEXT")
    private String qcNotes;
    
    public enum QcStatus {
        PASS, FAIL
    }
}
