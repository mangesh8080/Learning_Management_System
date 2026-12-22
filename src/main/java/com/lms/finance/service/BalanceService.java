package com.lms.finance.service;

import com.lms.finance.dto.StudentBalanceResponse;
import com.lms.finance.repository.InvoiceRepository;
import com.lms.finance.repository.PaymentRepository;
import com.lms.finance.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class BalanceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    public BalanceService(InvoiceRepository invoiceRepository,
                          PaymentRepository paymentRepository,
                          RefundRepository refundRepository) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
    }

    @Transactional(readOnly = true)
    public StudentBalanceResponse getStudentBalance(String studentId) {
        BigDecimal totalBilled = invoiceRepository.sumFinalAmountByStudentId(studentId)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPaid = paymentRepository.sumAmountByStudentId(studentId)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRefunded = refundRepository.sumAmountByStudentId(studentId)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal netPaid = totalPaid.subtract(totalRefunded);
        BigDecimal outstandingAmount = totalBilled.subtract(netPaid).setScale(2, RoundingMode.HALF_UP);

        return new StudentBalanceResponse(
                studentId,
                totalBilled,
                totalPaid,
                totalRefunded,
                outstandingAmount
        );
    }
}
