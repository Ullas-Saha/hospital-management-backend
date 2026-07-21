package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;

import java.util.List;

public record PermissionGroupUserInfoDTO(
        List<CompanyUserMinimalInfoDTO> users
) {
    public static PermissionGroupUserInfoDTO from(List<CompanyUsers> users) {
        return new PermissionGroupUserInfoDTO(users.stream().map(CompanyUserMinimalInfoDTO::fromCompanyUsers).toList());
    }
}
