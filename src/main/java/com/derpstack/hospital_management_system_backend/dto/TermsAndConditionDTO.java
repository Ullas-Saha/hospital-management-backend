package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TermsAndConditions;

import java.sql.Timestamp;

public record TermsAndConditionDTO (Integer id,
        Integer companyId,
        String termsAndConditions,
        String version,
        Timestamp createdAt,
        Timestamp updatedAt) {
    public static TermsAndConditionDTO fromEntity(TermsAndConditions termsAndCondition) {
        return new TermsAndConditionDTO(
                termsAndCondition.getId(),
                termsAndCondition.getCompany().getId(),
                termsAndCondition.getTermsAndConditions(),
                termsAndCondition.getVersion(),
                termsAndCondition.getCreatedAt(),
                termsAndCondition.getUpdatedAt()
        );
    }
}
