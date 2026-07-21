package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record WardCreationRequest(
        String name,
        Double amount
) {
}
