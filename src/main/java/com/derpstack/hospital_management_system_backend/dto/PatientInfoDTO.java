package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.models.localmodels.AgeInfo;
import com.derpstack.hospital_management_system_backend.util.AgeCalculatorUtil;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientInfoDTO {
    Integer id;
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
    String initial;
    Integer initialId;
    String regId;
    String mobileBelongsTo;
    String mobileBelongsToName;

    public static PatientInfoDTO fromPatient(Patients patient) {
        String dob = patient.getDob() == null ? "" : patient.getDob();
        AgeInfo ageInfo = dob.isBlank() ? AgeInfo.builder().age(patient.getAge()).month(patient.getMonth()).day(patient.getDay()).build() : AgeCalculatorUtil.calculateAgeFromDOB(dob);
        return PatientInfoDTO.builder()
                .id(patient.getId())
                .code(patient.getCode())
                .name(patient.getName())
                .gender(patient.getGender())
                .address(patient.getAddress())
                .dob(patient.getDob())
                .phone(patient.getPhone())
                .email(patient.getEmail())
                .regId(patient.getRegId())
                .age(ageInfo.getAge())
                .month(ageInfo.getMonth())
                .day(ageInfo.getDay())
                .mobileBelongsTo(patient.getMobileBelongsTo())
                .mobileBelongsToName(patient.getMobileBelongsToName())
                .initial(patient.getInitial().getInitial())
                .initialId(patient.getInitial().getId())
                .build();
    }
}
