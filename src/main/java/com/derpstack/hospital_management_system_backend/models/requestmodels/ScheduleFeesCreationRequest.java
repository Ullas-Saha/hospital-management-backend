package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record ScheduleFeesCreationRequest(
        Integer associateId,
        String branch,
        String slots,
        Integer checkUpInterval,
        Double fees,
        Double labProcPercentage,
        Double labProcAmt
) {
}
