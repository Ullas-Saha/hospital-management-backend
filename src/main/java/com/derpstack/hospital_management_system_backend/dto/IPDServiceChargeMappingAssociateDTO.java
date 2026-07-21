package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDServiceChargeMappingWithAssociate;

import java.sql.Timestamp;

public record IPDServiceChargeMappingAssociateDTO(
        Integer id,
        Double amount,
        Boolean active,
        String chargeType,
        String chargeBasedOn,
        Timestamp createdAt,
        Timestamp updatedAt,
        IPDServiceDTO ipdServiceDTO,
        AssociateBasicInfoDTO associateBasicInfoDTO
) {
    public static IPDServiceChargeMappingAssociateDTO from(IPDServiceChargeMappingWithAssociate entity) {
        return new IPDServiceChargeMappingAssociateDTO(
                entity.getId(),
                entity.getAmount(),
                entity.getActive(),
                entity.getChargeType(),
                entity.getChargeBasedOn(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                IPDServiceDTO.from(entity.getService(), entity.getAmount(), null),
                AssociateBasicInfoDTO.from(entity.getAssociate())
        );
    }
}
