package com.derpstack.hospital_management_system_backend.converters;

import com.derpstack.hospital_management_system_backend.enums.UserRight;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserRightListConverter extends EnumListConverter<UserRight> {
    public UserRightListConverter() {
        super(UserRight.class);
    }
}