package com.lms.finance.dto;

import com.lms.finance.entity.InvoiceStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceResponse(
        Long id,
        String studentId,
        String courseId,
        BigDecimal baseAmount,
        BigDecimal discountPercent,
        BigDecimal finalAmount,
        BigDecimal totalPaid,
        BigDecimal totalRefunded,
        BigDecimal netPaid,
        BigDecimal outstandingAmount,
        String currency,
        InvoiceStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
