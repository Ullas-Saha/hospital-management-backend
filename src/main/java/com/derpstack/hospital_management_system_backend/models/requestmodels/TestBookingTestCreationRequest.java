package com.derpstack.hospital_management_system_backend.models.requestmodels;
import lombok.Data;

@Data
public class TestBookingTestCreationRequest {

    Integer testId;

    Double rate;

    Double discPercentage;

    Double discAmount;

    Double payable;

    Double associateCharge;

}
