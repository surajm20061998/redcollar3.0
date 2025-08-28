package com.redcollar.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Random;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "customer" })
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", length = 100, nullable = false)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false)
    private OrderStage currentStage = OrderStage.ORDER_MANAGEMENT_INITIALIZATION;
    
    @Column(name = "process_id")
    private Long processId;

    @Column(nullable = false)
    private int quantity;

    @NotNull
    private String color;

    // International/Local sizes
    @Column(name = "size_international", nullable = true)
    private String sizeInternational; // e.g., S, M, L, XL, XXL

    @Column(name = "size_us", nullable = true)
    private Float sizeUS;

    @Column(name = "size_euro", nullable = true)
    private Float sizeEuro;

    // Coat measurements
    @Column(name = "size_chest", nullable = true)
    private Float sizeChest;

    @Column(name = "size_coat_length", nullable = true)
    private Float sizeCoatLength;

    @Column(name = "size_sleeve", nullable = true)
    private Float sizeSleeve;

    @Column(name = "size_arm", nullable = true)
    private Float sizeArm;

    @Column(name = "size_shoulders", nullable = true)
    private Float sizeShoulders;

    // Pant measurements
    @Column(name = "size_waist", nullable = true)
    private Float sizeWaist;

    @Column(name = "size_hips", nullable = true)
    private Float sizeHips;

    @Column(name = "size_inseam_length", nullable = true)
    private Float sizeInseamLength;

    @Column(name = "size_outseam_length", nullable = true)
    private Float sizeOutseamLength;

    @CreationTimestamp
    @Column(name = "created_date")
    private LocalDate createdDate;

    @CreationTimestamp
    @Column(name = "created_time")
    private LocalTime createdTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "last_modified_date")
    private LocalDate lastModifiedDate;

    @JsonFormat(pattern = "HH:mm")
    @Column(name = "last_modified_time")
    private LocalTime lastModifiedTime;

    // Process tracking/status message field
    @Column(name = "order_status_message", nullable = true)
    private String orderStatusMessage;

    // Order process status
    @Column(name = "order_status", nullable = false)
    private String orderStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private User customer;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private OrderImages orderImages;

    public void setOrderImages(OrderImages orderImages) {
        if (orderImages == null) {
            if (this.orderImages != null) {
                this.orderImages = null;
            }
        } else {
            orderImages.setOrder(this);
            this.orderImages = orderImages;
        }
    }

    public OrderImages getOrderImages() {
        return orderImages;
    }

    public void setCustomer(User customer) {
        this.customer = customer;
        if (customer != null && customer.getOrders() == null) {
            customer.setOrders(new ArrayList<>());
        }
        if (customer != null && !customer.getOrders().contains(this)) {
            customer.getOrders().add(this);
        }
    }

    public void setOrderNumber() {
        this.orderNumber = String.valueOf(new Random().nextLong()).substring(1, 11);
    }
}