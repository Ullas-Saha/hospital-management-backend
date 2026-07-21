package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class CompanyAdminCreationRequest {
    String companyCode;
    String name;
    String username;
    String phone;
    String gender;
    String password;
    String email;
    String address;
}

