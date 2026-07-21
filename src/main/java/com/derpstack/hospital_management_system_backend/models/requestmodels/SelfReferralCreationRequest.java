package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record SelfReferralCreationRequest(
        Integer departmentId,
        Integer subDepartmentId,
        Integer testId,
        Double value
) {
}
