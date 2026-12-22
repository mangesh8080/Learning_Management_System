package com.lms.finance.controller;

import com.lms.finance.dto.CreateInvoiceRequest;
import com.lms.finance.dto.InvoiceResponse;
import com.lms.finance.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Invoices", description = "Generate and retrieve student invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/invoices")
    @Operation(summary = "Generate an invoice for a student and course")
    public ResponseEntity<InvoiceResponse> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(invoiceService.createInvoice(request));
    }

    @GetMapping("/invoices/{id}")
    @Operation(summary = "Get invoice details with payment status and balances")
    public ResponseEntity<InvoiceResponse> getInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    @GetMapping("/students/{studentId}/invoices")
    @Operation(summary = "List all invoices of a student")
    public ResponseEntity<List<InvoiceResponse>> getStudentInvoices(@PathVariable String studentId) {
        return ResponseEntity.ok(invoiceService.getInvoicesByStudentId(studentId));
    }
}
