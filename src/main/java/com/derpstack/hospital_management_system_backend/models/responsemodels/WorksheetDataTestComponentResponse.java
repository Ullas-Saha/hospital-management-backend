package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.FormulaComponents;

import java.util.List;

public record WorksheetDataTestComponentResponse(
        Integer testId,
        String testName
) {
    public static WorksheetDataTestComponentResponse of(Integer testId, String testName) {
        return new WorksheetDataTestComponentResponse(testId, testName);
    }

    public static WorksheetDataTestComponentResponse from(
            FormulaComponents test) {
        return new WorksheetDataTestComponentResponse(test.getTest().getId(), test.getTest().getServiceName());
    }
}
