package com.erp.feepayment.controller;

import com.erp.feepayment.dto.FeeBillRequest;
import com.erp.feepayment.dto.FeeBillResponse;
import com.erp.feepayment.service.FeeBillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin (Accounts department employee) operations supporting use case 6.1,
 * aligned with 6.2 "CRUD Fee Details": create, view, update, and delete fee
 * bills raised against students.
 */
@RestController
@RequestMapping("/api/admin/fees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminFeeController {

    private final FeeBillService feeBillService;

    @GetMapping
    public List<FeeBillResponse> getAllBills() {
        return feeBillService.getAllBills();
    }

    @GetMapping("/{id}")
    public FeeBillResponse getBill(@PathVariable Long id) {
        return feeBillService.getBillById(id);
    }

    @PostMapping
    public ResponseEntity<FeeBillResponse> createBill(@Valid @RequestBody FeeBillRequest request) {
        FeeBillResponse response = feeBillService.createBill(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public FeeBillResponse updateBill(@PathVariable Long id, @Valid @RequestBody FeeBillRequest request) {
        return feeBillService.updateBill(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBill(@PathVariable Long id) {
        feeBillService.deleteBill(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/mark-overdue")
    public ResponseEntity<Void> markOverdue() {
        feeBillService.markOverdueBills();
        return ResponseEntity.ok().build();
    }
}
