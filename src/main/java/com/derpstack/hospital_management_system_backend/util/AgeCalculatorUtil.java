package com.derpstack.hospital_management_system_backend.util;

import com.derpstack.hospital_management_system_backend.models.localmodels.AgeInfo;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AgeCalculatorUtil {
    public static AgeInfo calculateAgeFromDOB(String dob) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate birthDate = LocalDate.parse(dob, formatter);
            LocalDate currentDate = LocalDate.now();
            if (birthDate.isAfter(currentDate)) {
                throw new IllegalArgumentException("Date of birth cannot be in the future");
            }
            Period period = Period.between(birthDate, currentDate);
            return AgeInfo.builder()
                    .age(period.getYears())
                    .month(period.getMonths())
                    .day(period.getDays())
                    .build();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use dd-MM-yyyy", e);
        }
    }
}
