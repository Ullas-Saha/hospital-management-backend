package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import lombok.*;

import java.sql.Timestamp;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CompanyUserInfoDTO {
    Integer id;
    UserInfoResponseDTO userInfo;
    String code;
    String gender;
    String name;
    String address;
    String phone;
    String role;
    Boolean active;
    Timestamp createdAt;
    Timestamp updatedAt;

    List<String> permissions;

    List<String> allowedPages;


    public static CompanyUserInfoDTO fromCompanyUser(CompanyUsers companyUser) {
        return CompanyUserInfoDTO.builder()
                .id(companyUser.getId())
                .userInfo(UserInfoResponseDTO.fromUser(companyUser.getUserPass()))
                .code(companyUser.getCode())
                .name(companyUser.getName())
                .address(companyUser.getAddress())
                .gender(companyUser.getGender())
                .phone(companyUser.getPhone())
                .createdAt(companyUser.getCreatedAt())
                .updatedAt(companyUser.getUpdatedAt())
                .role(companyUser.getRole())
                .active(companyUser.getActive())
                .permissions(companyUser.getPermissions())
                .allowedPages(companyUser.getAllowedPages())
                .build();
    }

}
