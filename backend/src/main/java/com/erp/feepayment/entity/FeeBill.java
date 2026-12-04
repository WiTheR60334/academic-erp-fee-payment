package com.erp.feepayment.entity;

import com.erp.feepayment.enums.BillStatus;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A single fee bill raised against a student. A student may have multiple bills
 * (e.g. Tuition Fee Sem 1, Hostel Fee Sem 1). Each bill can be paid across
 * multiple instalments (see Payment entity) and tracks running due amount.
 */
@Entity
@Table(name = "fee_bill")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "roll_number", nullable = false)
    private Student student;

    @Column(nullable = false, length = 100)
    private String billTitle;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @NotNull
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountPaid;

    @NotNull
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "feeBill", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<Payment> payments = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.amountPaid == null) {
            this.amountPaid = BigDecimal.ZERO;
        }
    }

    @Transient
    public BigDecimal getBalanceDue() {
        return this.totalAmount.subtract(this.amountPaid);
    }
}
