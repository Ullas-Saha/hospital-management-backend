package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record SingleIPDAdmissionServiceAdditionRequest(
        Integer serviceId,

        Double rate,

        Double discPercentage,

        Double discAmount,

        Double payable,

        Double qyt,

        String dateOfBooking
) {
}
