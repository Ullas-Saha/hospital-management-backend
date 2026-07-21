package com.derpstack.hospital_management_system_backend.dto;

public record PathologyAnalysisRecord(
        Integer samplesCollected,
        Integer receivedByLab,
        Integer reportsEntered,
        Integer reportsVerified,
        Integer doctorApproved,
        Integer totalAmount
) {
}
