package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDPatients;

public record IPDPatientDTO(
        Integer id,
        String maritalStatus,
        String height,
        String weight,
        String bloodGroup,
        String nationality,
        String race,
        String religion,
        String education,
        String occupation,
        String aadhaarNo,
        String panNo,
        String voterNo,
        String presentAddress,
        String presentPO,
        String presentPS,
        String presentPINCode,
        String parmanentAddress,
        String parmanentPO,
        String parmanentPS,
        String parmanentPINCode,

        String kinName1,
        String kinRelation1,
        String kinPhone1,
        String kinAddress1,

        String kinName2,
        String kinRelation2,
        String kinPhone2,
        String kinAddress2
) {
    public static IPDPatientDTO from(IPDPatients entity) {
        return new IPDPatientDTO(
                entity.getId(),
                entity.getMaritalStatus(),
                entity.getHeight(),
                entity.getWeight(),
                entity.getBloodGroup(),
                entity.getNationality(),
                entity.getRace(),
                entity.getReligion(),
                entity.getEducation(),
                entity.getOccupation(),
                entity.getAadhaarNo(),
                entity.getPanNo(),
                entity.getVoterNo(),
                entity.getPresentAddress(),
                entity.getPresentPO(),
                entity.getPresentPS(),
                entity.getPresentPINCode(),
                entity.getParmanentAddress(),
                entity.getParmanentPO(),
                entity.getParmanentPS(),
                entity.getParmanentPINCode(),
                entity.getKinName1(),
                entity.getKinRelation1(),
                entity.getKinPhone1(),
                entity.getKinAddress1(),
                entity.getKinName2(),
                entity.getKinRelation2(),
                entity.getKinPhone2(),
                entity.getKinAddress2()
        );
    }

}
