package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record IPDPatientCreationRequest(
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
}
