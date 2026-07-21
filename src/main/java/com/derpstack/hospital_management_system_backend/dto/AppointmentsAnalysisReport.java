package com.derpstack.hospital_management_system_backend.dto;

public record AppointmentsAnalysisReport(
        Integer totalBookings,
        Double due,
        Double netTotal,
        Double cash,
        Double card,
        Double online,
        Double received,
        Integer patients
) { }
