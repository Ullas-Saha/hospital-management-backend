package com.derpstack.hospital_management_system_backend.models.responsemodels;

import java.util.List;

public record WorksheetDataResponse(
        String bookingId,
        List<WorksheetDataTestResponse> tests
) {
    public static WorksheetDataResponse of(String bookingId, List<WorksheetDataTestResponse> tests) {
        return new WorksheetDataResponse(bookingId, tests);
    }
}
