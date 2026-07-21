package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentWithServiceTypeInfoDTO {
    Integer id;
    String name;
    ServiceType serviceType;

    public static DepartmentWithServiceTypeInfoDTO fromDepartment(Departments department, ServiceType serviceType) {
        return DepartmentWithServiceTypeInfoDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .serviceType(serviceType)
                .build();
    }
}
