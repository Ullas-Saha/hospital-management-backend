package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorApprovalInfo {
    CompanyUserMinimalInfoDTO doctor;
    DepartmentMinimalInfoDTO department;
}
