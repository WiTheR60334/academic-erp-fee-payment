package com.erp.feepayment.service;

import com.erp.feepayment.dto.FeeBillRequest;
import com.erp.feepayment.dto.FeeBillResponse;
import com.erp.feepayment.dto.PaymentRequest;
import com.erp.feepayment.dto.PaymentResponse;
import com.erp.feepayment.entity.FeeBill;
import com.erp.feepayment.entity.Payment;
import com.erp.feepayment.entity.Student;
import com.erp.feepayment.entity.User;
import com.erp.feepayment.enums.BillStatus;
import com.erp.feepayment.enums.PaymentStatus;
import com.erp.feepayment.exception.InvalidPaymentException;
import com.erp.feepayment.exception.ResourceNotFoundException;
import com.erp.feepayment.exception.UnauthorizedAccessException;
import com.erp.feepayment.repository.FeeBillRepository;
import com.erp.feepayment.repository.PaymentRepository;
import com.erp.feepayment.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FeeBillService {

    private final FeeBillRepository feeBillRepository;
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final FeeMapper feeMapper;

    // ---------- Student-facing operations ----------

    /** 6.1: Display the student's bills which are due (and all bills in general). */
    @Transactional(readOnly = true)
    public List<FeeBillResponse> getBillsForStudent(String rollNumber) {
        return feeBillRepository.findByStudent_RollNumber(rollNumber).stream()
                .map(feeMapper::toResponse)
                .toList();
    }

    /** 6.3: due bill + all previously paid bills with instalment-level detail. */
    @Transactional(readOnly = true)
    public List<FeeBillResponse> getBillHistoryForStudent(String rollNumber) {
        return getBillsForStudent(rollNumber);
    }

    /**
     * 6.1: Allow the student to pay a bill in multiple instalments, tracking
     * all of them towards the total payment. Enforces:
     *   - the bill belongs to the authenticated student (RBAC + ownership)
     *   - amount > 0
     *   - amount does not exceed the remaining balance due (no overpayment)
     *   - a bill already fully PAID cannot accept further payments
     */
    @Transactional
    public PaymentResponse makePayment(User currentUser, PaymentRequest request) {
        FeeBill bill = feeBillRepository.findById(request.getFeeBillId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee bill not found with id: " + request.getFeeBillId()));

        if (!bill.getStudent().getRollNumber().equals(currentUser.getRollNumber())) {
            throw new UnauthorizedAccessException("You may only pay your own fee bills");
        }

        if (bill.getStatus() == BillStatus.PAID) {
            throw new InvalidPaymentException("This bill has already been paid in full");
        }

        BigDecimal balanceDue = bill.getBalanceDue();
        if (request.getAmount().compareTo(balanceDue) > 0) {
            throw new InvalidPaymentException(
                    "Payment amount (" + request.getAmount() + ") exceeds the balance due (" + balanceDue + ")");
        }

        Payment payment = Payment.builder()
                .feeBill(bill)
                .amount(request.getAmount())
                .status(PaymentStatus.SUCCESS)
                .transactionReference("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .build();
        paymentRepository.save(payment);

        bill.setAmountPaid(bill.getAmountPaid().add(request.getAmount()));
        if (bill.getAmountPaid().compareTo(bill.getTotalAmount()) >= 0) {
            bill.setStatus(BillStatus.PAID);
        } else {
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        }
        feeBillRepository.save(bill);

        return feeMapper.toResponse(payment);
    }

    // ---------- Admin-facing operations (Deliverable: Accounts dept / CRUD fee details, 6.2) ----------

    @Transactional(readOnly = true)
    public List<FeeBillResponse> getAllBills() {
        return feeBillRepository.findAll().stream()
                .map(feeMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FeeBillResponse getBillById(Long id) {
        FeeBill bill = feeBillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee bill not found with id: " + id));
        return feeMapper.toResponse(bill);
    }

    @Transactional
    public FeeBillResponse createBill(FeeBillRequest request) {
        Student student = studentRepository.findById(request.getRollNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No student found with roll number: " + request.getRollNumber()));

        FeeBill bill = FeeBill.builder()
                .student(student)
                .billTitle(request.getBillTitle())
                .totalAmount(request.getTotalAmount())
                .amountPaid(BigDecimal.ZERO)
                .dueDate(request.getDueDate())
                .status(BillStatus.PENDING)
                .build();

        feeBillRepository.save(bill);
        return feeMapper.toResponse(bill);
    }

    @Transactional
    public FeeBillResponse updateBill(Long id, FeeBillRequest request) {
        FeeBill bill = feeBillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee bill not found with id: " + id));

        if (request.getTotalAmount().compareTo(bill.getAmountPaid()) < 0) {
            throw new InvalidPaymentException(
                    "New total amount (" + request.getTotalAmount() + ") cannot be less than the amount already paid (" + bill.getAmountPaid() + ")");
        }

        bill.setBillTitle(request.getBillTitle());
        bill.setTotalAmount(request.getTotalAmount());
        bill.setDueDate(request.getDueDate());
        recalculateStatus(bill);

        feeBillRepository.save(bill);
        return feeMapper.toResponse(bill);
    }

    @Transactional
    public void deleteBill(Long id) {
        FeeBill bill = feeBillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee bill not found with id: " + id));

        if (bill.getAmountPaid().compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidPaymentException(
                    "Cannot delete a bill that already has recorded payments against it");
        }

        feeBillRepository.delete(bill);
    }

    /** Admin utility: flags bills past due date that are not yet fully paid. */
    @Transactional
    public void markOverdueBills() {
        List<FeeBill> all = feeBillRepository.findAll();
        LocalDate today = LocalDate.now();
        for (FeeBill bill : all) {
            if (bill.getStatus() != BillStatus.PAID && bill.getDueDate().isBefore(today)) {
                bill.setStatus(BillStatus.OVERDUE);
                feeBillRepository.save(bill);
            }
        }
    }

    private void recalculateStatus(FeeBill bill) {
        if (bill.getAmountPaid().compareTo(BigDecimal.ZERO) == 0) {
            bill.setStatus(bill.getDueDate().isBefore(LocalDate.now()) ? BillStatus.OVERDUE : BillStatus.PENDING);
        } else if (bill.getAmountPaid().compareTo(bill.getTotalAmount()) >= 0) {
            bill.setStatus(BillStatus.PAID);
        } else {
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        }
    }
}
