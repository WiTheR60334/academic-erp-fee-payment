package com.erp.feepayment.controller;

import com.erp.feepayment.dto.FeeBillResponse;
import com.erp.feepayment.dto.PaymentRequest;
import com.erp.feepayment.dto.PaymentResponse;
import com.erp.feepayment.entity.User;
import com.erp.feepayment.service.FeeBillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Use Case 6.1 - Student Fee Payment.
 * All endpoints are restricted to the STUDENT role, and the service layer
 * additionally enforces that a student can only see/pay their own bills.
 */
@RestController
@RequestMapping("/api/student/fees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentFeeController {

    private final FeeBillService feeBillService;

    /** Display the student's bills which are due (and paid history). */
    @GetMapping
    public List<FeeBillResponse> getMyBills(@AuthenticationPrincipal User user) {
        return feeBillService.getBillsForStudent(user.getRollNumber());
    }

    /** 6.3: Full bill history including instalments and receipts. */
    @GetMapping("/history")
    public List<FeeBillResponse> getMyBillHistory(@AuthenticationPrincipal User user) {
        return feeBillService.getBillHistoryForStudent(user.getRollNumber());
    }

    /** Pay a bill, in full or as one instalment of several. */
    @PostMapping("/pay")
    public ResponseEntity<PaymentResponse> payBill(@AuthenticationPrincipal User user,
                                                     @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = feeBillService.makePayment(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
