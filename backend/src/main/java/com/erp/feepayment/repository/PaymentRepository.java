package com.erp.feepayment.repository;

import com.erp.feepayment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByFeeBill_IdOrderByPaidAtAsc(Long feeBillId);

    List<Payment> findByFeeBill_Student_RollNumberOrderByPaidAtDesc(String rollNumber);
}
