package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Floor;

public record FloorDTO(
        Integer id,
        String name
) {
    public static FloorDTO from(Floor entity) {
        return new FloorDTO(
                entity.getId(),
                entity.getName()
        );
    }
}