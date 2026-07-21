package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReferredDoctorInfoDTO {
    String name;
    Integer id;
    String position;

    public static ReferredDoctorInfoDTO fromCompanyUsers(CompanyUsers companyUsers, String position) {
        return ReferredDoctorInfoDTO.builder()
                .name(companyUsers == null ? null : companyUsers.getName())
                .id(companyUsers == null ? null : companyUsers.getId())
                .position(position)
                .build();
    }
}
