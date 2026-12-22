package com.lms.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(
        Long id,
        Long paymentId,
        Long invoiceId,
        BigDecimal amount,
        String reason,
        LocalDateTime createdAt
) {}
