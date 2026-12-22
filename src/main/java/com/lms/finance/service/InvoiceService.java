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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class InvoiceService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final List<InvoiceStatus> ACTIVE_STATUSES =
            List.of(InvoiceStatus.CREATED, InvoiceStatus.PARTIALLY_PAID);

    private final InvoiceRepository invoiceRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          FeeStructureRepository feeStructureRepository,
                          PaymentRepository paymentRepository,
                          RefundRepository refundRepository) {
        this.invoiceRepository = invoiceRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
    }

    @Transactional
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        if (invoiceRepository.existsByStudentIdAndCourseIdAndStatusIn(
                request.studentId(), request.courseId(), ACTIVE_STATUSES)) {
            throw new DuplicateResourceException(
                    "An active invoice already exists for studentId=" + request.studentId()
                            + " and courseId=" + request.courseId());
        }

        FeeStructure feeStructure = feeStructureRepository.findByCourseId(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee structure not found for courseId: " + request.courseId()));

        BigDecimal baseAmount = feeStructure.getTotalAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountPercent = request.discountPercent() != null
                ? request.discountPercent().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discountAmount = baseAmount.multiply(discountPercent)
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal finalAmount = baseAmount.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice(
                request.studentId(),
                request.courseId(),
                baseAmount,
                discountPercent,
                finalAmount,
                feeStructure.getCurrency()
        );

        if (finalAmount.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        }

        Invoice saved = invoiceRepository.save(invoice);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
        return toResponse(invoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByStudentId(String studentId) {
        return invoiceRepository.findByStudentId(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recalculates and persists the invoice status based on netPaid = totalPaid - totalRefunded.
     * Must be called inside an active transaction after any payment or refund.
     */
    public void recalculateAndUpdateStatus(Invoice invoice) {
        BigDecimal totalPaid = paymentRepository.sumAmountByInvoiceId(invoice.getId());
        BigDecimal totalRefunded = refundRepository.sumAmountByInvoiceId(invoice.getId());
        BigDecimal netPaid = totalPaid.subtract(totalRefunded).setScale(2, RoundingMode.HALF_UP);

        if (netPaid.compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(invoice.getFinalAmount().compareTo(BigDecimal.ZERO) == 0
                    ? InvoiceStatus.PAID
                    : InvoiceStatus.CREATED);
        } else if (netPaid.compareTo(invoice.getFinalAmount()) < 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PAID);
        }

        invoiceRepository.save(invoice);
    }

    public BigDecimal getOutstandingAmount(Invoice invoice) {
        BigDecimal totalPaid = paymentRepository.sumAmountByInvoiceId(invoice.getId());
        BigDecimal totalRefunded = refundRepository.sumAmountByInvoiceId(invoice.getId());
        BigDecimal netPaid = totalPaid.subtract(totalRefunded);
        return invoice.getFinalAmount().subtract(netPaid).setScale(2, RoundingMode.HALF_UP);
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        BigDecimal totalPaid = paymentRepository.sumAmountByInvoiceId(invoice.getId())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRefunded = refundRepository.sumAmountByInvoiceId(invoice.getId())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal netPaid = totalPaid.subtract(totalRefunded).setScale(2, RoundingMode.HALF_UP);
        BigDecimal outstanding = invoice.getFinalAmount().subtract(netPaid).setScale(2, RoundingMode.HALF_UP);

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getStudentId(),
                invoice.getCourseId(),
                invoice.getBaseAmount(),
                invoice.getDiscountPercent(),
                invoice.getFinalAmount(),
                totalPaid,
                totalRefunded,
                netPaid,
                outstanding,
                invoice.getCurrency(),
                invoice.getStatus(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }
}
