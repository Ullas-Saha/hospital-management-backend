package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.models.localmodels.AgeInfo;
import com.derpstack.hospital_management_system_backend.util.AgeCalculatorUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientUpdateRequest {
    String code;
    String name;
    String gender;
    String address;
    String dob;
    String phone;
    String email;
    Integer age;
    Integer month;
    Integer day;
    Integer initialId;
    String regId;
    String mobileBelongsTo;
    String mobileBelongsToName;
}
