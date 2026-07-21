package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDServiceCategory;

import java.sql.Timestamp;

public record IPDServiceCategoryDTO(Integer id, String name, Boolean active, Timestamp createdAt,Timestamp updatedAt) {

    public static IPDServiceCategoryDTO from (IPDServiceCategory entity){
        return  new IPDServiceCategoryDTO(
                entity.getId(),
                entity.getName(),
                entity.getActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
