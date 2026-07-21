package com.derpstack.hospital_management_system_backend.models.requestmodels;

import java.util.List;

public record IPDAdmissionServiceAdditionRequest(
        List<SingleIPDAdmissionServiceAdditionRequest> diagnosticServiceIds,
        List<SingleIPDAdmissionServiceAdditionRequest> ipdServiceIds
) {
}
