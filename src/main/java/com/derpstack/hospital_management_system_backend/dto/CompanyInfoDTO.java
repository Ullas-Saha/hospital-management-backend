package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.enums.CompanyType;

public record CompanyInfoDTO(
        int id,
        String code,
        String name,
        String gst,
        String licenseNo,
        CompanyType companyType,
        String address,
        String phone,
        String email,
        String website
) {
    public static CompanyInfoDTO from(Companies company) {
        return new CompanyInfoDTO(
                company.getId(),
                company.getCode(),
                company.getName(),
                company.getGst(),
                company.getLicenseNo(),
                company.getCompanyType(),
                company.getAddress(),
                company.getPhone(),
                company.getEmail(),
                company.getWebsite()
        );
    }
}
