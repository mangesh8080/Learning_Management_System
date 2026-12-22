package com.lms.finance.dto;

import com.lms.finance.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long invoiceId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String idempotencyKey,
        LocalDateTime createdAt
) {}
