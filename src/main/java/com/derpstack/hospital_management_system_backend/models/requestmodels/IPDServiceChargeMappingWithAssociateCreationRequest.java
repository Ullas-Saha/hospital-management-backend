package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record IPDServiceChargeMappingWithAssociateCreationRequest(
        Double amount,
        String chargeType,
        String chargeBasedOn
) {
}
