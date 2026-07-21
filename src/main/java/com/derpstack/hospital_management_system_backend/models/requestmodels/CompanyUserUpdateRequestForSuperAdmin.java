package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CompanyUserUpdateRequestForSuperAdmin extends CompanyUserCreationRequest {
    String companyCode;
    List<Modules> modules;
    List<UserRight> rights;
    List<String> permissions;
    List<String> allowedPages;
    UserType userType;
    Boolean active;
}
