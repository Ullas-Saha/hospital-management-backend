package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Departments;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentMinimalInfoDTO {
    Integer id;
    String name;

    public static DepartmentMinimalInfoDTO fromDepartment(Departments department) {
        if (department == null) return null;
        return DepartmentMinimalInfoDTO.builder()
            .id(department.getId())
            .name(department.getName())
            .build();
    }
}
