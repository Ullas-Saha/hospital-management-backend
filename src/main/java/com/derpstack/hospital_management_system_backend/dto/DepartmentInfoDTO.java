package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.enums.DeptType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentInfoDTO {
    Integer id;
    String name;
    DeptType deptType;
    Integer parentId;
    String parentName;
    Boolean active;

    public static DepartmentInfoDTO fromDepartments(Departments department) {
        return DepartmentInfoDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .deptType(department.getDeptType())
                .parentId(department.getParent() == null ? null : department.getParent().getId())
                .parentName(department.getParent() == null ? null : department.getParent().getName())
                .active(department.getActive())
                .build();
    }
}
