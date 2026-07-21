package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.TestCharges;
import lombok.*;

import java.sql.Timestamp;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TestChargeInfoDTO {
    int id;

    CompanyUserMinimalInfoDTO associate;

    String collectorName;
    String chargeType;
    String chargeBasedOn;

    Double chargeAmount;
    Double collectorChargeAmount;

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

    public static TestChargeInfoDTO fromTestCharges(TestCharges tests) {
        return TestChargeInfoDTO.builder()
                .id(tests.getId())
                .associate(CompanyUserMinimalInfoDTO.builder().id(tests.getAssociate().getId())
                        .name(tests.getAssociate().getName())
                        .build())
                .collectorName(tests.getCollectorName())
                .chargeType(tests.getChargeType())
                .chargeBasedOn(tests.getChargeBasedOn())
                .chargeAmount(tests.getChargeAmount())
                .collectorChargeAmount(tests.getCollectorChargeAmount())
                .active(tests.getActive())
                .oldChargeAmount(tests.getOldChargeAmount())
                .effectiveFrom(tests.getEffectiveFrom())
                .newChargePct(tests.getNewChargePct())
                .newChargeAmount(tests.getNewChargeAmount())
                .feesNotApplicable(tests.getFeesNotApplicable())
                .tax(tests.getTax())
                .gst(tests.getGst())
                .corporateCode(tests.getCorporateCode())
                .displayName(tests.getDisplayName())
                .build();
    }
}