package com.lms.finance.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateRefundRequest(
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "amount must have at most 2 decimal places")
        BigDecimal amount,

        @Size(max = 500, message = "reason cannot exceed 500 characters")
        String reason
) {}
