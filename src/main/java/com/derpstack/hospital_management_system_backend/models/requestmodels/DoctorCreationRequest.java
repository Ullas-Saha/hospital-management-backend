package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.IpType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorCreationRequest {
    // Fields for UserPass entity
    String username;
    String email;
    String password;
    String speciality;

    String code;
    String name;
    String gender;
    String address;
    String phone;
    Boolean active;

    // Fields for Doctor entity
    String altName;
    String altName2;
    String regNo;
    String religion;
    String identifier;
    String pinCode;
    String dob;
    String appointDate;
    String whatsappNo;
    String degree;
    String position;
    Boolean married;
    String anniversary;
    Boolean spouseDoctor;
    String spouseName;
    Integer noOfChildren;
    Boolean drinks;
    String typeOfDrink;
    Boolean movies;
    String movieLang;
    Boolean cricket;
    Boolean football;
    Boolean music;
    String musicLang;
    String mktExecName;
    String type;
}