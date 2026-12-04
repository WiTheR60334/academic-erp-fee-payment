package com.erp.feepayment.dto;

import com.erp.feepayment.enums.BillStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeBillResponse {
    private Long id;
    private String rollNumber;
    private String studentName;
    private String billTitle;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balanceDue;
    private LocalDate dueDate;
    private BillStatus status;
    private List<PaymentResponse> payments;
}
