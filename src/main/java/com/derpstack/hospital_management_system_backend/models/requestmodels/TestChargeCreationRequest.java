package com.derpstack.hospital_management_system_backend.models.requestmodels;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
public class TestChargeCreationRequest {
    Integer associateId;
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
}
