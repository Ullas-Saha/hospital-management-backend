package com.derpstack.hospital_management_system_backend.enums;

import org.springframework.security.core.GrantedAuthority;

public enum UserRight implements GrantedAuthority {
    SUPER_ADMIN,
    COMPANY_ADMIN,
    COMPANY_USER,
    ASSOCIATE,
    MASTER,
    DOCTOR,
    SUB_MASTER;

    @Override
    public String getAuthority() {
        return this.name();
    }
}
