package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CompanyUserCreationRequest {
    String code;
    String name;
    String gender;
    String address;
    String phone;
    String username;
    String email;
    String password;
    String role;
    List<Modules> modules;
    List<UserRight> userRights;
    List<String> allowedPages;
    List<String> permissions;
}
