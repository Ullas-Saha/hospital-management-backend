package com.derpstack.hospital_management_system_backend.dto.testbooking;

import com.derpstack.hospital_management_system_backend.entities.TestBookingRemarks;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingRemarkDTO {
    Integer id;
    Integer bookingId;
    Integer testId;
    String testName;
    String remark;

    public static TestBookingRemarkDTO fromTestBookingRemarks(TestBookingRemarks remarks) {
        return TestBookingRemarkDTO.builder()
                .id(remarks.getId())
                .bookingId(remarks.getBooking().getId())
                .testId(remarks.getTest().getId())
                .testName(remarks.getTest().getServiceName())
                .remark(remarks.getRemarks())
                .build();
    }
}
