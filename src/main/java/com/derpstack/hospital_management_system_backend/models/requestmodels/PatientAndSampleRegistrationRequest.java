package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.util.List;

@Getter
public class PatientAndSampleRegistrationRequest {
    PatientCreationRequest patientDetails;
    Integer associateId;
    List<Integer> testIds;
    Double dueAmount;
    Double receivedAmount;
    Double totalAmount;
}
