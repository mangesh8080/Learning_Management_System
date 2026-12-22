package com.lms.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FeeStructureResponse(
        Long id,
        String courseId,
        BigDecimal totalAmount,
        String currency,
        Integer installmentsAllowed,
        LocalDateTime createdAt
) {}
