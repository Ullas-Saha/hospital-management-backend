package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.AppointmentPayments;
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
public class AppointmentPaymentsDto {
    Integer id;
    String paymentMode;
    Timestamp paymentDate;
    Double amount;
    PaymentType paymentType;

    public static AppointmentPaymentsDto fromEntity(AppointmentPayments entity) {
        return AppointmentPaymentsDto.builder()
                .id(entity.getId())
                .paymentMode(entity.getPaymentMode())
                .amount(entity.getAmount())
                .paymentDate(entity.getCreatedAt())
                .paymentType(entity.getPaymentType())
                .build();
    }
}
