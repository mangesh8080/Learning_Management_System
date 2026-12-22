package com.lms.finance.service;

import com.lms.finance.dto.StudentBalanceResponse;
import com.lms.finance.repository.InvoiceRepository;
import com.lms.finance.repository.PaymentRepository;
import com.lms.finance.repository.RefundRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private RefundRepository refundRepository;

    @InjectMocks
    private BalanceService balanceService;

    @Test
    void getStudentBalance_computesAccurateTotalsAndOutstanding() {
        when(invoiceRepository.sumFinalAmountByStudentId("STU-1")).thenReturn(new BigDecimal("10000.00"));
        when(paymentRepository.sumAmountByStudentId("STU-1")).thenReturn(new BigDecimal("7500.00"));
        when(refundRepository.sumAmountByStudentId("STU-1")).thenReturn(new BigDecimal("1500.00"));

        StudentBalanceResponse response = balanceService.getStudentBalance("STU-1");

        // netPaid = 7500 - 1500 = 6000; outstanding = 10000 - 6000 = 4000
        assertThat(response.totalBilled()).isEqualByComparingTo("10000.00");
        assertThat(response.totalPaid()).isEqualByComparingTo("7500.00");
        assertThat(response.totalRefunded()).isEqualByComparingTo("1500.00");
        assertThat(response.outstandingAmount()).isEqualByComparingTo("4000.00");
    }
}
