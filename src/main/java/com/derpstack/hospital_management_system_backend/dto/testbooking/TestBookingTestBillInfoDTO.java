package com.derpstack.hospital_management_system_backend.dto.testbooking;

import com.derpstack.hospital_management_system_backend.entities.TestBookingPackages;
import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingTestBillInfoDTO {
    Integer testId;
    Integer packageId;
    String name;
    Double charge;
    Double discountAmount;
    Double discountPercentage;
    Double payable;
    Double associateCharge;

    public static TestBookingTestBillInfoDTO from(TestBookingTests entry) {
        return TestBookingTestBillInfoDTO.builder()
                .testId(entry.getTest().getId())
                .name(entry.getTest().getServiceName())
                .charge(entry.getRate())
                .discountAmount(entry.getDiscAmount())
                .discountPercentage(entry.getDiscPercentage())
                .payable(entry.getPayable())
                .associateCharge(entry.getAssociateCharge())
                .build();
    }

    public static TestBookingTestBillInfoDTO from(TestBookingPackages entry) {
        return TestBookingTestBillInfoDTO.builder()
                .packageId(entry.getTestPackage().getId())
                .name(entry.getTestPackage().getName())
                .charge(entry.getRate())
                .discountAmount(entry.getDiscAmount())
                .discountPercentage(entry.getDiscPercentage())
                .payable(entry.getPayable())
                .associateCharge(entry.getAssociateCharge())
                .build();
    }
}
