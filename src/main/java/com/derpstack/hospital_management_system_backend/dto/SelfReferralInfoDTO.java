package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.SelfReferrals;

import java.util.ArrayList;

public record SelfReferralInfoDTO(
        Integer id,
        DepartmentMinimalInfoDTO department,
        DepartmentMinimalInfoDTO subDepartment,
        TestInfoDTO test,
        Double value
) {
    public static SelfReferralInfoDTO fromEntity(SelfReferrals referrals) {
        return new SelfReferralInfoDTO(
                referrals.getId(),
                DepartmentMinimalInfoDTO.fromDepartment(referrals.getDepartment()),
                DepartmentMinimalInfoDTO.fromDepartment(referrals.getSubDepartment()),
                TestInfoDTO.fromTests(referrals.getTest(), null,new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null, null ),
                referrals.getValue()
        );
    }
}
