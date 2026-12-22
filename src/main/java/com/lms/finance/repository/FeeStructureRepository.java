package com.lms.finance.repository;

import com.lms.finance.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    Optional<FeeStructure> findByCourseId(String courseId);
    boolean existsByCourseId(String courseId);
}
