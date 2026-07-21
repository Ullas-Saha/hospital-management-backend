package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CancelledAppointmentBookingDoctors;

import java.sql.Timestamp;

public record SingleCancelledDoctorsInfoDTO(
        Integer doctorId,
        String doctorName,
        Timestamp cancelledAt,
        String reason,
        CompanyUserMinimalInfoDTO cancelledBy
) {
    public static SingleCancelledDoctorsInfoDTO fromEntity(CancelledAppointmentBookingDoctors entity) {
        return new SingleCancelledDoctorsInfoDTO(
                entity.getDoctor().getId(),
                entity.getDoctor().getCompanyUser().getName(),
                entity.getCancelledAt(),
                entity.getReason(),
                CompanyUserMinimalInfoDTO.builder()
                        .id(entity.getCancelledBy().getId())
                        .email(entity.getCancelledBy().getUserPass().getEmail())
                        .name(entity.getCancelledBy().getName())
                        .build()
        );
    }
}
