package com.lms.finance.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_structures")
public class FeeStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String courseId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private Integer installmentsAllowed;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public FeeStructure() {
    }

    public FeeStructure(String courseId, BigDecimal totalAmount, String currency, Integer installmentsAllowed) {
        this.courseId = courseId;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.installmentsAllowed = installmentsAllowed;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Integer getInstallmentsAllowed() { return installmentsAllowed; }
    public void setInstallmentsAllowed(Integer installmentsAllowed) { this.installmentsAllowed = installmentsAllowed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
