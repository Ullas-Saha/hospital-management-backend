package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.Departments;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingRecordTestInfoDTO {
    Integer bookingRecordTestId;
    String testName;
    Integer testId;
    Integer deptId;
    String deptName;

    public static BookingRecordTestInfoDTO fromRecordTest(BookingRecordTests tests) {
        return BookingRecordTestInfoDTO.builder()
                .bookingRecordTestId(tests.getId())
                .testName(tests.getTest().getServiceName())
                .testId(tests.getTest().getId())
                .deptId(tests.getTest().getDepartment().getId())
                .deptName(tests.getTest().getDepartment().getName())
                .build();
    }
}
