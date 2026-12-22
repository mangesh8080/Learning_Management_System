package com.lms.finance.service;

import com.lms.finance.dto.CreatePaymentRequest;
import com.lms.finance.dto.PaymentResponse;
import com.lms.finance.entity.Invoice;
import com.lms.finance.entity.Payment;
import com.lms.finance.exception.BusinessRuleException;
import com.lms.finance.exception.ResourceNotFoundException;
import com.lms.finance.repository.InvoiceRepository;
import com.lms.finance.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public PaymentService(PaymentRepository paymentRepository,
                          InvoiceRepository invoiceRepository,
                          InvoiceService invoiceService) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
    }

    @Transactional
    public PaymentResponse recordPayment(CreatePaymentRequest request, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessRuleException("Idempotency-Key header must not be blank");
        }

        // Idempotency check: return existing payment if this key was already processed
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingPayment.isPresent()) {
            return toResponse(existingPayment.get());
        }

        Invoice invoice = invoiceRepository.findById(request.invoiceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice not found with id: " + request.invoiceId()));

        BigDecimal paymentAmount = request.amount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal outstanding = invoiceService.getOutstandingAmount(invoice);

        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Invoice is already fully paid");
        }

        if (paymentAmount.compareTo(outstanding) > 0) {
            throw new BusinessRuleException(
                    "Payment amount (" + paymentAmount + ") exceeds outstanding invoice balance (" + outstanding + ")");
        }

        Payment payment = new Payment(invoice, paymentAmount, request.paymentMethod(), idempotencyKey);
        Payment saved = paymentRepository.save(payment);

        // Update invoice status atomically within the same transaction
        invoiceService.recalculateAndUpdateStatus(invoice);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByInvoiceId(Long invoiceId) {
        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResourceNotFoundException("Invoice not found with id: " + invoiceId);
        }
        return paymentRepository.findByInvoiceId(invoiceId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getInvoice().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getIdempotencyKey(),
                payment.getCreatedAt()
        );
    }
}
