package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CancelledTestBookingTests;
import lombok.*;

import java.sql.Timestamp;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CancelledTestBookingTestsDTO {
    Integer id;
    Integer testBookingId;
    DepartmentMinimalInfoDTO test;
    Double testCharge;
    Double discount;
    String discountType;
    String reason;
    CompanyUserMinimalInfoDTO cancelledBy;
    Timestamp cancelledAt;

    public static CancelledTestBookingTestsDTO fromEntity(CancelledTestBookingTests cancelled) {
        return CancelledTestBookingTestsDTO.builder()
                .id(cancelled.getId())
                .testBookingId(cancelled.getTestBooking().getId())
                .test(DepartmentMinimalInfoDTO.builder().id(cancelled.getTest().getId()).name(cancelled.getTest().getServiceName()).build())
                .testCharge(cancelled.getTestCharge())
                .discount(cancelled.getDiscount())
                .discountType(cancelled.getDiscountType())
                .cancelledAt(cancelled.getCancelledAt())
                .reason(cancelled.getReason())
                .cancelledBy(CompanyUserMinimalInfoDTO.fromCompanyUsers(cancelled.getCancelledBy()))
                .build();
    }
}
