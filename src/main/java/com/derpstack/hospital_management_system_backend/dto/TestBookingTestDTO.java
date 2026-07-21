package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingTestDTO {

    DepartmentMinimalInfoDTO test;

    Double rate;

    Double discPercentage;

    Double discAmount;

    Double payable;

    Double associateCharge;


    public static TestBookingTestDTO fromTestBookingTests(TestBookingTests bookingTests) {
        return TestBookingTestDTO.builder()
                .test(DepartmentMinimalInfoDTO.builder().id(bookingTests.getTest().getId()).name(bookingTests.getTest().getServiceName()).build())
                .rate(bookingTests.getRate())
                .discPercentage(bookingTests.getDiscPercentage())
                .discAmount(bookingTests.getDiscAmount())
                .payable(bookingTests.getPayable())
                .associateCharge(bookingTests.getAssociateCharge())
                .build();
    }
}
