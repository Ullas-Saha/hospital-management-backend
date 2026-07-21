package com.derpstack.hospital_management_system_backend.dto;

public record DoctorAssignInfoDTO(
        String speciality,
        String department,
        Integer departmentId
) {
}
