package com.lms.finance.service;

import com.lms.finance.dto.CreateRefundRequest;
import com.lms.finance.dto.RefundResponse;
import com.lms.finance.entity.Invoice;
import com.lms.finance.entity.Payment;
import com.lms.finance.entity.PaymentMethod;
import com.lms.finance.entity.Refund;
import com.lms.finance.exception.BusinessRuleException;
import com.lms.finance.repository.PaymentRepository;
import com.lms.finance.repository.RefundRepository;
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
class RefundServiceTest {

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private InvoiceService invoiceService;

    @InjectMocks
    private RefundService refundService;

    @Test
    void refundPayment_whenCumulativeRefundExceedsPaymentAmount_throwsBusinessRuleException() {
        Invoice invoice = new Invoice("STU-1", "CS101", new BigDecimal("1000.00"),
                BigDecimal.ZERO, new BigDecimal("1000.00"), "INR");
        invoice.setId(1L);
        Payment payment = new Payment(invoice, new BigDecimal("500.00"), PaymentMethod.CARD, "k1");
        payment.setId(10L);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(refundRepository.sumAmountByPaymentId(10L)).thenReturn(new BigDecimal("300.00"));

        CreateRefundRequest request = new CreateRefundRequest(new BigDecimal("250.00"), "Duplicate charge");

        assertThatThrownBy(() -> refundService.refundPayment(10L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exceeds remaining refundable amount");
        verify(refundRepository, never()).save(any());
    }

    @Test
    void refundPayment_validPartialRefund_savesRefundAndRecalculatesInvoiceStatus() {
        Invoice invoice = new Invoice("STU-1", "CS101", new BigDecimal("1000.00"),
                BigDecimal.ZERO, new BigDecimal("1000.00"), "INR");
        invoice.setId(1L);
        Payment payment = new Payment(invoice, new BigDecimal("500.00"), PaymentMethod.CARD, "k1");
        payment.setId(10L);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(refundRepository.sumAmountByPaymentId(10L)).thenReturn(new BigDecimal("100.00"));
        when(refundRepository.save(any(Refund.class))).thenAnswer(inv -> {
            Refund r = inv.getArgument(0);
            r.setId(20L);
            return r;
        });

        CreateRefundRequest request = new CreateRefundRequest(new BigDecimal("200.00"), "Course discount adjustment");
        RefundResponse response = refundService.refundPayment(10L, request);

        assertThat(response.id()).isEqualTo(20L);
        assertThat(response.amount()).isEqualByComparingTo("200.00");
        verify(invoiceService).recalculateAndUpdateStatus(invoice);
    }
}
