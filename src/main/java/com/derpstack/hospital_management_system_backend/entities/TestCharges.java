package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.sql.Timestamp;

@Entity
@Table(name = "test_charges")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCharges {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    Tests tests;

    @ManyToOne
    Associates associate;

    String collectorName;

    @NotNull
    String chargeType;

    @NotNull
    String chargeBasedOn;

    @NotNull
    Double chargeAmount;

    Double collectorChargeAmount;

    @NotNull
    Boolean active;

    Double oldChargeAmount;

    Timestamp effectiveFrom;

    String newChargePct;
    Double newChargeAmount;

    Integer feesNotApplicable;

    Double tax;
    Double gst;

    String corporateCode;
    String displayName;
}
