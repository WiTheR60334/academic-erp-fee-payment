package com.erp.feepayment.repository;

import com.erp.feepayment.entity.FeeBill;
import com.erp.feepayment.enums.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeBillRepository extends JpaRepository<FeeBill, Long> {

    List<FeeBill> findByStudent_RollNumber(String rollNumber);

    List<FeeBill> findByStudent_RollNumberAndStatusIn(String rollNumber, List<BillStatus> statuses);
}
