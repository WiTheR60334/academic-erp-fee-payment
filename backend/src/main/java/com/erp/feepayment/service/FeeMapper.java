package com.erp.feepayment.service;

import com.erp.feepayment.dto.FeeBillResponse;
import com.erp.feepayment.dto.PaymentResponse;
import com.erp.feepayment.entity.FeeBill;
import com.erp.feepayment.entity.Payment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Comparator;

@Component
public class FeeMapper {

    public FeeBillResponse toResponse(FeeBill bill) {
        List<PaymentResponse> payments = bill.getPayments().stream()
                .sorted(Comparator.comparing(Payment::getPaidAt).reversed())
                .map(this::toResponse)
                .toList();

        return FeeBillResponse.builder()
                .id(bill.getId())
                .rollNumber(bill.getStudent().getRollNumber())
                .studentName(bill.getStudent().getFullName())
                .billTitle(bill.getBillTitle())
                .totalAmount(bill.getTotalAmount())
                .amountPaid(bill.getAmountPaid())
                .balanceDue(bill.getBalanceDue())
                .dueDate(bill.getDueDate())
                .status(bill.getStatus())
                .payments(payments)
                .build();
    }

    public PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .feeBillId(payment.getFeeBill().getId())
                .billTitle(payment.getFeeBill().getBillTitle())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionReference(payment.getTransactionReference())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
