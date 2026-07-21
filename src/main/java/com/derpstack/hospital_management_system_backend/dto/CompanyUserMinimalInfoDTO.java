package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Objects;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyUserMinimalInfoDTO {
    String name;
    String email;
    Integer id;

    public static CompanyUserMinimalInfoDTO fromCompanyUsers(CompanyUsers companyUsers) {
        return CompanyUserMinimalInfoDTO.builder()
                .name(companyUsers == null ? null : companyUsers.getName())
                .id(companyUsers == null ? null : companyUsers.getId())
                .email(companyUsers == null ? null : companyUsers.getUserPass().getEmail())
                .build();
    }

    public static CompanyUserMinimalInfoDTO fromAssociate(Associates companyUsers) {
        return CompanyUserMinimalInfoDTO.builder()
                .name(companyUsers == null ? null : companyUsers.getName())
                .id(companyUsers == null ? null : companyUsers.getId())
                .email(companyUsers == null ? null : companyUsers.getEmailId())
                .build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompanyUserMinimalInfoDTO that = (CompanyUserMinimalInfoDTO) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email);
    }

}
