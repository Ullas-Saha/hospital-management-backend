package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Associates;

public record AssociateBasicInfoDTO(
        Integer id,
        String name,
        String alternativeName,
        String mobileNo,
        String emailId,
        Boolean active
) {
    public static AssociateBasicInfoDTO from (Associates entity){
        if (entity == null) return null;
        return new AssociateBasicInfoDTO(
                entity.getId(),
                entity.getName(),
                entity.getAlternativeName(),
                entity.getMobileNo1(),
                entity.getEmailId(),
                entity.getActive()
        );
    }
}
