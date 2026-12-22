package com.lms.finance.repository;

import com.lms.finance.entity.Invoice;
import com.lms.finance.entity.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByStudentId(String studentId);

    boolean existsByStudentIdAndCourseIdAndStatusIn(
            String studentId, String courseId, Collection<InvoiceStatus> statuses);

    @Query("SELECT COALESCE(SUM(i.finalAmount), 0) FROM Invoice i WHERE i.studentId = :studentId")
    BigDecimal sumFinalAmountByStudentId(@Param("studentId") String studentId);
}
