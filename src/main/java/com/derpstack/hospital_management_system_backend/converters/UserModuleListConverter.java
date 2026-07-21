package com.derpstack.hospital_management_system_backend.converters;

import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserModuleListConverter extends EnumListConverter<Modules> {
    public UserModuleListConverter() {
        super(Modules.class);
    }
}