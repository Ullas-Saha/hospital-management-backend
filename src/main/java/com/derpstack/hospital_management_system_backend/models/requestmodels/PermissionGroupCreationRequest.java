package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.Modules;

import java.util.List;

public record PermissionGroupCreationRequest(
        String name,
        List<String> permissions,
        List<Modules> modules,
        List<String> allowedPages
) {
}
