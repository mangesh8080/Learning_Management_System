package com.lms.finance.service;

import com.lms.finance.dto.CreateInvoiceRequest;
import com.lms.finance.dto.InvoiceResponse;
import com.lms.finance.entity.FeeStructure;
import com.lms.finance.entity.Invoice;
import com.lms.finance.entity.InvoiceStatus;
import com.lms.finance.exception.DuplicateResourceException;
import com.lms.finance.exception.ResourceNotFoundException;
import com.lms.finance.repository.FeeStructureRepository;
import com.lms.finance.repository.InvoiceRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private FeeStructureRepository feeStructureRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private RefundRepository refundRepository;

    @InjectMocks
    private InvoiceService invoiceService;

    @Test
    void createInvoice_withDiscount_appliesExactBigDecimalRounding() {
        FeeStructure fs = new FeeStructure("CS101", new BigDecimal("999.99"), "INR", 3);
        when(invoiceRepository.existsByStudentIdAndCourseIdAndStatusIn(eq("STU-1"), eq("CS101"), any()))
                .thenReturn(false);
        when(feeStructureRepository.findByCourseId("CS101")).thenReturn(Optional.of(fs));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> {
            Invoice saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(paymentRepository.sumAmountByInvoiceId(1L)).thenReturn(BigDecimal.ZERO);
        when(refundRepository.sumAmountByInvoiceId(1L)).thenReturn(BigDecimal.ZERO);

        CreateInvoiceRequest request = new CreateInvoiceRequest("STU-1", "CS101", new BigDecimal("15"));
        InvoiceResponse response = invoiceService.createInvoice(request);

        // 999.99 * 15% = 149.9985 -> HALF_UP = 150.00 -> final = 849.99
        assertThat(response.baseAmount()).isEqualByComparingTo("999.99");
        assertThat(response.finalAmount()).isEqualByComparingTo("849.99");
        assertThat(response.outstandingAmount()).isEqualByComparingTo("849.99");
        assertThat(response.status()).isEqualTo(InvoiceStatus.CREATED);
    }

    @Test
    void createInvoice_whenActiveInvoiceExists_throwsDuplicateResourceException() {
        when(invoiceRepository.existsByStudentIdAndCourseIdAndStatusIn(eq("STU-1"), eq("CS101"), any()))
                .thenReturn(true);

        CreateInvoiceRequest request = new CreateInvoiceRequest("STU-1", "CS101", BigDecimal.ZERO);

        assertThatThrownBy(() -> invoiceService.createInvoice(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("active invoice already exists");
    }

    @Test
    void createInvoice_whenFeeStructureMissing_throwsResourceNotFoundException() {
        when(invoiceRepository.existsByStudentIdAndCourseIdAndStatusIn(eq("STU-1"), eq("UNKNOWN"), any()))
                .thenReturn(false);
        when(feeStructureRepository.findByCourseId("UNKNOWN")).thenReturn(Optional.empty());

        CreateInvoiceRequest request = new CreateInvoiceRequest("STU-1", "UNKNOWN", BigDecimal.ZERO);

        assertThatThrownBy(() -> invoiceService.createInvoice(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
