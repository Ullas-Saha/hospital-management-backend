package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestBookingPayments;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingPaymentsDto {
    Integer id;
    Integer testBookingId;
    String paymentMode;
    Timestamp paymentDate;
    Double amount;
    PaymentType type;

    public static TestBookingPaymentsDto fromEntity(TestBookingPayments entity) {
        return TestBookingPaymentsDto.builder()
                .id(entity.getId())
                .testBookingId(entity.getTestBooking().getId())
                .paymentMode(entity.getPaymentMode())
                .amount(entity.getAmount())
                .paymentDate(entity.getCreatedAt())
                .type(entity.getPaymentType())
                .build();
    }
}
