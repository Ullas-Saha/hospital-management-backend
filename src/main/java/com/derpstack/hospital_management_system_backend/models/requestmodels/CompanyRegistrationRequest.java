package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.CompanyType;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;

@Getter
public class CompanyRegistrationRequest {
    String name;
    String gst;
    String website;
    String licenseNo;
    CompanyType companyType;
    String address;
    String phone;
    String email;
    List<Modules> modulesAllowed;
    @Setter
    Boolean active;
    Timestamp validFrom;
    Timestamp validTo;
    Double projectAmount;
    Double subscriptionAmount;
}
