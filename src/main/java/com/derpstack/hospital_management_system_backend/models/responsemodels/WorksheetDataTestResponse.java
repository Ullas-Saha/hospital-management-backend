package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.FormulaComponents;
import com.derpstack.hospital_management_system_backend.entities.Tests;

import java.util.List;

public record WorksheetDataTestResponse(
        Integer testId,
        String testName,
        List<WorksheetDataTestResponse> components
) {
    public static WorksheetDataTestResponse of(Integer testId, String testName, List<WorksheetDataTestResponse> components) {
        return new WorksheetDataTestResponse(testId, testName, components);
    }

    public static WorksheetDataTestResponse from(
            Tests test, List<WorksheetDataTestResponse> components) {
        return new WorksheetDataTestResponse(test.getId(), test.getServiceName(), components);
    }
}
