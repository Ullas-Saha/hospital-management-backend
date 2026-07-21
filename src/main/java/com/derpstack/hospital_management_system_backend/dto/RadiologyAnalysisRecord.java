package com.derpstack.hospital_management_system_backend.dto;

public record RadiologyAnalysisRecord(
        Integer reportsEntered,
        Integer reportsVerified,
        Integer doctorApproved,
        Integer totalAmount
) {
}
