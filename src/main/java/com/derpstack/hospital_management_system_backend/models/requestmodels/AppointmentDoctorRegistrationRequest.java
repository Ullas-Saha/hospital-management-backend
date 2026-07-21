package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class AppointmentDoctorRegistrationRequest {
    Integer doctorId;
    Double rate;
    Double discPercentage;
    Double discAmount;
    Double payable;
    Double associateCharge;
}
