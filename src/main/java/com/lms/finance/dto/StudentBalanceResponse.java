package com.lms.finance.dto;

import java.math.BigDecimal;

public record StudentBalanceResponse(
        String studentId,
        BigDecimal totalBilled,
        BigDecimal totalPaid,
        BigDecimal totalRefunded,
        BigDecimal outstandingAmount
) {}
