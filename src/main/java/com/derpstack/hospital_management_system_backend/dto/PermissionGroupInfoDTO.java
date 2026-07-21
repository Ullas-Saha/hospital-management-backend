package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.PermissionGroups;
import com.derpstack.hospital_management_system_backend.enums.Modules;

import java.util.List;

public record PermissionGroupInfoDTO(
        Integer id,
        String name,
        List<String> permissions,
        List<String> allowedPages,
        List<Modules> modules
) {
    public static PermissionGroupInfoDTO from(PermissionGroups entity) {
        return new PermissionGroupInfoDTO(
                entity.getId(),
                entity.getName(),
                entity.getPermissions(),
                entity.getAllowedPages(),
                entity.getModules()
        );
    }
}
