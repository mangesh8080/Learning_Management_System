package com.lms.finance.controller;

import com.lms.finance.dto.CreateFeeStructureRequest;
import com.lms.finance.dto.FeeStructureResponse;
import com.lms.finance.service.FeeStructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fee-structures")
@Tag(name = "Fee Structures", description = "Manage course fee structures")
public class FeeStructureController {

    private final FeeStructureService feeStructureService;

    public FeeStructureController(FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    @PostMapping
    @Operation(summary = "Create a fee structure for a course")
    public ResponseEntity<FeeStructureResponse> createFeeStructure(
            @Valid @RequestBody CreateFeeStructureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feeStructureService.createFeeStructure(request));
    }

    @GetMapping("/{courseId}")
    @Operation(summary = "Get the fee structure of a course")
    public ResponseEntity<FeeStructureResponse> getFeeStructure(@PathVariable String courseId) {
        return ResponseEntity.ok(feeStructureService.getByCourseId(courseId));
    }
}
