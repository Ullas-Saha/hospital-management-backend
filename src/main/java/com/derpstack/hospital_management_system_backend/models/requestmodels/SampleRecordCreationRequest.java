package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class SampleRecordCreationRequest {
    Integer testId;
    String sampleCode;
    String note;
}
