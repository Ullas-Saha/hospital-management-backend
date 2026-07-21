package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.AppointmentDoctors;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppointmentDoctorInfoDTO
{
    Integer id;
    CompanyUserMinimalInfoDTO doctor;
    Double rate;
    Double discPercentage;
    Double discAmount;
    Double payable;
    Double associateCharge;
    String position;
    String speciality;
    String regId;

    public static AppointmentDoctorInfoDTO from(AppointmentDoctors appointmentDoctors) {
        return AppointmentDoctorInfoDTO.builder()
                .id(appointmentDoctors.getId())
                .doctor(CompanyUserMinimalInfoDTO.builder()
                .name(appointmentDoctors.getSchedule().getDoctor().getCompanyUser().getName()).id(appointmentDoctors.getSchedule().getDoctor().getId()).build())
                .rate(appointmentDoctors.getRate())
                .discPercentage(appointmentDoctors.getDiscPercentage())
                .discAmount(appointmentDoctors.getDiscAmount())
                .payable(appointmentDoctors.getPayable())
                .associateCharge(appointmentDoctors.getAssociateCharge())
                .position(appointmentDoctors.getSchedule().getDoctor().getPosition())
                .speciality(appointmentDoctors.getSchedule().getDoctor().getSpeciality())
                .regId(appointmentDoctors.getSchedule().getDoctor().getRegNo())
                .build();
    }
}
