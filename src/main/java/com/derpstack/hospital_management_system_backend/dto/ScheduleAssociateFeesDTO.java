package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ScheduleAssociateFee;

public record ScheduleAssociateFeesDTO(
        CompanyUserMinimalInfoDTO associate,
        String branch,
        String slots,
        Integer checkUpInterval,
        Double fees,
        Double labProcPercentage,
        Double labProcAmt
) {
    public static ScheduleAssociateFeesDTO from(ScheduleAssociateFee fee) {
        return new ScheduleAssociateFeesDTO(
                CompanyUserMinimalInfoDTO.builder()
                        .name(fee.getAssociates().getName())
                        .email(fee.getAssociates().getEmailId())
                        .id(fee.getAssociates().getId())
                        .build(),
                fee.getBranch(),
                fee.getSlots(),
                fee.getCheckUpInterval(),
                fee.getFees(),
                fee.getLabProcPercentage(),
                fee.getLabProcAmt()
        );
    }
}
