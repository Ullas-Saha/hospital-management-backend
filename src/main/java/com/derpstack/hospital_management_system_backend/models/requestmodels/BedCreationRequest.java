package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record BedCreationRequest(
        String name,
        Double amount
) {
}
