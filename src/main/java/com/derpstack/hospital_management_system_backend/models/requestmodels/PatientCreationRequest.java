package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter

public class PatientCreationRequest {
    String name;
    String gender;
    String address;
    String phone;
    String email;
    String dob;
    Integer age;
    Integer month;
    Integer day;
    String mobileBelongsTo;
    String mobileBelongsToName;
    Integer initialId;
}
