package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.DoctorAssign;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorAssignDTO {
    Integer id;

    DoctorInfoDTO doctor;

    Boolean applicableOnReport;

    Boolean applicableOnSign;

    Boolean bedSideTest;

    Boolean nonBedSideTest;

    Boolean applicationOnStamp;

    String doctorSpeciality;

    DepartmentInfoDTO dept;

    public static DoctorAssignDTO fromEntity(DoctorAssign doctor, List<Referrals> doctorReferrals) {
        return DoctorAssignDTO.builder()
                .id(doctor.getId())
                .doctor(DoctorInfoDTO.fromEntity(doctor.getDoctor(), doctorReferrals))
                .applicableOnReport(doctor.getApplicableOnReport())
                .applicableOnSign(doctor.getApplicableOnSign())
                .bedSideTest(doctor.getBedSideTest())
                .nonBedSideTest(doctor.getNonBedSideTest())
                .applicationOnStamp(doctor.getApplicationOnStamp())
                .doctorSpeciality(doctor.getDoctorSpeciality())
                .dept(DepartmentInfoDTO.fromDepartments(doctor.getDept()))
                .build();
    }
}
