package com.lms.finance.controller;

import com.lms.finance.dto.StudentBalanceResponse;
import com.lms.finance.service.BalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Student Balance", description = "View aggregated student financial summary")
public class StudentBalanceController {

    private final BalanceService balanceService;

    public StudentBalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping("/{studentId}/balance")
    @Operation(summary = "Get total billed, total paid, total refunded, and outstanding balance for a student")
    public ResponseEntity<StudentBalanceResponse> getStudentBalance(@PathVariable String studentId) {
        return ResponseEntity.ok(balanceService.getStudentBalance(studentId));
    }
}
