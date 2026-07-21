package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.IPDService;

import java.sql.Timestamp;

public record IPDServiceDTO(Integer id,
                            String name,
                            Boolean active,
                            Timestamp createdAt,
                            Timestamp updatedAt,
                            IPDServiceCategoryDTO categoryDTO,
                            Double amount,
                            CompanyUserMinimalInfoDTO bookedBY
                            ) {

    public static IPDServiceDTO from (IPDService entity, Double amount, CompanyUsers bookedBy){
        return  new IPDServiceDTO(
                entity.getId(),
                entity.getName(),
                entity.getActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                IPDServiceCategoryDTO.from(entity.getCategory()),
                amount,
                CompanyUserMinimalInfoDTO.fromCompanyUsers(bookedBy)
        );
    }
}
