package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class MinimalTestBookingDTO {
    Integer id;
    String bookingId;
    String billId;
    String name;
    String gender;
    Double totalAmount;
    Double dueAmount;
    String phone;

    public static MinimalTestBookingDTO fromTestBookings(TestBookings testBookings) {
        return MinimalTestBookingDTO.builder()
                .id(testBookings.getId())
                .bookingId(testBookings.getBookingId())
                .billId(testBookings.getBillId())
                .name(testBookings.getPatient().getName())
                .gender(testBookings.getPatient().getGender())
                .totalAmount(testBookings.getTotalAmount())
                .dueAmount(testBookings.getDueAmount())
                .phone(testBookings.getPatient().getPhone())
                .build();
    }
}
