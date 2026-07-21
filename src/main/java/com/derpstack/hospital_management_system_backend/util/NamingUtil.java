package com.derpstack.hospital_management_system_backend.util;

import jakarta.validation.constraints.NotNull;

public class NamingUtil {
    public static char generateAliasFromNumber(int number) {
        if (number < 1 || number > 26) {
            throw new IllegalArgumentException("Number must be between 1 and 26");
        }
        return (char) ('A' + number - 1);
    }
}
