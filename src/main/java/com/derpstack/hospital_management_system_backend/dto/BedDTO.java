package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Bed;

public record BedDTO(Integer id,String name,Boolean occupied,Boolean active,Double amount, WardDTO wardDTO) {
    public static BedDTO from (Bed entity){
        return new BedDTO(entity.getId(),
                entity.getBedNumber(),
                entity.getIsOccupied(),
                entity.getActive(),
                entity.getAmount(),
                WardDTO.from(entity.getWard()));
    }
}
