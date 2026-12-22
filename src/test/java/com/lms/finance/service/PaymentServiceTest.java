package com.lms.finance.service;

import com.lms.finance.dto.CreatePaymentRequest;
import com.lms.finance.dto.PaymentResponse;
import com.lms.finance.entity.Invoice;
import com.lms.finance.entity.Payment;
import com.lms.finance.entity.PaymentMethod;
import com.lms.finance.exception.BusinessRuleException;
import com.lms.finance.repository.InvoiceRepository;
import com.lms.finance.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void recordPayment_withSameIdempotencyKey_returnsExistingPaymentWithoutSavingAgain() {
        Invoice invoice = new Invoice("STU-1", "CS101", new BigDecimal("1000.00"),
                BigDecimal.ZERO, new BigDecimal("1000.00"), "INR");
        invoice.setId(1L);

        Payment existing = new Payment(invoice, new BigDecimal("400.00"), PaymentMethod.UPI, "key-123");
        existing.setId(10L);

        when(paymentRepository.findByIdempotencyKey("key-123")).thenReturn(Optional.of(existing));

        CreatePaymentRequest request = new CreatePaymentRequest(1L, new BigDecimal("400.00"), PaymentMethod.UPI);
        PaymentResponse response = paymentService.recordPayment(request, "key-123");

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.amount()).isEqualByComparingTo("400.00");
        verify(paymentRepository, never()).save(any());
        verify(invoiceService, never()).recalculateAndUpdateStatus(any());
    }

    @Test
    void recordPayment_whenExceedingOutstandingAmount_throwsBusinessRuleException() {
        Invoice invoice = new Invoice("STU-1", "CS101", new BigDecimal("1000.00"),
                BigDecimal.ZERO, new BigDecimal("1000.00"), "INR");
        invoice.setId(1L);

        when(paymentRepository.findByIdempotencyKey("key-overpay")).thenReturn(Optional.empty());
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(invoiceService.getOutstandingAmount(invoice)).thenReturn(new BigDecimal("300.00"));

        CreatePaymentRequest request = new CreatePaymentRequest(1L, new BigDecimal("350.00"), PaymentMethod.CARD);

        assertThatThrownBy(() -> paymentService.recordPayment(request, "key-overpay"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exceeds outstanding invoice balance");
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void recordPayment_validAmount_savesPaymentAndUpdatesInvoiceStatus() {
        Invoice invoice = new Invoice("STU-1", "CS101", new BigDecimal("1000.00"),
                BigDecimal.ZERO, new BigDecimal("1000.00"), "INR");
        invoice.setId(1L);

        when(paymentRepository.findByIdempotencyKey("key-valid")).thenReturn(Optional.empty());
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(invoiceService.getOutstandingAmount(invoice)).thenReturn(new BigDecimal("1000.00"));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });

        CreatePaymentRequest request = new CreatePaymentRequest(1L, new BigDecimal("400.00"), PaymentMethod.UPI);
        PaymentResponse response = paymentService.recordPayment(request, "key-valid");

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.amount()).isEqualByComparingTo("400.00");
        verify(invoiceService).recalculateAndUpdateStatus(invoice);
    }
}
