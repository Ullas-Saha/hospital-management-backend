package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Floor;
import com.derpstack.hospital_management_system_backend.entities.Ward;

public record WardDTO(Integer id, String name,Double amount, FloorDTO floorDTO) {
    public static WardDTO from(Ward entity) {
        return new WardDTO(
                entity.getId(),
                entity.getName(),
                entity.getAmount(),
                FloorDTO.from(entity.getFloor())
        );
    }
}
