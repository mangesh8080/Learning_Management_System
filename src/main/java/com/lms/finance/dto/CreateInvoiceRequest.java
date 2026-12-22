package com.lms.finance.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateInvoiceRequest(
        @NotBlank(message = "studentId is required")
        String studentId,

        @NotBlank(message = "courseId is required")
        String courseId,

        @DecimalMin(value = "0.00", message = "discountPercent cannot be negative")
        @DecimalMax(value = "100.00", message = "discountPercent cannot exceed 100")
        @Digits(integer = 3, fraction = 2, message = "discountPercent must have at most 2 decimal places")
        BigDecimal discountPercent
) {}
