package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;

public record IPDAdmissionDTO(
        Integer id,
        String admissionId,
        BedDTO bed,
        AssociateBasicInfoDTO associates,
        AssociateBasicInfoDTO provider,
        PatientInfoDTO patients,
        DoctorInfoDTO doctorInChargeFirst,
        DoctorInfoDTO doctorInChargeSecond,
        Boolean vip,
        String referredFrom,
        String inHouseRemarks,
        String remarks,
        String foodHabits,
        String admittedByName,
        String admittedByPhone,
        Boolean discharged,
        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static  IPDAdmissionDTO from(IPDAdmission entity){
        return new IPDAdmissionDTO(
                entity.getId(),
                entity.getAdmissionId(),
                BedDTO.from(entity.getBed()),
                AssociateBasicInfoDTO.from(entity.getAssociates()),
                AssociateBasicInfoDTO.from(entity.getProvider()),
                PatientInfoDTO.fromPatient(entity.getPatients()),
                DoctorInfoDTO.fromEntity(entity.getDoctorInChargeFirst(), new ArrayList<>()),
                DoctorInfoDTO.fromEntity(entity.getDoctorInChargeSecond(), new ArrayList<>()),
                entity.getVip(),
                entity.getReferredFrom(),
                entity.getInHouseRemarks(),
                entity.getRemarks(),
                entity.getFoodHabits(),
                entity.getAdmittedByName(),
                entity.getAdmittedByPhone(),
                entity.getDischarged(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
