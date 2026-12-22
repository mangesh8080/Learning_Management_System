package com.lms.finance.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateFeeStructureRequest(
        @NotBlank(message = "courseId is required")
        String courseId,

        @NotNull(message = "totalAmount is required")
        @DecimalMin(value = "0.01", message = "totalAmount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "totalAmount must have at most 2 decimal places")
        BigDecimal totalAmount,

        @NotBlank(message = "currency is required")
        @Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code (e.g., INR, USD)")
        String currency,

        @NotNull(message = "installmentsAllowed is required")
        @Min(value = 1, message = "installmentsAllowed must be at least 1")
        Integer installmentsAllowed
) {}
