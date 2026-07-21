package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestPackageAssociateCharges;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class TestPackageAssociateChargesDTO {
    CompanyUserMinimalInfoDTO associate;
    Double charge;

    public static TestPackageAssociateChargesDTO fromTestPackageAssociateCharges(TestPackageAssociateCharges charge) {
        return TestPackageAssociateChargesDTO.builder()
                .associate(CompanyUserMinimalInfoDTO.builder().name(charge.getAssociates().getName()).id(charge.getAssociates().getId()).build())
                .charge(charge.getCharge())
                .build();
    }
}
