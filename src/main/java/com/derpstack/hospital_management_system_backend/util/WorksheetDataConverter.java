package com.derpstack.hospital_management_system_backend.util;// Conversion function
import com.derpstack.hospital_management_system_backend.models.responsemodels.WorksheetDataResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.WorksheetDataTestResponse;
import com.derpstack.hospital_management_system_backend.dto.TestBookingDTO;

import java.util.ArrayList;
import java.util.List;

public class WorksheetDataConverter {
    public static List<TestBookingDTO> convertToTestBookingDTOs(List<WorksheetDataResponse> responses) {
        List<TestBookingDTO> result = new ArrayList<>();
        for (WorksheetDataResponse response : responses) {
            for (WorksheetDataTestResponse test : response.tests()) {
                collectTestDTOs(test, response.bookingId(), result);
            }
        }
        return result;
    }

    private static void collectTestDTOs(WorksheetDataTestResponse test, String bookingId, List<TestBookingDTO> result) {
        result.add(new TestBookingDTO(test.testId(), test.testName(), List.of(bookingId)));
        if (test.components() != null) {
            for (WorksheetDataTestResponse component : test.components()) {
                collectTestDTOs(component, bookingId, result);
            }
        }
    }
}
