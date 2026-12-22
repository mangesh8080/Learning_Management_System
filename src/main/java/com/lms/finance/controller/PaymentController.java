package com.lms.finance.controller;

import com.lms.finance.dto.CreatePaymentRequest;
import com.lms.finance.dto.CreateRefundRequest;
import com.lms.finance.dto.PaymentResponse;
import com.lms.finance.dto.RefundResponse;
import com.lms.finance.service.PaymentService;
import com.lms.finance.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Payments & Refunds", description = "Record idempotent payments and process refunds")
public class PaymentController {

    private final PaymentService paymentService;
    private final RefundService refundService;

    public PaymentController(PaymentService paymentService, RefundService refundService) {
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    @PostMapping("/payments")
    @Operation(summary = "Record an idempotent payment against an invoice")
    public ResponseEntity<PaymentResponse> recordPayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.recordPayment(request, idempotencyKey));
    }

    @GetMapping("/invoices/{id}/payments")
    @Operation(summary = "List all payments made for an invoice")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentsByInvoiceId(id));
    }

    @PostMapping("/payments/{id}/refund")
    @Operation(summary = "Refund a payment fully or partially")
    public ResponseEntity<RefundResponse> refundPayment(
            @PathVariable Long id,
            @Valid @RequestBody CreateRefundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(refundService.refundPayment(id, request));
    }
}
