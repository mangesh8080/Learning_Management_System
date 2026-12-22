package com.lms.finance.service;

import com.lms.finance.dto.CreateFeeStructureRequest;
import com.lms.finance.dto.FeeStructureResponse;
import com.lms.finance.entity.FeeStructure;
import com.lms.finance.exception.DuplicateResourceException;
import com.lms.finance.exception.ResourceNotFoundException;
import com.lms.finance.repository.FeeStructureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;

@Service
public class FeeStructureService {

    private final FeeStructureRepository feeStructureRepository;

    public FeeStructureService(FeeStructureRepository feeStructureRepository) {
        this.feeStructureRepository = feeStructureRepository;
    }

    @Transactional
    public FeeStructureResponse createFeeStructure(CreateFeeStructureRequest request) {
        if (feeStructureRepository.existsByCourseId(request.courseId())) {
            throw new DuplicateResourceException(
                    "Fee structure already exists for courseId: " + request.courseId());
        }

        FeeStructure feeStructure = new FeeStructure(
                request.courseId(),
                request.totalAmount().setScale(2, RoundingMode.HALF_UP),
                request.currency().toUpperCase(),
                request.installmentsAllowed()
        );

        FeeStructure saved = feeStructureRepository.save(feeStructure);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FeeStructureResponse getByCourseId(String courseId) {
        FeeStructure feeStructure = feeStructureRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee structure not found for courseId: " + courseId));
        return toResponse(feeStructure);
    }

    private FeeStructureResponse toResponse(FeeStructure fs) {
        return new FeeStructureResponse(
                fs.getId(),
                fs.getCourseId(),
                fs.getTotalAmount(),
                fs.getCurrency(),
                fs.getInstallmentsAllowed(),
                fs.getCreatedAt()
        );
    }
}
