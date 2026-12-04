package com.erp.feepayment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal Student record required as the fee-bearing entity for use case 6.1.
 * Full student admission/modify/course-selection (1.x) is out of scope for this
 * module but the table is kept consistent with the overall Academic ERP schema
 * referenced in Deliverable #2.
 */
@Entity
@Table(name = "student")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @Column(length = 20)
    private String rollNumber;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 50)
    private String domain;
}
