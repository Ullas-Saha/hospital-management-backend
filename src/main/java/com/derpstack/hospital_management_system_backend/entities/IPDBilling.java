package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "ipd_billing")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDBilling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Setter
    String generatedBillId;

    @OneToOne(cascade = CascadeType.ALL)
    IPDAdmission ipdAdmission;

    Double grossBill;
    Double itemDiscounts;
    Double subTotal;

    @ManyToOne(cascade = CascadeType.ALL)
    Discounts discounts;

    Double overAllDiscount;
    Double totalBeforeTax;
    Double taxAmount;
    Double netTotal;
    Double roundOff;

    Double totalPaid;
    Double totalDue;

    Double advance;

    @ManyToOne
    Companies company;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}
