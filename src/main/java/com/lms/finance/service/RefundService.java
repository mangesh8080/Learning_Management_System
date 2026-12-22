package com.lms.finance.service;

import com.lms.finance.dto.CreateRefundRequest;
import com.lms.finance.dto.RefundResponse;
import com.lms.finance.entity.Payment;
import com.lms.finance.entity.Refund;
import com.lms.finance.exception.BusinessRuleException;
import com.lms.finance.exception.ResourceNotFoundException;
import com.lms.finance.repository.PaymentRepository;
import com.lms.finance.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceService invoiceService;

    public RefundService(RefundRepository refundRepository,
                         PaymentRepository paymentRepository,
                         InvoiceService invoiceService) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceService = invoiceService;
    }

    @Transactional
    public RefundResponse refundPayment(Long paymentId, CreateRefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        BigDecimal refundAmount = request.amount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal alreadyRefunded = refundRepository.sumAmountByPaymentId(paymentId)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal remainingRefundable = payment.getAmount().subtract(alreadyRefunded)
                .setScale(2, RoundingMode.HALF_UP);

        if (refundAmount.compareTo(remainingRefundable) > 0) {
            throw new BusinessRuleException(
                    "Refund amount (" + refundAmount + ") exceeds remaining refundable amount ("
                            + remainingRefundable + ") for payment id: " + paymentId);
        }

        Refund refund = new Refund(payment, refundAmount, request.reason());
        Refund saved = refundRepository.save(refund);

        // Recalculate invoice status atomically within the same transaction
        invoiceService.recalculateAndUpdateStatus(payment.getInvoice());

        return new RefundResponse(
                saved.getId(),
                payment.getId(),
                payment.getInvoice().getId(),
                saved.getAmount(),
                saved.getReason(),
                saved.getCreatedAt()
        );
    }
}
